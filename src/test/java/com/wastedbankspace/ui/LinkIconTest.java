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

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The Discord and GitHub buttons beside the side panel's title.
 */
public class LinkIconTest
{
	@Test
	public void eachBrandLogoLoadsAndFitsItsSquareWithoutStretching()
	{
		for (String file : new String[]{"discord_white.png", "discord_blurple.png", "github_white.png", "github_green.png"})
		{
			BufferedImage logo = WastedBankSpacePanel.logo(file);
			assertTrue(file, logo.getWidth() <= WastedBankSpacePanel.LINK_ICON_SIZE
				&& logo.getHeight() <= WastedBankSpacePanel.LINK_ICON_SIZE);
			assertEquals(file + " fills the square one way", WastedBankSpacePanel.LINK_ICON_SIZE,
				Math.max(logo.getWidth(), logo.getHeight()), 1);
		}
		// Discord's symbol is wider than tall (528 x 400); it keeps that shape
		assertEquals(12, WastedBankSpacePanel.logo("discord_white.png").getHeight());
		// Each colored version is drawn at its white version's size, so hovering does not shift anything
		BufferedImage white = WastedBankSpacePanel.logo("github_white.png");
		BufferedImage green = WastedBankSpacePanel.logoLike("github_green.png", white);
		assertEquals(white.getWidth(), green.getWidth());
		assertEquals(white.getHeight(), green.getHeight());
	}

	@Test
	public void linksGoToTheDiscordServerAndThePluginsRepository()
	{
		assertEquals("https://discord.gg/c85DK83jWx", WastedBankSpacePanel.DISCORD_URL);
		assertEquals("https://github.com/mcgeer/WastedBankSpace", WastedBankSpacePanel.GITHUB_URL);
	}

	@Test
	public void titleRowHasBothButtonsAndHoveringSwapsTheLogo() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			List<JLabel> links = new ArrayList<>();
			collectLinks(createPanel(), links);
			assertEquals(2, links.size());
			assertEquals(WastedBankSpacePanel.DISCORD_TOOLTIP, links.get(0).getToolTipText());
			assertEquals(WastedBankSpacePanel.GITHUB_TOOLTIP, links.get(1).getToolTipText());

			JLabel discord = links.get(0);
			Icon resting = discord.getIcon();
			discord.dispatchEvent(new MouseEvent(discord, MouseEvent.MOUSE_ENTERED, 0, 0, 1, 1, 0, false));
			assertNotSame(resting, discord.getIcon());
			discord.dispatchEvent(new MouseEvent(discord, MouseEvent.MOUSE_EXITED, 0, 0, 1, 1, 0, false));
			assertSame(resting, discord.getIcon());
		});
	}

	private static WastedBankSpacePanel createPanel()
	{
		WastedBankSpaceConfig config = mock(WastedBankSpaceConfig.class);
		when(config.nonFlaggedItems()).thenReturn("");
		return new WastedBankSpacePanel(mock(Client.class), new TooltipManager(), config, mock(ItemManager.class),
			filter ->
			{
			}, itemId -> "", mock(ScheduledExecutorService.class), () ->
			{
			});
	}

	/** The labels with a tooltip naming Discord or GitHub, in the order they're laid out */
	private static void collectLinks(Container container, List<JLabel> found)
	{
		for (Component child : container.getComponents())
		{
			if (child instanceof JLabel && ((JLabel) child).getToolTipText() != null
				&& ((JLabel) child).getToolTipText().startsWith("Wasted Bank Space on "))
			{
				found.add((JLabel) child);
			}
			if (child instanceof Container)
			{
				collectLinks((Container) child, found);
			}
		}
	}
}
