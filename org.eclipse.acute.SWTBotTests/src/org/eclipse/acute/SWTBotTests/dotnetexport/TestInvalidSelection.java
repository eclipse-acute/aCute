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

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.eclipse.core.runtime.CoreException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestInvalidSelection extends AbstractExportWizardTest {
	@BeforeEach
	@Override
	public void setup() throws CoreException {
		buildEmptyProject();
	}
	
	@Test
	public void testInvalidSelection() {
		openExportWizard();
		assertFalse(bot.button("Finish").isEnabled(), "Should not be able to Finish an export without a selected Project.");
	}
	
	@AfterEach
	@Override
	public void tearDown() throws CoreException {
		bot.button("Cancel").click();
		super.tearDown();
	}
}
