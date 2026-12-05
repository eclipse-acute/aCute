/*******************************************************************************
 * Copyright (c) 2017, 2026 Red Hat Inc. and others.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *  Mickael Istria (Red Hat Inc.) - Initial implementation
 *******************************************************************************/
package org.eclipse.acute.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IMarker;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.jface.text.AbstractDocument;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.contentassist.ContentAssistEvent;
import org.eclipse.jface.text.contentassist.ICompletionListener;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.text.source.SourceViewer;
import org.eclipse.lsp4e.LanguageServerPlugin;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.ide.IDE;
import org.eclipse.ui.tests.harness.util.DisplayHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestLSPIntegration extends AbstractAcuteTest {

	@Override
	@BeforeEach
	public void setUp() throws Exception {
		super.setUp();
		LanguageServerPlugin.getDefault().getPreferenceStore().putValue("org.eclipse.acute.roslynLS.file.logging.enabled", Boolean.toString(true));
	}

	@Test
	public void testLSFoundWithCSProj() throws Exception {
		IProject project = getProject("csproj");
		IFile csharpSourceFile = project.getFile("Program.cs");
		IEditorPart editor = IDE.openEditor(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage(), csharpSourceFile);
		SourceViewer viewer = (SourceViewer)getTextViewer(editor);
		waitForLanguageServer(viewer.getDocument());
		int offset = viewer.getDocument().get().indexOf("WriteLine") + 6;
		viewer.setSelectedRange(offset, 0);
		AtomicReference<ICompletionProposal> topProposal = new AtomicReference<>();
		viewer.getContentAssistantFacade().addCompletionListener(new ICompletionListener() {
			@Override public void selectionChanged(ICompletionProposal proposal, boolean smartToggle) {
				topProposal.set(proposal);
			}

			@Override public void assistSessionStarted(ContentAssistEvent event) {
				// nothing
			}

			@Override public void assistSessionEnded(ContentAssistEvent event) {
				// nothing
			}
		});
		// The server may still be loading the project, so ask again until it answers
		long deadline = System.currentTimeMillis() + 30000;
		boolean found = false;
		while (!found && System.currentTimeMillis() < deadline) {
			viewer.doOperation(SourceViewer.CONTENTASSIST_PROPOSALS);
			found = DisplayHelper.waitForCondition(viewer.getTextWidget().getDisplay(), 2000, () -> {
				ICompletionProposal proposal = topProposal.get();
				return proposal != null && proposal.getDisplayString().contains("WriteLine");
			});
		}
		assertTrue(found, "No WriteLine completion proposal");
	}

	private static void waitForLanguageServer(IDocument document) throws ReflectiveOperationException {
		Method getDocumentListenersMethod = AbstractDocument.class.getDeclaredMethod("getDocumentListeners");
		getDocumentListenersMethod.setAccessible(true);
		assertTrue(DisplayHelper.waitForCondition(Display.getDefault(), 30000, () -> {
			try {
				return ((Collection<?>) getDocumentListenersMethod.invoke(document)).stream()
						.anyMatch(o -> o.getClass().getName().contains("lsp4e"));
			} catch (ReflectiveOperationException e) {
				return false;
			}
		}), "LS document listener was not set up");
	}

	@Test
	public void testLSFindsDiagnosticsCSProj() throws Exception  {
		IProject project = getProject("csprojWithError");
		IFile csharpSourceFile = project.getFile("Program.cs");
		IEditorPart editor = IDE.openEditor(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage(), csharpSourceFile);
		SourceViewer viewer = (SourceViewer)getTextViewer(editor);
		waitForLanguageServer(viewer.getDocument());
		// LSP4E only pulls document diagnostics on changes, and its first pull can come before the server
		// registered its diagnostics support, so make a harmless edit until the marker shows up
		IDocument document = viewer.getDocument();
		long deadline = System.currentTimeMillis() + 30000;
		boolean found = false;
		while (!found && System.currentTimeMillis() < deadline) {
			found = DisplayHelper.waitForCondition(Display.getDefault(), 3000, () -> hasErrorMarkerOnLine12(csharpSourceFile));
			if (!found) {
				document.replace(document.getLength(), 0, " ");
			}
		}
		assertTrue(found, "Marker not found");
	}

	private static boolean hasErrorMarkerOnLine12(IFile file) {
		try {
			for (IMarker marker : file.findMarkers(IMarker.PROBLEM, true, IResource.DEPTH_ZERO)) {
				if (marker.getType().contains("lsp4e") && marker.getAttribute(IMarker.LINE_NUMBER, -1) == 12) {
					return true;
				}
			}
		} catch (CoreException e) {
			// marker went away, check again
		}
		return false;
	}
}