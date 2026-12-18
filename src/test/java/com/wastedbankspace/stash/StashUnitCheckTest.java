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
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link StashUnitCheck} gives the same answers as the game's STASH check script, branch by branch.
 */
public class StashUnitCheckTest
{
	private static final int[] NOT_BUILT = {0, 0};
	private static final int[] BUILT = {1, 0};
	private static final int[] FILLED = {1, 1};

	/** A unit whose filled state is a chart state bit */
	private static final int CHART_UNIT = 28_000;
	/** A unit kept in the hidden STASH container */
	private static final int CONTAINER_UNIT = 28_001;
	/** A container unit the script also counts as filled from bit 31 of the second chart state */
	private static final int CONTAINER_AND_CHART_UNIT = 29032;
	/** The one unit the script checks by its object id alone */
	private static final int SPECIAL_UNIT = 29057;

	private Client client;
	private EnumComposition builtBits;
	private EnumComposition containerUnits;
	private EnumComposition chartBits;
	private ItemContainer container;
	private int[] chartState;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		builtBits = emptyEnum(StashUnitCheck.BUILT_BITS_ENUM);
		containerUnits = emptyEnum(StashUnitCheck.CONTAINER_UNITS_ENUM);
		chartBits = emptyEnum(StashUnitCheck.CHART_BITS_ENUM);
		container = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.HH_INV)).thenReturn(container);
		chartState = new int[3];

		// Every test unit is an easy unit at bit 4 of the easy varp, unless a test says otherwise
		for (int unit : new int[]{CHART_UNIT, CONTAINER_UNIT, CONTAINER_AND_CHART_UNIT, SPECIAL_UNIT})
		{
			when(builtBits.getIntValue(unit)).thenReturn(coord(1, 4));
		}
		when(client.getVarpValue(VarPlayerID.HH_CONSTRUCTED_EASY)).thenReturn(1 << 4);

		when(chartBits.getIntValue(CHART_UNIT)).thenReturn(coord(2, 5));
		when(containerUnits.getIntValue(CONTAINER_UNIT)).thenReturn(coord(3, 0));
		when(containerUnits.getIntValue(CONTAINER_AND_CHART_UNIT)).thenReturn(coord(7, 0));
	}

	@Test
	public void unitNotInTheBuiltEnumIsNeitherBuiltNorFilled()
	{
		assertArrayEquals(NOT_BUILT, check(12345));
	}

	@Test
	public void unitWhoseBuiltBitIsClearIsNotBuilt()
	{
		when(client.getVarpValue(VarPlayerID.HH_CONSTRUCTED_EASY)).thenReturn(~(1 << 4));
		chartState[1] = 1 << 5;

		assertArrayEquals(NOT_BUILT, check(CHART_UNIT));
	}

	@Test
	public void builtEnumPicksTheVarpByCoordX()
	{
		when(builtBits.getIntValue(CHART_UNIT)).thenReturn(coord(6, 30));
		when(client.getVarpValue(VarPlayerID.HH_CONSTRUCTED_BEGINNER)).thenReturn(1 << 30);

		assertArrayEquals(BUILT, check(CHART_UNIT));

		when(builtBits.getIntValue(CHART_UNIT)).thenReturn(coord(7, 30));
		assertArrayEquals("no varp after the sixth", NOT_BUILT, check(CHART_UNIT));
	}

	@Test
	public void chartUnitIsFilledByItsChartStateBit()
	{
		assertArrayEquals(BUILT, check(CHART_UNIT));

		chartState[1] = 1 << 5;
		assertArrayEquals(FILLED, check(CHART_UNIT));

		chartState[1] = 0;
		chartState[0] = 1 << 5;
		assertArrayEquals("the bit of another chart state", BUILT, check(CHART_UNIT));
	}

	@Test
	public void containerUnitIsFilledByAnItemInItsSlot()
	{
		when(container.getItem(3)).thenReturn(new Item(1, 1));
		assertArrayEquals(FILLED, check(CONTAINER_UNIT));

		when(container.getItem(3)).thenReturn(new Item(-1, 0));
		assertArrayEquals("empty slot", BUILT, check(CONTAINER_UNIT));

		when(container.getItem(3)).thenReturn(null);
		assertArrayEquals("no slot", BUILT, check(CONTAINER_UNIT));
	}

	@Test
	public void containerUnitIsOnlyBuiltBeforeTheContainerIsSent()
	{
		when(client.getItemContainer(InventoryID.HH_INV)).thenReturn(null);

		assertArrayEquals(BUILT, check(CONTAINER_UNIT));
	}

	@Test
	public void someContainerUnitsAlsoCountAsFilledFromAChartState()
	{
		assertArrayEquals(BUILT, check(CONTAINER_AND_CHART_UNIT));

		chartState[1] = 1 << 31;
		assertArrayEquals(FILLED, check(CONTAINER_AND_CHART_UNIT));

		chartState[1] = 1 << 31;
		assertArrayEquals("an ordinary container unit ignores the chart", BUILT, check(CONTAINER_UNIT));
	}

	@Test
	public void specialUnitIsFilledByEitherOfItsTwoBits()
	{
		assertArrayEquals(BUILT, check(SPECIAL_UNIT));

		chartState[2] = 1 << 10;
		assertArrayEquals(FILLED, check(SPECIAL_UNIT));

		chartState[2] = 1 << 12;
		assertArrayEquals(FILLED, check(SPECIAL_UNIT));
	}

	@Test
	public void builtUnitInNoOtherEnumIsNeitherBuiltNorFilled()
	{
		// As the script does: it only answers for units it knows how to check for filled
		when(builtBits.getIntValue(4242)).thenReturn(coord(1, 4));

		assertArrayEquals(NOT_BUILT, check(4242));
	}

	@Test
	public void eachAnswerIsANewArray()
	{
		int[] first = check(CHART_UNIT);
		first[0] = 9;

		assertArrayEquals(BUILT, check(CHART_UNIT));
	}

	private int[] check(int objectId)
	{
		return StashUnitCheck.check(client, objectId, chartState);
	}

	private EnumComposition emptyEnum(int enumId)
	{
		EnumComposition composition = mock(EnumComposition.class);
		when(composition.getIntValue(anyInt())).thenReturn(-1);
		when(client.getEnum(enumId)).thenReturn(composition);
		return composition;
	}

	/** A coord as the script reads it: x in bits 14 to 27, y in bits 0 to 13 */
	private static int coord(int x, int y)
	{
		return (x << 14) | y;
	}
}
