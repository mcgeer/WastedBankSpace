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
import net.runelite.api.Client;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import org.junit.Test;

import javax.swing.JButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The Show Wasted Items Button setting shows or hides the side panel's "Show Wasted Items in Bank" button.
 */
public class ShowWastedButtonSettingTest
{
	@Test
	public void buttonShowsWhenTheSettingIsOn() throws Exception
	{
		SwingUtilities.invokeAndWait(() -> assertTrue(findButton(createPanel(true)).isVisible()));
	}

	@Test
	public void buttonIsHiddenWhenTheSettingIsOff() throws Exception
	{
		SwingUtilities.invokeAndWait(() -> assertFalse(findButton(createPanel(false)).isVisible()));
	}

	@Test
	public void buttonFollowsTheSettingWhenItChanges() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			WastedBankSpacePanel panel = createPanel(true);
			JButton button = findButton(panel);

			panel.setShowWastedButtonVisible(false);
			assertFalse(button.isVisible());

			panel.setShowWastedButtonVisible(true);
			assertTrue(button.isVisible());
		});
	}

	private static WastedBankSpacePanel createPanel(boolean showButton)
	{
		WastedBankSpaceConfig config = mock(WastedBankSpaceConfig.class);
		when(config.nonFlaggedItems()).thenReturn("");
		when(config.showWastedButton()).thenReturn(showButton);
		return new WastedBankSpacePanel(mock(Client.class), new TooltipManager(), config, mock(ItemManager.class),
			filter ->
			{
			}, itemId -> "", mock(ScheduledExecutorService.class), () ->
			{
			});
	}

	private static JButton findButton(Container container)
	{
		JButton button = findButtonIn(container);
		assertNotNull("no Show Wasted Items in Bank button", button);
		return button;
	}

	private static JButton findButtonIn(Container container)
	{
		for (Component child : container.getComponents())
		{
			if (child instanceof JButton && "Show Wasted Items in Bank".equals(((JButton) child).getText()))
			{
				return (JButton) child;
			}
			if (child instanceof Container)
			{
				JButton found = findButtonIn((Container) child);
				if (found != null)
				{
					return found;
				}
			}
		}
		return null;
	}
}
