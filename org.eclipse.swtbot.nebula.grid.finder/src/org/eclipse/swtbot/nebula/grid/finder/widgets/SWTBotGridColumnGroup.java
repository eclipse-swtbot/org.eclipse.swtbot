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
import java.util.List;

import org.eclipse.nebula.widgets.grid.GridColumn;
import org.eclipse.nebula.widgets.grid.GridColumnGroup;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swtbot.swt.finder.exceptions.WidgetNotFoundException;
import org.eclipse.swtbot.swt.finder.results.BoolResult;
import org.eclipse.swtbot.swt.finder.results.ListResult;
import org.eclipse.swtbot.swt.finder.results.StringResult;
import org.eclipse.swtbot.swt.finder.results.VoidResult;
import org.eclipse.swtbot.swt.finder.widgets.AbstractSWTBot;

/**
 * Drives one column group of a Nebula Grid: the header over several columns that, with
 * {@link SWT#TOGGLE}, a person can collapse to its summary columns and expand again.
 * <p>
 * {@link #expand()} and {@link #collapse()} do what Grid's group header renderer does when its
 * toggle is clicked: the group's expanded state flips, and the group sends {@link SWT#Expand} or
 * {@link SWT#Collapse}. They do not click, because where a renderer draws its toggle is the
 * renderer's business.
 * </p>
 */
public class SWTBotGridColumnGroup extends AbstractSWTBot<GridColumnGroup> {

	private final SWTBotGrid grid;

	/**
	 * @param group the column group.
	 * @param grid the bot of the grid the group is in.
	 * @throws WidgetNotFoundException if the group is <code>null</code> or disposed.
	 */
	public SWTBotGridColumnGroup(GridColumnGroup group, SWTBotGrid grid) throws WidgetNotFoundException {
		super(group);
		this.grid = grid;
	}

	/**
	 * @return the group header's text.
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
	 * @return whether the group is expanded, showing its detail columns.
	 */
	public boolean isExpanded() {
		return syncExec(new BoolResult() {
			@Override
			public Boolean run() {
				return widget.getExpanded();
			}
		});
	}

	/**
	 * @return the header text of each of the group's columns, in creation order.
	 */
	public List<String> columns() {
		return syncExec(new ListResult<String>() {
			@Override
			public List<String> run() {
				List<String> headers = new ArrayList<String>();
				for (GridColumn column : widget.getColumns()) {
					headers.add(column.getText());
				}
				return headers;
			}
		});
	}

	/**
	 * Expands the group, as its toggle does. Nothing happens to a group that is already expanded.
	 *
	 * @return this.
	 */
	public SWTBotGridColumnGroup expand() {
		return setExpanded(true);
	}

	/**
	 * Collapses the group, as its toggle does. Nothing happens to a group that is already
	 * collapsed.
	 *
	 * @return this.
	 */
	public SWTBotGridColumnGroup collapse() {
		return setExpanded(false);
	}

	private SWTBotGridColumnGroup setExpanded(final boolean expanded) {
		boolean toggles = syncExec(new BoolResult() {
			@Override
			public Boolean run() {
				return (widget.getStyle() & SWT.TOGGLE) != 0;
			}
		});
		if (!toggles) {
			throw new IllegalStateException(SWTBotGrid.message("Column group ''{0}'' of {1} has no toggle: it was not made with SWT.TOGGLE.", //$NON-NLS-1$
					getText(), grid));
		}
		if (isExpanded() == expanded) {
			return this;
		}
		asyncExec(new VoidResult() {
			@Override
			public void run() {
				widget.setExpanded(expanded);
				widget.notifyListeners(expanded ? SWT.Expand : SWT.Collapse, new Event());
			}
		});
		syncExec(new VoidResult() {
			@Override
			public void run() {
				// Nothing: this returns once the display has run what was queued before it.
			}
		});
		return this;
	}
}
