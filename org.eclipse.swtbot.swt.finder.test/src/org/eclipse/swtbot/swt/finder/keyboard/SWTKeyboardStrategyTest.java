/*******************************************************************************
 * Copyright (c) 2026 SWTBot Committers and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Lars Vogel - initial API and implementation
 *******************************************************************************/
package org.eclipse.swtbot.swt.finder.keyboard;

import static org.junit.Assert.assertEquals;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swtbot.swt.finder.test.AbstractSWTShellTest;
import org.eclipse.swtbot.swt.finder.utils.SWTBotPreferences;
import org.eclipse.swtbot.swt.finder.widgets.SWTBotText;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SWTKeyboardStrategyTest extends AbstractSWTShellTest {

	private String oldStrategy;
	private String oldLayout;

	@Override
	protected void createUI(Composite parent) {
		new Text(shell, SWT.BORDER);
	}

	@Before
	public void useSWTKeyboard() {
		oldStrategy = SWTBotPreferences.KEYBOARD_STRATEGY;
		oldLayout = SWTBotPreferences.KEYBOARD_LAYOUT;
		SWTBotPreferences.KEYBOARD_STRATEGY = SWTKeyboardStrategy.class.getName();
		SWTBotPreferences.KEYBOARD_LAYOUT = "EN_US";
	}

	@After
	public void restorePreferences() {
		SWTBotPreferences.KEYBOARD_STRATEGY = oldStrategy;
		SWTBotPreferences.KEYBOARD_LAYOUT = oldLayout;
	}

	@Test
	public void typesLowerAndUpperCaseLetters() {
		SWTBotText text = bot.text();
		text.setFocus();
		text.typeText("Run Me");
		assertEquals("Run Me", text.getText());
	}
}
