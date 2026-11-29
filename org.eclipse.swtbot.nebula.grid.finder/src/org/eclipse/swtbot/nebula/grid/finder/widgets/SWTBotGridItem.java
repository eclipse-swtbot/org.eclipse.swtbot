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

import org.eclipse.nebula.widgets.grid.GridItem;
import org.eclipse.swt.SWT;
import org.eclipse.swtbot.swt.finder.exceptions.WidgetNotFoundException;
import org.eclipse.swtbot.swt.finder.results.BoolResult;
import org.eclipse.swtbot.swt.finder.results.IntResult;
import org.eclipse.swtbot.swt.finder.results.StringResult;
import org.eclipse.swtbot.swt.finder.results.VoidResult;
import org.eclipse.swtbot.swt.finder.widgets.AbstractSWTBot;

/**
 * Drives one row of a Nebula Grid. Its clicks are the grid's: see {@link SWTBotGrid}.
 */
public class SWTBotGridItem extends AbstractSWTBot<GridItem> {

	private final SWTBotGrid grid;

	/**
	 * @param item the row.
	 * @param grid the bot of the grid the row is in.
	 * @throws WidgetNotFoundException if the item is <code>null</code> or disposed.
	 */
	public SWTBotGridItem(GridItem item, SWTBotGrid grid) throws WidgetNotFoundException {
		super(item);
		this.grid = grid;
	}

	/**
	 * @return the bot of the grid this row is in.
	 */
	public SWTBotGrid grid() {
		return grid;
	}

	/**
	 * @return this row's index, as {@link org.eclipse.nebula.widgets.grid.Grid#indexOf(GridItem)}
	 *         gives it.
	 */
	public int row() {
		return syncExec(new IntResult() {
			@Override
			public Integer run() {
				return widget.getParent().indexOf(widget);
			}
		});
	}

	/**
	 * @return the text of this row's first cell.
	 */
	@Override
	public String getText() {
		return getText(0);
	}

	/**
	 * @param column the column, by creation index.
	 * @return the text of this row's cell in that column.
	 */
	public String getText(final int column) {
		return syncExec(new StringResult() {
			@Override
			public String run() {
				return widget.getText(column);
			}
		});
	}

	/**
	 * Clicks this row's first cell. See {@link SWTBotGrid#click(int, int)}.
	 *
	 * @return this.
	 */
	public SWTBotGridItem click() {
		return click(0);
	}

	/**
	 * Clicks this row's cell in a column. See {@link SWTBotGrid#click(int, int)}.
	 *
	 * @param column the column, by creation index.
	 * @return this.
	 */
	public SWTBotGridItem click(int column) {
		grid.click(row(), column);
		return this;
	}

	/**
	 * Double-clicks this row's cell in a column. See {@link SWTBotGrid#doubleClick(int, int)}.
	 *
	 * @param column the column, by creation index.
	 * @return this.
	 */
	public SWTBotGridItem doubleClick(int column) {
		grid.doubleClick(row(), column);
		return this;
	}

	/**
	 * Selects this row alone. See {@link SWTBotGrid#select(int...)}.
	 *
	 * @return this.
	 */
	public SWTBotGridItem select() {
		grid.select(row());
		return this;
	}

	/**
	 * @return whether this row is selected.
	 */
	public boolean isSelected() {
		return grid.selectionIndices().contains(row());
	}

	// ---- checkboxes -----------------------------------------------------------------------------

	/**
	 * @param column the column, by creation index.
	 * @return whether this row's checkbox in that column is checked.
	 */
	public boolean isChecked(final int column) {
		return syncExec(new BoolResult() {
			@Override
			public Boolean run() {
				return widget.getChecked(column);
			}
		});
	}

	/**
	 * Checks this row's checkbox in a column, if it is not checked already.
	 *
	 * @param column the column, by creation index.
	 * @return this.
	 */
	public SWTBotGridItem check(int column) {
		if (!isChecked(column)) {
			toggleCheck(column);
		}
		return this;
	}

	/**
	 * Unchecks this row's checkbox in a column, if it is checked.
	 *
	 * @param column the column, by creation index.
	 * @return this.
	 */
	public SWTBotGridItem uncheck(int column) {
		if (isChecked(column)) {
			toggleCheck(column);
		}
		return this;
	}

	/**
	 * Toggles this row's checkbox in a column, as Grid's cell renderer does when its checkbox is
	 * clicked: the checked state flips, and the grid sends a selection event whose detail is
	 * {@link SWT#CHECK} and whose index is the column.
	 * <p>
	 * Done that way rather than by a click, because where a renderer draws the checkbox inside a cell
	 * is the renderer's business.
	 * </p>
	 *
	 * @param column the column, by creation index.
	 * @return this.
	 * @throws IllegalStateException if the column has no checkboxes or this cell's is disabled.
	 */
	public SWTBotGridItem toggleCheck(final int column) {
		grid.assertIsLegalCell(row(), column);
		boolean checkable = syncExec(new BoolResult() {
			@Override
			public Boolean run() {
				return widget.getParent().getColumn(column).isCheck() && widget.getCheckable(column);
			}
		});
		if (!checkable) {
			throw new IllegalStateException(SWTBotGrid.message("Column {0} of {1} has no checkbox that can be clicked.", column, grid)); //$NON-NLS-1$
		}
		asyncExec(new VoidResult() {
			@Override
			public void run() {
				widget.setChecked(column, !widget.getChecked(column));
				widget.fireCheckEvent(column);
			}
		});
		waitForTheDisplay();
		return this;
	}

	// ---- trees ----------------------------------------------------------------------------------

	/**
	 * @return whether this row's children are shown.
	 */
	public boolean isExpanded() {
		return syncExec(new BoolResult() {
			@Override
			public Boolean run() {
				return widget.isExpanded();
			}
		});
	}

	/**
	 * @return the number of this row's direct children.
	 */
	public int childCount() {
		return syncExec(new IntResult() {
			@Override
			public Integer run() {
				return widget.getItemCount();
			}
		});
	}

	/**
	 * Shows this row's children, as Grid's toggle does: the row expands and the grid sends
	 * {@link SWT#Expand} for it. Nothing happens to a row that is already expanded.
	 *
	 * @return this.
	 */
	public SWTBotGridItem expand() {
		return setExpanded(true, SWT.Expand);
	}

	/**
	 * Hides this row's children, as Grid's toggle does: the row collapses and the grid sends
	 * {@link SWT#Collapse} for it. Nothing happens to a row that is already collapsed.
	 *
	 * @return this.
	 */
	public SWTBotGridItem collapse() {
		return setExpanded(false, SWT.Collapse);
	}

	private SWTBotGridItem setExpanded(final boolean expanded, final int event) {
		if (childCount() == 0) {
			throw new IllegalStateException(SWTBotGrid.message("Row {0} of {1} has no children to show or hide.", row(), grid)); //$NON-NLS-1$
		}
		if (isExpanded() == expanded) {
			return this;
		}
		asyncExec(new VoidResult() {
			@Override
			public void run() {
				widget.setExpanded(expanded);
				widget.fireEvent(event);
			}
		});
		waitForTheDisplay();
		return this;
	}

	private void waitForTheDisplay() {
		syncExec(new VoidResult() {
			@Override
			public void run() {
				// Nothing: this returns once the display has run what was queued before it.
			}
		});
	}
}
