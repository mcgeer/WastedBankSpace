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
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The bank button: placed right of the settings button, shown only with its setting and the wasted tag on, and
 * switching between the wasted items and the bank.
 */
public class BankButtonTest
{
	private Client client;
	private WastedBankTag bankTag;
	private WastedBankSpaceConfig config;
	private Widget universe;
	private Widget settings;
	private Widget background;
	private Widget icon;
	private BankButton button;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		bankTag = mock(WastedBankTag.class);
		config = mock(WastedBankSpaceConfig.class);
		universe = mock(Widget.class);
		settings = mock(Widget.class);
		background = mock(Widget.class);
		icon = mock(Widget.class);

		when(client.getWidget(InterfaceID.Bankmain.UNIVERSE)).thenReturn(universe);
		when(client.getWidget(InterfaceID.Bankmain.MENU_BUTTON)).thenReturn(settings);
		when(universe.getCanvasLocation()).thenReturn(new Point(10, 20));
		when(settings.getCanvasLocation()).thenReturn(new Point(40, 25));
		when(settings.getWidth()).thenReturn(25);
		when(settings.getHeight()).thenReturn(25);
		when(universe.createChild(-1, WidgetType.GRAPHIC)).thenReturn(background, icon);
		when(universe.getDynamicChildren()).thenReturn(new Widget[0]);

		when(config.bankButton()).thenReturn(true);
		when(bankTag.isEnabled()).thenReturn(true);

		button = new BankButton(client, bankTag, config);
	}

	@Test
	public void sitsRightOfTheSettingsButtonAtTheSameSize()
	{
		button.update();

		// The settings button is at x 30, y 5 in the bank and 25 wide
		verify(background).setOriginalX(30 + 25 + BankButton.GAP);
		verify(background).setOriginalY(5);
		verify(background).setOriginalWidth(25);
		verify(background).setOriginalHeight(25);
		verify(icon).setOriginalX(30 + 25 + BankButton.GAP + 4);
		verify(icon).setSpriteId(BankButton.Sprite.ICON.getSpriteId());
		verify(background).setAction(0, BankButton.SHOW_ACTION);
	}

	@Test
	public void waitsUntilTheBankIsLaidOut()
	{
		when(settings.getWidth()).thenReturn(0);
		when(settings.getHeight()).thenReturn(0);

		button.update();

		verify(universe, never()).createChild(anyInt(), anyInt());
	}

	@Test
	public void followsTheSettingsButtonWhenItMoves()
	{
		button.update();
		when(universe.getDynamicChildren()).thenReturn(new Widget[]{background, icon});
		when(background.getOriginalX()).thenReturn(30 + 25 + BankButton.GAP);
		when(background.getOriginalY()).thenReturn(5);
		when(background.getOriginalWidth()).thenReturn(25);
		when(settings.getCanvasLocation()).thenReturn(new Point(50, 25));

		button.update();

		verify(background).setOriginalX(40 + 25 + BankButton.GAP);
	}

	@Test
	public void isAddedOnceWhileTheBankStaysOpen()
	{
		button.update();
		when(universe.getDynamicChildren()).thenReturn(new Widget[]{background, icon});

		button.update();

		verify(universe, times(2)).createChild(anyInt(), anyInt());
	}

	@Test
	public void isAddedAgainOnceTheBankIsReopened()
	{
		button.update();
		// A reopened bank has none of the old widgets
		Widget newBackground = mock(Widget.class);
		when(universe.createChild(-1, WidgetType.GRAPHIC)).thenReturn(newBackground, mock(Widget.class));

		button.update();

		verify(newBackground).setAction(0, BankButton.SHOW_ACTION);
	}

	@Test
	public void notAddedWithTheSettingOff()
	{
		when(config.bankButton()).thenReturn(false);

		button.update();

		verify(universe, never()).createChild(anyInt(), anyInt());
	}

	@Test
	public void notAddedWithoutTheWastedTag()
	{
		when(bankTag.isEnabled()).thenReturn(false);

		button.update();

		verify(universe, never()).createChild(anyInt(), anyInt());
	}

	@Test
	public void hidesWhenTheSettingIsTurnedOff()
	{
		button.update();
		when(universe.getDynamicChildren()).thenReturn(new Widget[]{background, icon});
		when(config.bankButton()).thenReturn(false);

		button.update();

		verify(background).setHidden(true);
		verify(icon).setHidden(true);
	}

	@Test
	public void nothingWhileTheBankIsClosed()
	{
		when(client.getWidget(InterfaceID.Bankmain.UNIVERSE)).thenReturn(null);

		button.update();
		button.hide();

		verify(universe, never()).createChild(anyInt(), anyInt());
	}

	@Test
	public void clickShowsTheWastedItemsThenGoesBack()
	{
		button.update();
		when(universe.getDynamicChildren()).thenReturn(new Widget[]{background, icon});

		when(bankTag.isOpen()).thenReturn(false);
		button.onClick(null);
		verify(bankTag).open();
		verify(bankTag, never()).close();

		clearInvocations(bankTag, background);
		when(bankTag.isEnabled()).thenReturn(true);
		when(bankTag.isOpen()).thenReturn(true);
		button.onClick(null);
		verify(bankTag).close();
		verify(bankTag, never()).open();
		verify(background).setAction(0, BankButton.CLOSE_ACTION);
	}

	@Test
	public void menuSaysCloseWhileTheWastedItemsShow()
	{
		when(bankTag.isOpen()).thenReturn(true);

		button.update();

		verify(background).setAction(0, BankButton.CLOSE_ACTION);
		verify(background, never()).setAction(0, BankButton.SHOW_ACTION);
	}
}
