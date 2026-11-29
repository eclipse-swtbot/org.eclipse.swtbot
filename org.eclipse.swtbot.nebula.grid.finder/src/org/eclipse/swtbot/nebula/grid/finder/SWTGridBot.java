/*******************************************************************************
 * Copyright (c) 2026 Scott Dybiec and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Scott Dybiec - initial API and implementation
 *******************************************************************************/
package org.eclipse.swtbot.nebula.grid.finder;

import static org.eclipse.swtbot.swt.finder.matchers.WidgetMatcherFactory.allOf;
import static org.eclipse.swtbot.swt.finder.matchers.WidgetMatcherFactory.inGroup;
import static org.eclipse.swtbot.swt.finder.matchers.WidgetMatcherFactory.widgetOfType;
import static org.eclipse.swtbot.swt.finder.matchers.WidgetMatcherFactory.withId;
import static org.eclipse.swtbot.swt.finder.matchers.WidgetMatcherFactory.withLabel;

import org.eclipse.nebula.widgets.grid.Grid;
import org.eclipse.swt.widgets.Widget;
import org.eclipse.swtbot.nebula.grid.finder.widgets.SWTBotGrid;
import org.eclipse.swtbot.swt.finder.SWTBot;
import org.hamcrest.Matcher;

/**
 * A bot that finds Nebula {@link Grid} widgets, in the same ways {@link SWTBot} finds an SWT table.
 */
public class SWTGridBot extends SWTBot {

	public SWTGridBot() {
		super();
	}

	/**
	 * Constructs a bot based on the given parent Widget.
	 *
	 * @param parent the parent widget
	 */
	public SWTGridBot(Widget parent) {
		super(parent);
	}

	/**
	 * Constructs a bot based on the given parent SWTBot.
	 *
	 * @param bot the parent SWTBot
	 */
	public SWTGridBot(SWTBot bot) {
		super(bot.getFinder());
	}

	/**
	 * @return the first {@link SWTBotGrid}.
	 */
	public SWTBotGrid grid() {
		return grid(0);
	}

	/**
	 * @param index the index of the widget.
	 * @return the {@link SWTBotGrid} at <code>index</code>.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public SWTBotGrid grid(int index) {
		Matcher matcher = allOf(widgetOfType(Grid.class));
		return new SWTBotGrid((Grid) widget(matcher, index), matcher);
	}

	/**
	 * @param label the label on the widget.
	 * @return a {@link SWTBotGrid} with the specified <code>label</code>.
	 */
	public SWTBotGrid gridWithLabel(String label) {
		return gridWithLabel(label, 0);
	}

	/**
	 * @param label the label on the widget.
	 * @param index the index of the widget.
	 * @return a {@link SWTBotGrid} with the specified <code>label</code>.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public SWTBotGrid gridWithLabel(String label, int index) {
		Matcher matcher = allOf(widgetOfType(Grid.class), withLabel(label));
		return new SWTBotGrid((Grid) widget(matcher, index), matcher);
	}

	/**
	 * @param key the key set on the widget.
	 * @param value the value for the key.
	 * @return a {@link SWTBotGrid} with the specified <code>key/value</code>.
	 */
	public SWTBotGrid gridWithId(String key, String value) {
		return gridWithId(key, value, 0);
	}

	/**
	 * @param key the key set on the widget.
	 * @param value the value for the key.
	 * @param index the index of the widget.
	 * @return a {@link SWTBotGrid} with the specified <code>key/value</code>.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public SWTBotGrid gridWithId(String key, String value, int index) {
		Matcher matcher = allOf(widgetOfType(Grid.class), withId(key, value));
		return new SWTBotGrid((Grid) widget(matcher, index), matcher);
	}

	/**
	 * @param value the value for the key
	 *            {@link org.eclipse.swtbot.swt.finder.utils.SWTBotPreferences#DEFAULT_KEY}.
	 * @return a {@link SWTBotGrid} with the specified <code>value</code>.
	 */
	public SWTBotGrid gridWithId(String value) {
		return gridWithId(value, 0);
	}

	/**
	 * @param value the value for the key
	 *            {@link org.eclipse.swtbot.swt.finder.utils.SWTBotPreferences#DEFAULT_KEY}.
	 * @param index the index of the widget.
	 * @return a {@link SWTBotGrid} with the specified <code>value</code>.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public SWTBotGrid gridWithId(String value, int index) {
		Matcher matcher = allOf(widgetOfType(Grid.class), withId(value));
		return new SWTBotGrid((Grid) widget(matcher, index), matcher);
	}

	/**
	 * @param inGroup the text of the group the widget is in.
	 * @return a {@link SWTBotGrid} in the specified group.
	 */
	public SWTBotGrid gridInGroup(String inGroup) {
		return gridInGroup(inGroup, 0);
	}

	/**
	 * @param inGroup the text of the group the widget is in.
	 * @param index the index of the widget.
	 * @return a {@link SWTBotGrid} in the specified group.
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public SWTBotGrid gridInGroup(String inGroup, int index) {
		Matcher matcher = allOf(widgetOfType(Grid.class), inGroup(inGroup));
		return new SWTBotGrid((Grid) widget(matcher, index), matcher);
	}
}
