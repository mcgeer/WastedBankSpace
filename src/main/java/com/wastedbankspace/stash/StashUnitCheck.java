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

package com.wastedbankspace.stash;

import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;

/**
 * Whether a STASH unit is built and filled, worked out the same way as the game's own STASH check script (the one
 * RuneLite names {@code WATSON_STASH_UNIT_CHECK}, run by the POH STASH chart and Watson's noticeboard): from the
 * construction varps, three enums, the hidden STASH container and the chart's three filled states. Reading these
 * directly means the plugin never has to run a client script. Call on the client thread.
 */
final class StashUnitCheck
{
	/** Maps a STASH unit's object id to where its built bit is: coord x picks the varp, coord y is the bit */
	static final int BUILT_BITS_ENUM = 1368;
	/** Maps the units kept in the hidden STASH container to their slot in it, as coord x */
	static final int CONTAINER_UNITS_ENUM = 1525;
	/** Maps a unit's object id to its filled bit: coord x picks one of the three chart states, coord y is the bit */
	static final int CHART_BITS_ENUM = 1440;

	/** Indexed by the built enum's coord x; 0 is not a varp */
	private static final int[] CONSTRUCTED_VARPS = {
		-1, VarPlayerID.HH_CONSTRUCTED_EASY, VarPlayerID.HH_CONSTRUCTED_MEDIUM, VarPlayerID.HH_CONSTRUCTED_HARD,
		VarPlayerID.HH_CONSTRUCTED_ELITE, VarPlayerID.HH_CONSTRUCTED_MASTER, VarPlayerID.HH_CONSTRUCTED_BEGINNER};

	private StashUnitCheck()
	{
	}

	/**
	 * @param chartState the STASH chart's three filled states, as the chart was last sent them
	 * @return two values, as the game's script returns them: built (1 or 0), then filled (1 or 0)
	 */
	static int[] check(Client client, int objectId, int[] chartState)
	{
		int builtAt = enumValue(client, BUILT_BITS_ENUM, objectId);
		if (builtAt == -1)
		{
			return result(false, false);
		}
		int varpIndex = coordX(builtAt);
		if (varpIndex < 1 || varpIndex >= CONSTRUCTED_VARPS.length
			|| !isBitSet(client.getVarpValue(CONSTRUCTED_VARPS[varpIndex]), coordY(builtAt)))
		{
			return result(false, false);
		}

		int containerSlot = enumValue(client, CONTAINER_UNITS_ENUM, objectId);
		if (containerSlot != -1)
		{
			if (containerItem(client, coordX(containerSlot)) != -1)
			{
				return result(true, true);
			}
			// A few container units also count as filled from a chart state
			return isFilledInChart(objectId, chartState) ? result(true, true) : result(true, false);
		}

		int filledAt = enumValue(client, CHART_BITS_ENUM, objectId);
		if (filledAt != -1)
		{
			int state = coordX(filledAt);
			if (state < 1 || state > 3)
			{
				return result(false, false);
			}
			return isBitSet(chartState[state - 1], coordY(filledAt)) ? result(true, true) : result(true, false);
		}

		if (objectId == 29057)
		{
			return isBitSet(chartState[2], 10) || isBitSet(chartState[2], 12) ? result(true, true) : result(true, false);
		}
		return result(false, false);
	}

	/** The container units the script also counts as filled from a chart state bit */
	private static boolean isFilledInChart(int objectId, int[] chartState)
	{
		switch (objectId)
		{
			case 29032:
				return isBitSet(chartState[1], 31);
			case 29033:
				return isBitSet(chartState[2], 0);
			case 29060:
				return isBitSet(chartState[2], 11);
			case 29024:
				return isBitSet(chartState[1], 27);
			case 29035:
				return isBitSet(chartState[2], 1);
			case 29040:
				return isBitSet(chartState[2], 2);
			default:
				return false;
		}
	}

	/** A new array each time, so a caller can keep or change it */
	private static int[] result(boolean built, boolean filled)
	{
		return new int[]{built ? 1 : 0, filled ? 1 : 0};
	}

	private static int enumValue(Client client, int enumId, int key)
	{
		EnumComposition composition = client.getEnum(enumId);
		return composition == null ? -1 : composition.getIntValue(key);
	}

	/** The item id in a slot of the hidden STASH container, or -1 if it's empty or hasn't been sent yet */
	private static int containerItem(Client client, int slot)
	{
		ItemContainer container = client.getItemContainer(InventoryID.HH_INV);
		Item item = container == null ? null : container.getItem(slot);
		return item == null ? -1 : item.getId();
	}

	private static int coordX(int coord)
	{
		return (coord >> 14) & 0x3FFF;
	}

	private static int coordY(int coord)
	{
		return coord & 0x3FFF;
	}

	private static boolean isBitSet(int value, int bit)
	{
		return bit >= 0 && bit < 32 && (value & (1 << bit)) != 0;
	}
}
