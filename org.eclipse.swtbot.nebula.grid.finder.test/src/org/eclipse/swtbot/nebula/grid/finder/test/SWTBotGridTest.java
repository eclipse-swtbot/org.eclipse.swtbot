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
package org.eclipse.swtbot.nebula.grid.finder.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.nebula.widgets.grid.Grid;
import org.eclipse.nebula.widgets.grid.GridColumn;
import org.eclipse.nebula.widgets.grid.GridColumnGroup;
import org.eclipse.nebula.widgets.grid.GridItem;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swtbot.nebula.grid.finder.SWTGridBot;
import org.eclipse.swtbot.nebula.grid.finder.widgets.SWTBotGrid;
import org.eclipse.swtbot.nebula.grid.finder.widgets.SWTBotGridColumnGroup;
import org.eclipse.swtbot.nebula.grid.finder.widgets.SWTBotGridItem;
import org.eclipse.swtbot.swt.finder.exceptions.WidgetNotFoundException;
import org.eclipse.swtbot.swt.finder.junit.SWTBotJunit4ClassRunner;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Drives a real Grid and reads back what its own handlers did. Each click goes through Grid's mouse
 * handling, so what is asserted is what a person's click would have caused: the selection, the cell
 * selection, the focus, and the events the application's listeners saw.
 * <p>
 * The grid has a tree row with two children at the top, then {@value #FLAT_ROWS} plain rows, so a
 * click on a late row has to scroll first. Its columns are a tree column, a plain column, a
 * toggleable group of a column shown either way and a column shown only when it is expanded, and
 * a checkbox column.
 * </p>
 */
@RunWith(SWTBotJunit4ClassRunner.class)
public class SWTBotGridTest {

	private static final int FLAT_ROWS = 200;

	private static final int TITLE = 0;
	private static final int ARTIST = 1;
	private static final int YEAR = 2;
	private static final int LABEL = 3;
	private static final int OWNED = 4;

	private SWTGridBot bot;
	private Shell shell;
	private Grid grid;

	/** What the grid's listeners saw, written and read on the UI thread only. */
	private final List<String> events = new ArrayList<String>();

	@Before
	public void setUp() {
		bot = new SWTGridBot();
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				shell = new Shell(Display.getDefault());
				shell.setText("Nebula Grid Test");
				shell.setLayout(new FillLayout());
				grid = createGrid(shell);
				shell.setSize(700, 400);
				shell.open();
			}
		});
	}

	private Grid createGrid(Shell parent) {
		Grid g = new Grid(parent, SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL | SWT.BORDER);
		g.setHeaderVisible(true);

		GridColumn title = column(g, null, "Title", SWT.NONE);
		title.setTree(true);
		column(g, null, "Artist", SWT.NONE);
		GridColumnGroup details = new GridColumnGroup(g, SWT.TOGGLE);
		details.setText("Details");
		// Shown whether the group is expanded or collapsed, which is Grid's default.
		GridColumn year = column(g, details, "Year", SWT.NONE);
		// Shown only while the group is expanded: not part of its collapsed summary.
		GridColumn label = column(g, details, "Label", SWT.NONE);
		label.setSummary(false);
		column(g, null, "Owned", SWT.CHECK);

		GridItem album = new GridItem(g, SWT.NONE);
		album.setText(TITLE, "Kind of Blue");
		album.setText(ARTIST, "Miles Davis");
		album.setText(YEAR, "1959");
		album.setText(LABEL, "Columbia");
		for (String track : new String[] { "So What", "Freddie Freeloader" }) {
			GridItem child = new GridItem(album, SWT.NONE);
			child.setText(TITLE, track);
		}
		for (int i = 0; i < FLAT_ROWS; i++) {
			GridItem row = new GridItem(g, SWT.NONE);
			row.setText(TITLE, "Album " + i);
			row.setText(ARTIST, "Artist " + i);
			row.setText(YEAR, String.valueOf(1960 + i % 60));
			row.setText(LABEL, "Label " + i);
		}

		g.addListener(SWT.Selection, e -> events.add("Selection " + describe(e)));
		g.addListener(SWT.DefaultSelection, e -> events.add("DefaultSelection " + describe(e)));
		g.addListener(SWT.Expand, e -> events.add("Expand " + describe(e)));
		g.addListener(SWT.Collapse, e -> events.add("Collapse " + describe(e)));
		title.addListener(SWT.Selection, e -> events.add("Header Title"));
		year.addListener(SWT.Selection, e -> events.add("Header Year"));
		details.addListener(SWT.Expand, e -> events.add("Group expanded"));
		details.addListener(SWT.Collapse, e -> events.add("Group collapsed"));
		return g;
	}

	private static GridColumn column(Grid g, GridColumnGroup group, String text, int style) {
		GridColumn column = group == null ? new GridColumn(g, style) : new GridColumn(group, style);
		column.setText(text);
		column.setWidth(110);
		return column;
	}

	private String describe(Event e) {
		String row = e.item instanceof GridItem ? String.valueOf(grid.indexOf((GridItem) e.item)) : "none";
		return "row=" + row + (e.detail == SWT.CHECK ? " check column=" + e.index : "");
	}

	private List<String> events() {
		final List<String> copy = new ArrayList<String>();
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				copy.addAll(events);
				events.clear();
			}
		});
		return copy;
	}

	@After
	public void tearDown() {
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				if (shell != null) {
					shell.dispose();
				}
			}
		});
	}

	// ---- reading --------------------------------------------------------------------------------

	@Test
	public void readsTheGridAsItIsLaidOut() {
		SWTBotGrid g = bot.grid();
		assertEquals(3 + FLAT_ROWS, g.rowCount());
		assertEquals(5, g.columnCount());
		assertEquals(Arrays.asList("Title", "Artist", "Year", "Label", "Owned"), g.columns());
		assertEquals("Miles Davis", g.cell(0, ARTIST));
		assertEquals("Columbia", g.cell(0, "Label"));
		assertEquals("Album 7", g.getGridItem(10).getText());
		assertEquals(10, g.getGridItem("Album 7").row());
	}

	@Test
	public void saysWhichColumnsTheHeaderShows() {
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				grid.getColumn(ARTIST).setVisible(false);
			}
		});
		assertEquals(Arrays.asList("Title", "Year", "Label", "Owned"), bot.grid().visibleColumns());
	}

	@Test(expected = WidgetNotFoundException.class)
	public void aRowThatIsNotThereIsNotFound() {
		bot.grid().getGridItem("No such album");
	}

	@Test(expected = IllegalArgumentException.class)
	public void aColumnThatIsNotThereIsRefused() {
		bot.grid().cell(0, "No such column");
	}

	// ---- clicking -------------------------------------------------------------------------------

	@Test
	public void aClickSelectsTheRowThroughGridItself() {
		bot.grid().click(4, ARTIST);
		assertEquals(Arrays.asList(4), bot.grid().selectionIndices());
		assertEquals("one selection event, from Grid, naming the row", Arrays.asList("Selection row=4"), events());
	}

	@Test
	public void aClickWithMod1AddsToTheSelection() {
		SWTBotGrid g = bot.grid();
		g.click(4, TITLE);
		g.click(6, TITLE, SWT.MOD1);
		assertEquals(Arrays.asList(4, 6), g.selectionIndices());
	}

	@Test
	public void aClickWithShiftExtendsTheSelection() {
		SWTBotGrid g = bot.grid();
		g.click(4, TITLE);
		g.click(7, TITLE, SWT.MOD2);
		assertEquals(Arrays.asList(4, 5, 6, 7), g.selectionIndices());
	}

	@Test
	public void aClickOnARowOffScreenScrollsToItFirst() {
		bot.grid().click(3 + FLAT_ROWS - 1, TITLE);
		assertEquals(Arrays.asList(3 + FLAT_ROWS - 1), bot.grid().selectionIndices());
	}

	@Test
	public void aClickWhileThePointerRestsOnAResizeEdgeStillSelects() {
		// Grid decides on a press from where the last move left the pointer. Rest it on the edge
		// between Title and Artist in the header, where a press starts a resize, then click a cell.
		final int[] titleWidth = new int[1];
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				titleWidth[0] = grid.getColumn(TITLE).getWidth();
				Event move = new Event();
				move.x = titleWidth[0];
				move.y = grid.getHeaderHeight() - 2;
				grid.notifyListeners(SWT.MouseMove, move);
			}
		});
		bot.grid().click(4, ARTIST);
		assertEquals(Arrays.asList(4), bot.grid().selectionIndices());
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				assertEquals("no column was resized", titleWidth[0], grid.getColumn(TITLE).getWidth());
			}
		});
	}

	@Test
	public void aClickSelectsACellWhenCellSelectionIsOn() {
		Display.getDefault().syncExec(new Runnable() {
			@Override
			public void run() {
				grid.setCellSelectionEnabled(true);
			}
		});
		assertNull("no cell has the focus before one is clicked", bot.grid().focusCell());
		bot.grid().click(5, YEAR);
		assertEquals(Arrays.asList(new Point(YEAR, 5)), bot.grid().cellSelection());
		assertEquals(new Point(YEAR, 5), bot.grid().focusCell());
	}

	@Test
	public void withCellSelectionOffThereIsNoCellSelection() {
		bot.grid().click(5, YEAR);
		assertTrue(bot.grid().cellSelection().isEmpty());
		assertNull(bot.grid().focusCell());
	}

	@Test
	public void aDoubleClickSendsTheDefaultSelection() {
		bot.grid().doubleClick(8, ARTIST);
		assertTrue(events().contains("DefaultSelection row=8"));
	}

	@Test
	public void aHiddenColumnsCellsCannotBeClicked() {
		bot.grid().columnGroup("Details").collapse();
		try {
			bot.grid().click(4, LABEL);
			fail("a cell of a hidden column was clicked");
		} catch (IllegalStateException expected) {
			assertTrue(bot.grid().selectionIndices().isEmpty());
		}
	}

	// ---- headers and groups ---------------------------------------------------------------------

	@Test
	public void aHeaderClickReachesTheColumn() {
		bot.grid().header("Title").click();
		assertEquals(Arrays.asList("Header Title"), events());
		assertTrue("a header click selects no row", bot.grid().selectionIndices().isEmpty());
	}

	@Test
	public void aHeaderUnderAGroupHeaderIsClickedBelowIt() {
		bot.grid().header("Year").click();
		assertEquals(Arrays.asList("Header Year"), events());
	}

	@Test
	public void aGroupCollapsesToItsSummaryColumnsAndExpandsAgain() {
		SWTBotGridColumnGroup details = bot.grid().columnGroup("Details");
		assertTrue(details.isExpanded());
		assertEquals(Arrays.asList("Year", "Label"), details.columns());

		details.collapse();
		assertFalse(details.isExpanded());
		assertEquals(Arrays.asList("Title", "Artist", "Year", "Owned"), bot.grid().visibleColumns());
		assertFalse(bot.grid().header("Label").isVisible());

		details.expand();
		assertTrue(details.isExpanded());
		assertEquals(Arrays.asList("Group collapsed", "Group expanded"), events());
		assertEquals(Arrays.asList("Title", "Artist", "Year", "Label", "Owned"), bot.grid().visibleColumns());
	}

	@Test
	public void aGroupAlreadyThereIsLeftAlone() {
		bot.grid().columnGroup("Details").expand();
		assertTrue(events().isEmpty());
	}

	@Test
	public void aHeaderSaysWhichGroupItIsIn() {
		assertEquals("Details", bot.grid().header("Label").columnGroup());
		assertNull(bot.grid().header("Artist").columnGroup());
	}

	// ---- checkboxes and trees -------------------------------------------------------------------

	@Test
	public void checkingACellSendsTheCheckEventGridSends() {
		SWTBotGridItem row = bot.grid().getGridItem(5);
		row.check(OWNED);
		assertTrue(row.isChecked(OWNED));
		assertEquals(Arrays.asList("Selection row=5 check column=" + OWNED), events());

		row.check(OWNED);
		assertTrue("checking a checked box changes nothing", events().isEmpty());

		row.uncheck(OWNED);
		assertFalse(row.isChecked(OWNED));
		assertEquals(Arrays.asList("Selection row=5 check column=" + OWNED), events());
	}

	@Test(expected = IllegalStateException.class)
	public void aColumnWithNoCheckboxesCannotBeChecked() {
		bot.grid().getGridItem(5).check(ARTIST);
	}

	@Test
	public void aTreeRowExpandsAndCollapsesWithTheGridsEvents() {
		SWTBotGridItem album = bot.grid().getGridItem("Kind of Blue");
		assertEquals(2, album.childCount());
		assertFalse(album.isExpanded());

		album.expand();
		assertTrue(album.isExpanded());
		bot.grid().click(2, TITLE);
		assertEquals(Arrays.asList(2), bot.grid().selectionIndices());

		album.collapse();
		assertFalse(album.isExpanded());
		List<String> seen = events();
		assertEquals("Expand row=0", seen.get(0));
		assertEquals("Collapse row=0", seen.get(seen.size() - 1));
	}

	@Test(expected = IllegalStateException.class)
	public void aRowWithNoChildrenCannotExpand() {
		bot.grid().getGridItem(5).expand();
	}

	// ---- selecting directly ---------------------------------------------------------------------

	@Test
	public void selectSetsTheSelectionAndSaysSo() {
		SWTBotGrid g = bot.grid();
		g.select(3, 9);
		assertEquals(Arrays.asList(3, 9), g.selectionIndices());
		assertEquals(2, g.selectionCount());
		assertTrue(g.getGridItem(9).isSelected());
		assertEquals(Arrays.asList("Selection row=9"), events());

		g.unselect();
		assertEquals(0, g.selectionCount());
	}
}
