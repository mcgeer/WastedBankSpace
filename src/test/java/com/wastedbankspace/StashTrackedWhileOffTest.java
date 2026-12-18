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

import com.wastedbankspace.stash.StashTracker;
import net.runelite.api.events.GameTick;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * With Mark STASH Unit Items off, the plugin still keeps track of the STASH units, so an opened chart is taken in
 * before the next deposit or withdrawal and turning the setting on later shows the right ones.
 */
public class StashTrackedWhileOffTest
{
	private WastedBankSpaceConfig config;
	private StashTracker stashTracker;
	private WastedBankSpacePlugin plugin;

	@Before
	public void setUp() throws Exception
	{
		config = mock(WastedBankSpaceConfig.class);
		stashTracker = mock(StashTracker.class);
		plugin = new WastedBankSpacePlugin();
		setField(plugin, "config", config);
		setField(plugin, "stashTracker", stashTracker);
	}

	@Test
	public void unitsAreTrackedWhileTheFeatureIsOff()
	{
		when(config.stashUnits()).thenReturn(false);

		plugin.onGameTick(new GameTick());

		verify(stashTracker).onGameTick();
	}

	@Test
	public void unitsAreTrackedWhileTheFeatureIsOn()
	{
		when(config.stashUnits()).thenReturn(true);

		plugin.onGameTick(new GameTick());

		verify(stashTracker).onGameTick();
	}

	private static void setField(Object target, String name, Object value) throws Exception
	{
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
