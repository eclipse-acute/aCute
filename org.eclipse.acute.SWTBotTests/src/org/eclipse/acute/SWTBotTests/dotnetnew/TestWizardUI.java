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
 *  Lucas Bullen (Red Hat Inc.) - Initial implementation
 *******************************************************************************/

package org.eclipse.acute.SWTBotTests.dotnetnew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotView;
import org.eclipse.swtbot.swt.finder.SWTBot;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotShell;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotText;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotToggleButton;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTree;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTreeItem;
import org.junit.jupiter.api.Test;

public class TestWizardUI extends AbstractNewWizardTest {

	@Test
	public void testSelectedFolderPresetDirectory() {
		SWTBotView view = bot.viewByTitle("Project Explorer");
		SWTBotTree tree = new SWTBot(view.getWidget()).tree(0);
		SWTBotTreeItem item = tree.getTreeItem(project.getName());
		item.select();

		openWizard();
		assertEquals(project.getName(), bot.textWithLabel("Project name").getText(), "Selected container was not used for pre-set project name");
		assertEquals(project.getLocation().toString(), bot.textWithLabel("Location").getText(), "Selected container was not used for pre-set project location");
		bot.button("Cancel").click();

	}

	@Test
	public void testRelinkingSetsName() {
		openWizard();
		SWTBotText nameText = bot.textWithLabel("Project name");
		SWTBotToggleButton linkButton = bot.toggleButton(0);
		linkButton.click();
		assertTrue(nameText.isEnabled(), "Name field did not enable after unlinking");

		nameText.setText("DifferentProjectName");
		bot.textWithLabel("Location").setText("/new/directory/with/expectedProjectName");
		linkButton.click();

		assertFalse(nameText.isEnabled(), "Name field did not disable after linking");
		assertEquals("expectedProjectName", nameText.getText(), "Name field did not update content after linking");

		bot.button("Cancel").click();
	}

	@Test
	public void testPresetFolderNameCreation() throws CoreException {
		SWTBotShell shell = openWizard();
		String firstPresetName = bot.textWithLabel("Project name").getText();
		IProject newProject = checkProjectCreate(shell, null);
		bot.closeAllEditors();

		openWizard();
		String secondPresetName = bot.textWithLabel("Project name").getText();

		assertNotEquals(firstPresetName, secondPresetName, "Pre-set project name is not unique from currently created project");

		bot.button("Cancel").click();
		newProject.delete(true, true, new NullProgressMonitor());
	}
}
