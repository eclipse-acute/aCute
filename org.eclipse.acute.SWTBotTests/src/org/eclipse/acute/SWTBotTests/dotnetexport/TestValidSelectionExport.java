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
package org.eclipse.acute.SWTBotTests.dotnetexport;

import static org.eclipse.swtbot.swt.finder.matchers.WidgetMatcherFactory.withRegex;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.eclipse.swtbot.eclipse.finder.waits.Conditions;
import org.eclipse.swtbot.eclipse.finder.widgets.SWTBotView;
import org.eclipse.swtbot.swt.finder.SWTBot;
import org.eclipse.swtbot.swt.finder.exceptions.WidgetNotFoundException;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotButton;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTree;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotTreeItem;
import org.junit.jupiter.api.Test;

public class TestValidSelectionExport extends AbstractExportWizardTest{

	 @Test
	 public void testValidSelectionExport() {
		openExportWizard();
		SWTBotButton finishButton = bot.button("Finish");
		assertTrue(finishButton.isEnabled(), "Should be able to Finish an export with a valid Project selected.");
		finishButton.click();

		// The console label carries a termination timestamp and pid after the name,
		// so match the prefix rather than the whole text.
		bot.waitUntil(Conditions.waitForWidget(withRegex("<terminated> \\.NET Core Export")), 30000);

		SWTBotView view = bot.viewByTitle("Project Explorer");
		SWTBotTree tree = new SWTBot(view.getWidget()).tree(0);
		SWTBotTreeItem projectItem = tree.getTreeItem(project.getName());

		try {
			projectItem.expand().getNode("bin");
		}catch (WidgetNotFoundException e) {
			SWTBotView consoleView = bot.viewByPartName("Console");
			fail("Export failed: "+ consoleView.bot().styledText().getText());
		}
	 }
}
