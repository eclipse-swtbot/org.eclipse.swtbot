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

import org.eclipse.nebula.widgets.grid.GridColumn;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swtbot.swt.finder.exceptions.WidgetNotFoundException;
import org.eclipse.swtbot.swt.finder.results.BoolResult;
import org.eclipse.swtbot.swt.finder.results.IntResult;
import org.eclipse.swtbot.swt.finder.results.StringResult;
import org.eclipse.swtbot.swt.finder.widgets.AbstractSWTBot;

/**
 * Drives one column header of a Nebula Grid. Its clicks are the grid's: see {@link SWTBotGrid}.
 */
public class SWTBotGridColumn extends AbstractSWTBot<GridColumn> {

	private final SWTBotGrid grid;

	/**
	 * @param column the column.
	 * @param grid the bot of the grid the column is in.
	 * @throws WidgetNotFoundException if the column is <code>null</code> or disposed.
	 */
	public SWTBotGridColumn(GridColumn column, SWTBotGrid grid) throws WidgetNotFoundException {
		super(column);
		this.grid = grid;
	}

	/**
	 * Clicks this column's header, as a person would: Grid draws it pressed and then sends the
	 * column's own selection event, which is where an application sorts.
	 *
	 * @return this.
	 * @throws IllegalStateException if the header is not shown.
	 */
	public SWTBotGridColumn click() {
		Point point = grid.headerCentre(widget);
		grid.clickAt(point.x, point.y, SWT.NONE);
		return this;
	}

	/**
	 * @return the header text.
	 */
	@Override
	public String getText() {
		return syncExec(new StringResult() {
			@Override
			public String run() {
				return widget.getText();
			}
		});
	}

	/**
	 * @return whether the column is shown: not hidden by
	 *         {@link GridColumn#setVisible(boolean)}, nor by a collapsed column group.
	 */
	public boolean isVisible() {
		return syncExec(new BoolResult() {
			@Override
			public Boolean run() {
				return widget.isVisible();
			}
		});
	}

	/**
	 * @return the column's width in pixels.
	 */
	public int width() {
		return syncExec(new IntResult() {
			@Override
			public Integer run() {
				return widget.getWidth();
			}
		});
	}

	/**
	 * @return the sort direction the header shows: {@link SWT#UP}, {@link SWT#DOWN} or
	 *         {@link SWT#NONE}.
	 */
	public int sort() {
		return syncExec(new IntResult() {
			@Override
			public Integer run() {
				return widget.getSort();
			}
		});
	}

	/**
	 * @return the text of the column group this column is in, or <code>null</code> for none.
	 */
	public String columnGroup() {
		return syncExec(new StringResult() {
			@Override
			public String run() {
				return widget.getColumnGroup() == null ? null : widget.getColumnGroup().getText();
			}
		});
	}
}
