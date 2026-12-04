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

package org.eclipse.acute.SWTBotTests.dotnettest;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.acute.SWTBotTests.AbstractDotnetTest;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.swtbot.swt.finder.waits.Conditions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestConfiguration extends AbstractDotnetTest {
	private String name = "Test_config1";

	@BeforeEach
	@Override
	public void setup() throws CoreException {
		super.buildEmptyProject();

		csprojFile = this.project.getFile("Project.Tests.csproj");
		csprojFile.create(getClass().getResourceAsStream("project.csproj"), true, new NullProgressMonitor());

		csharpSourceFile = this.project.getFile("ProjectTestsPass.cs");
		csharpSourceFile.create(getClass().getResourceAsStream(csharpSourceFile.getName()), true,
				new NullProgressMonitor());

		bot.menu("Run").menu("Run Configurations...").click();

		bot.shell("Run Configurations").activate();
		bot.tree().select(".NET Core Test");
		bot.toolbarButtonWithTooltip("New launch configuration").click();
		bot.textWithLabel("Project:").setText(ResourcesPlugin.getWorkspace().getRoot().getLocation().toString()
				+ csprojFile.getFullPath().toPortableString());
		bot.textWithLabel("Name:").setText(name);
	}

	@Test
	public void testSelectTestMethod() {
		bot.radio("Run a single test").click();
		bot.button("\uD83D\uDD0ESearch", 0).click();
		// The first search shells out to "dotnet restore" and "dotnet test
		// --list-tests", which builds the project and runs test discovery before
		// the dialog can open. Allow for that on a loaded machine; the second
		// search reuses the cached result.
		bot.waitUntil(Conditions.shellIsActive("Class Selection"), 120000);
		bot.button("OK").click();

		String className = bot.textWithLabel("Test class:").getText();

		bot.button("\uD83D\uDD0ESearch", 1).click();
		bot.waitUntil(Conditions.shellIsActive("Method Selection from \"" + className + "\""));
		assertTrue(bot.button("OK").isEnabled(), "No methods found for selected class");
		bot.button("OK").click();

		bot.button("Apply").click();
		bot.button("Close").click();
	}

	@AfterEach
	@Override
	public void tearDown() throws CoreException {
		bot.menu("Run").menu("Run Configurations...").click();

		bot.shell("Run Configurations").activate();
		bot.tree().expandNode(".NET Core Test").select(name);

		bot.toolbarButtonWithTooltip("Delete selected launch configuration(s)").click();
		bot.shell("Confirm Launch Configuration Deletion").activate();
		bot.button("Delete").click();

		bot.shell("Run Configurations").activate();
		bot.button("Close").click();

		super.tearDown();
	}
}