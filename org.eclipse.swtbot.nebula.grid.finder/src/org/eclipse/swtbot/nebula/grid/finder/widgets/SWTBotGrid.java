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
package org.eclipse.swtbot.nebula.grid.finder.widgets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.nebula.widgets.grid.Grid;
import org.eclipse.nebula.widgets.grid.GridColumn;
import org.eclipse.nebula.widgets.grid.GridColumnGroup;
import org.eclipse.nebula.widgets.grid.GridItem;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swtbot.swt.finder.ReferenceBy;
import org.eclipse.swtbot.swt.finder.SWTBotWidget;
import org.eclipse.swtbot.swt.finder.exceptions.WidgetNotFoundException;
import org.eclipse.swtbot.swt.finder.results.IntResult;
import org.eclipse.swtbot.swt.finder.results.ListResult;
import org.eclipse.swtbot.swt.finder.results.Result;
import org.eclipse.swtbot.swt.finder.results.StringResult;
import org.eclipse.swtbot.swt.finder.results.VoidResult;
import org.eclipse.swtbot.swt.finder.utils.MessageFormat;
import org.eclipse.swtbot.swt.finder.widgets.AbstractSWTBotControl;
import org.hamcrest.SelfDescribing;

/**
 * Drives a Nebula {@link Grid}.
 * <p>
 * Grid draws its own rows, cells and headers, so the SWT table API does not reach them. This bot
 * drives a Grid the way a person does: a click on a cell or a header is a mouse move, press and
 * release at that cell's or header's coordinates, and Grid's own handlers do the selecting, the
 * cell selection, the focus and the events. So a test sees what a user's click would have caused,
 * including whatever the application's listeners do with it.
 * </p>
 * <p>
 * Two things a person does through a renderer are done here the way the renderer does them, because
 * where a renderer draws its toggle or its checkbox is the renderer's business: a column group's
 * expand toggle ({@link SWTBotGridColumnGroup}) and a cell's checkbox ({@link SWTBotGridItem#check}).
 * </p>
 * <p>
 * Rows are indexed as {@link Grid#getItem(int)} indexes them, children of a tree included. Columns
 * are indexed by creation order, as {@link Grid#getColumn(int)} and {@link GridItem#getText(int)}
 * index them, whatever order they are displayed in.
 * </p>
 */
@SWTBotWidget(clasz = Grid.class, preferredName = "grid", referenceBy = { ReferenceBy.LABEL })
public class SWTBotGrid extends AbstractSWTBotControl<Grid> {

	/**
	 * @param grid the grid.
	 * @throws WidgetNotFoundException if the widget is <code>null</code> or disposed.
	 */
	public SWTBotGrid(Grid grid) throws WidgetNotFoundException {
		super(grid);
	}

	/**
	 * @param grid the grid.
	 * @param description the description of the widget, used in messages.
	 * @throws WidgetNotFoundException if the widget is <code>null</code> or disposed.
	 */
	public SWTBotGrid(Grid grid, SelfDescribing description) throws WidgetNotFoundException {
		super(grid, description);
	}

	// ---- reading --------------------------------------------------------------------------------

	/**
	 * @return the number of rows, every level of a tree included.
	 */
	public int rowCount() {
		return syncExec(new IntResult() {
			@Override
			public Integer run() {
				return widget.getItemCount();
			}
		});
	}

	/**
	 * @return the number of columns, hidden ones included.
	 */
	public int columnCount() {
		return syncExec(new IntResult() {
			@Override
			public Integer run() {
				return widget.getColumnCount();
			}
		});
	}

	/**
	 * @return each column's header text, in the order the columns are displayed, hidden ones
	 *         included.
	 */
	public List<String> columns() {
		return syncExec(new ListResult<String>() {
			@Override
			public List<String> run() {
				List<String> headers = new ArrayList<String>();
				for (int index : widget.getColumnOrder()) {
					headers.add(widget.getColumn(index).getText());
				}
				return headers;
			}
		});
	}

	/**
	 * @return the header text of each column that is shown, in display order. A column hidden by
	 *         {@link GridColumn#setVisible(boolean)} or by a collapsed column group is left out.
	 */
	public List<String> visibleColumns() {
		return syncExec(new ListResult<String>() {
			@Override
			public List<String> run() {
				List<String> headers = new ArrayList<String>();
				for (int index : widget.getColumnOrder()) {
					GridColumn column = widget.getColumn(index);
					if (column.isVisible()) {
						headers.add(column.getText());
					}
				}
				return headers;
			}
		});
	}

	/**
	 * @param row the row.
	 * @param column the column, by creation index.
	 * @return the text of that cell.
	 */
	public String cell(final int row, final int column) {
		assertIsLegalCell(row, column);
		return syncExec(new StringResult() {
			@Override
			public String run() {
				return widget.getItem(row).getText(column);
			}
		});
	}

	/**
	 * @param row the row.
	 * @param columnHeader the header text of the column.
	 * @return the text of that cell.
	 */
	public String cell(int row, String columnHeader) {
		return cell(row, indexOfColumn(columnHeader));
	}

	/**
	 * @param columnHeader the header text of a column.
	 * @return its creation index.
	 * @throws IllegalArgumentException if no column has that header.
	 */
	public int indexOfColumn(final String columnHeader) {
		int index = syncExec(new IntResult() {
			@Override
			public Integer run() {
				GridColumn[] all = widget.getColumns();
				for (int i = 0; i < all.length; i++) {
					if (all[i].getText().equals(columnHeader)) {
						return i;
					}
				}
				return -1;
			}
		});
		if (index < 0) {
			throw new IllegalArgumentException(message("No column has the header ''{0}''. The headers are {1}.", //$NON-NLS-1$
					columnHeader, columns()));
		}
		return index;
	}

	// ---- rows, columns and groups ---------------------------------------------------------------

	/**
	 * @param row the row.
	 * @return a bot for that row.
	 */
	public SWTBotGridItem getGridItem(final int row) {
		assertIsLegalRow(row);
		GridItem item = syncExec(new Result<GridItem>() {
			@Override
			public GridItem run() {
				return widget.getItem(row);
			}
		});
		return new SWTBotGridItem(item, this);
	}

	/**
	 * @param text the text of a row's first cell.
	 * @return a bot for the first row whose first cell has that text.
	 * @throws WidgetNotFoundException if no row does.
	 */
	public SWTBotGridItem getGridItem(final String text) {
		GridItem item = syncExec(new Result<GridItem>() {
			@Override
			public GridItem run() {
				for (GridItem each : widget.getItems()) {
					if (text.equals(each.getText(0))) {
						return each;
					}
				}
				return null;
			}
		});
		if (item == null) {
			throw new WidgetNotFoundException(message("No row of {0} has ''{1}'' in its first cell.", this, text)); //$NON-NLS-1$
		}
		return new SWTBotGridItem(item, this);
	}

	/**
	 * @param columnHeader the header text of a column.
	 * @return a bot for that column's header.
	 */
	public SWTBotGridColumn header(String columnHeader) {
		final int index = indexOfColumn(columnHeader);
		GridColumn column = syncExec(new Result<GridColumn>() {
			@Override
			public GridColumn run() {
				return widget.getColumn(index);
			}
		});
		return new SWTBotGridColumn(column, this);
	}

	/**
	 * @param text the text of a column group's header.
	 * @return a bot for that column group.
	 * @throws WidgetNotFoundException if no column group has that text.
	 */
	public SWTBotGridColumnGroup columnGroup(final String text) {
		GridColumnGroup group = syncExec(new Result<GridColumnGroup>() {
			@Override
			public GridColumnGroup run() {
				for (GridColumnGroup each : widget.getColumnGroups()) {
					if (text.equals(each.getText())) {
						return each;
					}
				}
				return null;
			}
		});
		if (group == null) {
			throw new WidgetNotFoundException(message("{0} has no column group ''{1}''.", this, text)); //$NON-NLS-1$
		}
		return new SWTBotGridColumnGroup(group, this);
	}

	// ---- clicking -------------------------------------------------------------------------------

	/**
	 * Clicks a cell with the left button, as a person would: Grid selects the row, or the cell when
	 * cell selection is on, moves its focus there and sends its own selection event.
	 *
	 * @param row the row.
	 * @param column the column, by creation index.
	 */
	public void click(int row, int column) {
		click(row, column, SWT.NONE);
	}

	/**
	 * Clicks a cell with the left button while modifier keys are held, for example
	 * {@link SWT#MOD1} to add a row to the selection or {@link SWT#MOD2} to extend it.
	 *
	 * @param row the row.
	 * @param column the column, by creation index.
	 * @param modifiers the keys held, as an SWT state mask.
	 */
	public void click(int row, int column, int modifiers) {
		Point centre = cellCentre(row, column);
		clickAt(centre.x, centre.y, modifiers);
	}

	/**
	 * Double-clicks a cell. Grid sends its default selection event, or, where nothing listens for
	 * one, expands or collapses a tree row.
	 *
	 * @param row the row.
	 * @param column the column, by creation index.
	 */
	public void doubleClick(int row, int column) {
		Point centre = cellCentre(row, column);
		doubleClickAt(centre.x, centre.y);
	}

	// ---- selection ------------------------------------------------------------------------------

	/**
	 * Selects rows directly, as {@link Grid#setSelection(int[])} does, and then sends the selection
	 * event a person's selection would have sent. Use {@link #click(int, int, int)} instead to go
	 * through Grid's own mouse handling.
	 *
	 * @param rows the rows to select.
	 */
	public void select(final int... rows) {
		waitForEnabled();
		for (int row : rows) {
			assertIsLegalRow(row);
		}
		setFocus();
		final GridItem[] last = new GridItem[1];
		syncExec(new VoidResult() {
			@Override
			public void run() {
				widget.setSelection(rows);
				last[0] = rows.length == 0 ? null : widget.getItem(rows[rows.length - 1]);
			}
		});
		Event event = createEvent();
		event.item = last[0];
		notify(SWT.Selection, event);
	}

	/**
	 * Clears the selection and sends a selection event, as {@link #select(int...)} does.
	 */
	public void unselect() {
		select();
	}

	/**
	 * @return the selected rows, in ascending order.
	 */
	public List<Integer> selectionIndices() {
		return syncExec(new ListResult<Integer>() {
			@Override
			public List<Integer> run() {
				int[] indices = widget.getSelectionIndices();
				Arrays.sort(indices);
				List<Integer> rows = new ArrayList<Integer>();
				for (int index : indices) {
					rows.add(index);
				}
				return rows;
			}
		});
	}

	/**
	 * @return the number of selected rows.
	 */
	public int selectionCount() {
		return selectionIndices().size();
	}

	/**
	 * @return the selected cells, each as <code>(column, row)</code> the way Grid states them. Empty
	 *         when cell selection is off, since Grid clears its cell selection when it is turned off.
	 */
	public List<Point> cellSelection() {
		return syncExec(new ListResult<Point>() {
			@Override
			public List<Point> run() {
				return new ArrayList<Point>(Arrays.asList(widget.getCellSelection()));
			}
		});
	}

	/**
	 * @return the focused cell as <code>(column, row)</code>, or <code>null</code> when there is
	 *         none, or when cell selection is off, as Grid itself answers then.
	 */
	public Point focusCell() {
		return syncExec(new Result<Point>() {
			@Override
			public Point run() {
				Point cell = widget.getFocusCell();
				return cell == null || cell.x < 0 || cell.y < 0 ? null : cell;
			}
		});
	}

	// ---- for the row, column and group bots -----------------------------------------------------

	/**
	 * Scrolls a cell into view and returns its centre in the grid's coordinates.
	 */
	Point cellCentre(final int row, final int column) {
		assertIsLegalCell(row, column);
		waitForEnabled();
		Rectangle bounds = syncExec(new Result<Rectangle>() {
			@Override
			public Rectangle run() {
				GridItem item = widget.getItem(row);
				GridColumn col = widget.getColumn(column);
				if (!col.isVisible()) {
					return null;
				}
				widget.showItem(item);
				widget.showColumn(col);
				return item.getBounds(column);
			}
		});
		if (bounds == null) {
			throw new IllegalStateException(message("Column {0} of {1} is hidden, so none of its cells can be clicked.", //$NON-NLS-1$
					column, this));
		}
		if (bounds.width <= 0 || bounds.height <= 0) {
			throw new IllegalStateException(message("Cell ({0}, {1}) of {2} is not on screen.", row, column, this)); //$NON-NLS-1$
		}
		return new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
	}

	/**
	 * Scrolls a column into view and returns a point on its header, below its group's header if it
	 * has one, in the grid's coordinates.
	 * <p>
	 * Found by asking Grid which column is under each point of the header row, so it is wherever
	 * Grid itself would say a click landed, row header, scrolling and column order included.
	 * </p>
	 */
	Point headerCentre(final GridColumn column) {
		waitForEnabled();
		Point point = syncExec(new Result<Point>() {
			@Override
			public Point run() {
				if (!widget.getHeaderVisible() || !column.isVisible()) {
					return null;
				}
				widget.showColumn(column);
				int top = column.getColumnGroup() == null ? 0 : widget.getGroupHeaderHeight();
				int y = top + (widget.getHeaderHeight() - top) / 2;
				int width = widget.getClientArea().width;
				int first = -1;
				int last = -1;
				for (int x = 0; x < width; x++) {
					if (widget.getColumn(new Point(x, y)) == column) {
						if (first < 0) {
							first = x;
						}
						last = x;
					} else if (first >= 0) {
						break;
					}
				}
				return first < 0 ? null : new Point((first + last) / 2, y);
			}
		});
		if (point == null) {
			throw new IllegalStateException(message("{0} shows no header for that column: the headers are hidden, the column is hidden, or it is off screen.", //$NON-NLS-1$
					this));
		}
		return point;
	}

	/**
	 * A left click at a point in the grid's coordinates: a move there first, then a press and a
	 * release. The move is what Grid computes its hover state from, and its press acts on that state:
	 * with the pointer last seen on a column's resize edge, a press without the move would start a
	 * resize instead of selecting the cell.
	 */
	void clickAt(int x, int y, int modifiers) {
		log.debug("Clicking on {} at ({}, {})", this, x, y); //$NON-NLS-1$
		notify(SWT.MouseEnter, createMouseEvent(x, y, 0, modifiers, 0));
		notify(SWT.MouseMove, createMouseEvent(x, y, 0, modifiers, 0));
		notify(SWT.MouseDown, createMouseEvent(x, y, 1, modifiers, 1));
		notify(SWT.MouseUp, createMouseEvent(x, y, 1, modifiers | SWT.BUTTON1, 1));
		notify(SWT.MouseExit, createMouseEvent(x, y, 0, modifiers, 0));
	}

	/**
	 * A left double click at a point in the grid's coordinates, in the order SWT delivers one.
	 */
	void doubleClickAt(int x, int y) {
		log.debug("Double-clicking on {} at ({}, {})", this, x, y); //$NON-NLS-1$
		notify(SWT.MouseEnter, createMouseEvent(x, y, 0, SWT.NONE, 0));
		notify(SWT.MouseMove, createMouseEvent(x, y, 0, SWT.NONE, 0));
		notify(SWT.MouseDown, createMouseEvent(x, y, 1, SWT.NONE, 1));
		notify(SWT.MouseUp, createMouseEvent(x, y, 1, SWT.BUTTON1, 1));
		notify(SWT.MouseDown, createMouseEvent(x, y, 1, SWT.NONE, 2));
		notify(SWT.MouseDoubleClick, createMouseEvent(x, y, 1, SWT.NONE, 2));
		notify(SWT.MouseUp, createMouseEvent(x, y, 1, SWT.BUTTON1, 2));
		notify(SWT.MouseExit, createMouseEvent(x, y, 0, SWT.NONE, 0));
	}

	/** A message for an exception, formatted as {@link java.text.MessageFormat} formats one. */
	static String message(String pattern, Object... arguments) {
		return MessageFormat.format(pattern, arguments).toString();
	}

	void assertIsLegalRow(int row) {
		int rows = rowCount();
		if (row < 0 || row >= rows) {
			throw new IllegalArgumentException(message("{0} has {1} rows, so it has no row {2}.", this, rows, row)); //$NON-NLS-1$
		}
	}

	void assertIsLegalCell(int row, int column) {
		assertIsLegalRow(row);
		int columns = columnCount();
		if (column < 0 || column >= columns) {
			throw new IllegalArgumentException(message("{0} has {1} columns, so it has no column {2}.", this, columns, column)); //$NON-NLS-1$
		}
	}
}
