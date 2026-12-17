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

package com.wastedbankspace;

import net.runelite.api.events.GameTick;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.util.Text;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The what's new line: said once per version, on the first game tick, only to players who had the plugin before,
 * and never with Say when updated off.
 */
public class WhatsNewTest
{
	private static final String LINE = "Wasted Bank Space updated to " + WhatsNew.VERSION + ": " + WhatsNew.NOTE + ".";

	private WastedBankSpaceConfig config;
	private ConfigManager configManager;
	private ChatMessageManager chatMessageManager;
	private WastedBankSpacePlugin plugin;

	@Before
	public void setUp() throws Exception
	{
		config = mock(WastedBankSpaceConfig.class);
		configManager = mock(ConfigManager.class);
		chatMessageManager = mock(ChatMessageManager.class);
		plugin = new WastedBankSpacePlugin();
		setField(plugin, "config", config);
		setField(plugin, "configManager", configManager);
		setField(plugin, "chatMessageManager", chatMessageManager);
		setField(plugin, "stashTracker", mock(com.wastedbankspace.stash.StashTracker.class));
		when(config.updateMessage()).thenReturn(true);
		when(config.nonFlaggedItems()).thenReturn("");
	}

	@Test
	public void versionMatchesTheBuild() throws Exception
	{
		assertTrue("build.gradle", lines("build.gradle").contains("version = '" + WhatsNew.VERSION + "'"));
	}

	@Test
	public void noteIsOneShortLine()
	{
		assertFalse(WhatsNew.NOTE.isEmpty());
		assertFalse(WhatsNew.NOTE.contains("\n"));
		assertTrue("fits in a chat line or two", LINE.length() <= 200);
	}

	@Test
	public void onlyPlayersWhoHadThePluginHearItOncePerVersion()
	{
		assertEquals(LINE, WhatsNew.message("1.0", false));
		assertEquals(LINE, WhatsNew.message(null, true));
		assertEquals(LINE, WhatsNew.message("", true));
		assertNull("fresh install", WhatsNew.message(null, false));
		assertNull("fresh install", WhatsNew.message("", false));
		assertNull("already said", WhatsNew.message(WhatsNew.VERSION, true));
	}

	@Test
	public void onlyASavedFilterShowsThePluginWasUsed()
	{
		assertFalse(WhatsNew.usedBefore(null));
		assertFalse(WhatsNew.usedBefore(""));
		assertFalse(WhatsNew.usedBefore("  "));
		assertTrue(WhatsNew.usedBefore("Rune pouch, Coins"));
	}

	@Test
	public void saysTheLineOnceOnTheFirstTickAndRemembersTheVersion() throws Exception
	{
		when(configManager.getConfiguration(WastedBankSpaceConfig.GROUP, WastedBankSpaceConfig.LAST_VERSION_KEY))
			.thenReturn("1.0");

		prepare();
		verify(configManager, never()).setConfiguration(WastedBankSpaceConfig.GROUP,
			WastedBankSpaceConfig.LAST_VERSION_KEY, WhatsNew.VERSION);

		plugin.onGameTick(new GameTick());
		plugin.onGameTick(new GameTick());

		ArgumentCaptor<QueuedMessage> said = ArgumentCaptor.forClass(QueuedMessage.class);
		verify(chatMessageManager, times(1)).queue(said.capture());
		assertEquals(LINE, Text.removeTags(said.getValue().getRuneLiteFormattedMessage()));
		verify(configManager).setConfiguration(WastedBankSpaceConfig.GROUP, WastedBankSpaceConfig.LAST_VERSION_KEY,
			WhatsNew.VERSION);
	}

	@Test
	public void freshInstallHearsNothingButRemembersTheVersion() throws Exception
	{
		prepare();
		plugin.onGameTick(new GameTick());

		verify(chatMessageManager, never()).queue(any());
		verify(configManager).setConfiguration(WastedBankSpaceConfig.GROUP, WastedBankSpaceConfig.LAST_VERSION_KEY,
			WhatsNew.VERSION);
	}

	@Test
	public void settingOffSaysNothing() throws Exception
	{
		when(configManager.getConfiguration(WastedBankSpaceConfig.GROUP, WastedBankSpaceConfig.LAST_VERSION_KEY))
			.thenReturn("1.0");
		when(config.updateMessage()).thenReturn(false);

		prepare();
		plugin.onGameTick(new GameTick());

		verify(chatMessageManager, never()).queue(any());
	}

	@Test
	public void settingTurnedOffBeforeTheFirstTickSaysNothing() throws Exception
	{
		when(configManager.getConfiguration(WastedBankSpaceConfig.GROUP, WastedBankSpaceConfig.LAST_VERSION_KEY))
			.thenReturn("1.0");

		prepare();
		when(config.updateMessage()).thenReturn(false);
		plugin.onGameTick(new GameTick());

		verify(chatMessageManager, never()).queue(any());
	}

	private void prepare() throws Exception
	{
		Method prepare = WastedBankSpacePlugin.class.getDeclaredMethod("prepareWhatsNew");
		prepare.setAccessible(true);
		prepare.invoke(plugin);
	}

	private static List<String> lines(String name) throws Exception
	{
		String text = new String(Files.readAllBytes(new File(name).toPath()), StandardCharsets.UTF_8);
		return Arrays.asList(text.split("\\R"));
	}

	private static void setField(Object target, String name, Object value) throws Exception
	{
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
