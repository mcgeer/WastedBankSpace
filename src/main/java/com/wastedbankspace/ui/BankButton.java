/*
 * BSD 2-Clause License
 *
 * Copyright (c) 2026, Brettgod1355
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 *
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.wastedbankspace.ui;

import com.wastedbankspace.WastedBankSpaceConfig;
import com.wastedbankspace.banktag.WastedBankTag;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.ScriptEvent;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.game.SpriteOverride;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * A small button in the bank's top row, right of the settings button, that shows the wasted items through the
 * wasted bank tag, and goes back to the bank on a second click. Shown while Wasted Items Button in Bank and Wasted
 * Bank Tag are both on. Everything here runs on the client thread.
 */
@Slf4j
@Singleton
public class BankButton
{
	static final String SHOW_ACTION = "Show wasted items";
	static final String CLOSE_ACTION = "Close wasted items";
	/** Gap between the settings button and this one */
	static final int GAP = 3;
	/** Room around the icon inside the button */
	private static final int ICON_INSET = 4;

	/** The plugin's own icon, drawn on the button */
	@Getter
	@AllArgsConstructor
	public enum Sprite implements SpriteOverride
	{
		ICON(-46_201, "/overlaySmoll.png");

		private final int spriteId;
		private final String fileName;
	}

	private final Client client;
	private final WastedBankTag bankTag;
	private final WastedBankSpaceConfig config;

	/** The button's background and icon, while they're in the open bank; null otherwise */
	private Widget background;
	private Widget icon;

	@Inject
	BankButton(Client client, WastedBankTag bankTag, WastedBankSpaceConfig config)
	{
		this.client = client;
		this.bankTag = bankTag;
		this.config = config;
	}

	/**
	 * Adds, updates or hides the button to match the settings. Call after the bank is built and when a setting it
	 * depends on changes.
	 */
	public void update()
	{
		Widget universe = client.getWidget(InterfaceID.Bankmain.UNIVERSE);
		Widget settings = client.getWidget(InterfaceID.Bankmain.MENU_BUTTON);
		if (universe == null || universe.isHidden() || settings == null)
		{
			forget();
			return;
		}
		if (!config.bankButton() || !bankTag.isEnabled())
		{
			hide();
			return;
		}
		// Until the bank is laid out, the settings button has no size to measure
		if (settings.getWidth() <= 0 || settings.getHeight() <= 0)
		{
			return;
		}
		if (!isIn(universe))
		{
			create(universe);
		}
		place(universe, settings);
		background.setHidden(false);
		icon.setHidden(false);
		background.setAction(0, bankTag.isOpen() ? CLOSE_ACTION : SHOW_ACTION);
	}

	/** Hides the button, e.g. when the plugin is turned off. The bank drops it when it closes. */
	public void hide()
	{
		if (background != null)
		{
			background.setHidden(true);
			icon.setHidden(true);
		}
	}

	private void forget()
	{
		background = null;
		icon = null;
	}

	/** Whether the button is still among the open bank's widgets; the bank clears them each time it opens */
	private boolean isIn(Widget universe)
	{
		Widget[] children = universe.getDynamicChildren();
		if (background == null || children == null)
		{
			return false;
		}
		for (Widget child : children)
		{
			if (child == background)
			{
				return true;
			}
		}
		return false;
	}

	private void create(Widget universe)
	{
		background = universe.createChild(-1, WidgetType.GRAPHIC);
		background.setSpriteId(SpriteID.Miscgraphics3.UNKNOWN_BUTTON_SQUARE_SMALL);
		background.setName("<col=ff9040>Wasted Bank Space</col>");
		background.setHasListener(true);
		background.setOnOpListener((JavaScriptCallback) this::onClick);

		icon = universe.createChild(-1, WidgetType.GRAPHIC);
		icon.setSpriteId(Sprite.ICON.getSpriteId());
	}

	/**
	 * Puts the button right of the settings button, level with it and the same size, measured from the bank so it
	 * doesn't matter which layer the settings button sits in. Done on every bank build, so it follows the bank.
	 */
	private void place(Widget universe, Widget settings)
	{
		Point universeAt = universe.getCanvasLocation();
		Point settingsAt = settings.getCanvasLocation();
		int size = settings.getHeight();
		int x = settingsAt.getX() - universeAt.getX() + settings.getWidth() + GAP;
		int y = settingsAt.getY() - universeAt.getY();
		if (background.getOriginalX() == x && background.getOriginalY() == y && background.getOriginalWidth() == size)
		{
			return;
		}
		log.debug("Bank button at {},{} size {}: settings button at {} size {}x{}, bank at {}", x, y, size,
			settingsAt, settings.getWidth(), settings.getHeight(), universeAt);
		place(background, x, y, size);
		place(icon, x + ICON_INSET, y + ICON_INSET, size - 2 * ICON_INSET);
		background.revalidate();
		icon.revalidate();
	}

	private static void place(Widget widget, int x, int y, int size)
	{
		widget.setOriginalX(x);
		widget.setOriginalY(y);
		widget.setOriginalWidth(size);
		widget.setOriginalHeight(size);
	}

	/** Shows the wasted items, or goes back to the bank if they're already showing */
	void onClick(ScriptEvent event)
	{
		if (bankTag.isOpen())
		{
			bankTag.close();
		}
		else
		{
			bankTag.open();
		}
		update();
	}
}
