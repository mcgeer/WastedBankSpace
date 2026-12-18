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

import com.wastedbankspace.model.locations.TackleBox;
import com.wastedbankspace.poh.PohStorageTracker;
import com.wastedbankspace.stash.StashTracker;
import com.wastedbankspace.ui.WastedBankSpacePanel;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.KeyCode;
import net.runelite.api.Menu;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.ItemManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.swing.SwingUtilities;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The shift-click "Flag Item" / "Unflag Item" option on bank items. It must follow whether the bank is showing, not
 * which item container changed last: depositing changes the inventory while the bank stays open.
 */
public class FlagMenuTest
{
	private static final int STORABLE_ITEM = TackleBox.values()[0].getItemID();
	/** The bank placeholder of STORABLE_ITEM, which has an item id of its own */
	private static final int PLACEHOLDER = 1_000_001;
	/** An item no storage or STASH unit takes */
	private static final int UNCOVERED_ITEM = 1_000_002;

	private Client client;
	private Menu menu;
	private Widget bankItems;
	private WastedBankSpaceConfig config;
	private ItemManager itemManager;
	private WastedBankSpacePlugin plugin;
	/** The menu entry the plugin added last, or null */
	private MenuEntry created;

	@Before
	public void setUp() throws Exception
	{
		client = mock(Client.class);
		menu = mock(Menu.class);
		when(client.getMenu()).thenReturn(menu);
		when(menu.createMenuEntry(anyInt())).thenAnswer(invocation -> created = mock(MenuEntry.class, RETURNS_SELF));
		when(client.isKeyPressed(KeyCode.KC_SHIFT)).thenReturn(true);
		bankItems = mock(Widget.class);

		plugin = new WastedBankSpacePlugin();
		config = mock(WastedBankSpaceConfig.class);
		itemManager = mock(ItemManager.class);
		ItemComposition realItem = composition(-1, PLACEHOLDER);
		ItemComposition placeholder = composition(14401, STORABLE_ITEM);
		when(itemManager.getItemComposition(STORABLE_ITEM)).thenReturn(realItem);
		when(itemManager.getItemComposition(PLACEHOLDER)).thenReturn(placeholder);
		setField(plugin, "config", config);
		setField(plugin, "itemManager", itemManager);
		setField(plugin, "client", client);
		setField(plugin, "pohStorage", mock(PohStorageTracker.class));
		setField(plugin, "stashTracker", mock(StashTracker.class));
		// The item is marked, as it would be once its storage is on and the bank was read
		setField(plugin, "enabledItems", Set.of(STORABLE_ITEM));
	}

	@Test
	public void flagOptionIsAddedWhileTheBankIsShowing()
	{
		showBank(true);

		plugin.onMenuOpened(menuOverBankItem());

		verify(menu).createMenuEntry(anyInt());
	}

	@Test
	public void flagOptionStaysAfterTheInventoryChangesWithTheBankOpen()
	{
		showBank(true);
		ItemContainer inventory = mock(ItemContainer.class);
		when(inventory.getItems()).thenReturn(new Item[0]);
		plugin.onItemContainerChanged(new ItemContainerChanged(InventoryID.INV, inventory));

		plugin.onMenuOpened(menuOverBankItem());

		verify(menu).createMenuEntry(anyInt());
	}

	@Test
	public void markedItemOffersUnflag()
	{
		showBank(true);

		plugin.onMenuOpened(menuOverBankItem());

		verify(created).setOption("Unflag Item");
	}

	@Test
	public void unflaggedItemOffersFlag() throws Exception
	{
		showBank(true);
		setField(plugin, "enabledItems", Set.of());
		setField(plugin, "ignoredItemIds", Set.of(STORABLE_ITEM));

		plugin.onMenuOpened(menuOverBankItem());

		verify(created).setOption("Flag Item");
	}

	@Test
	public void noOptionOnAStorableItemThatIsNotMarked() throws Exception
	{
		// e.g. a STASH item while Mark STASH Unit Items is off, or a best-in-slot item under Never Filter BIS
		showBank(true);
		setField(plugin, "enabledItems", Set.of());

		plugin.onMenuOpened(menuOverBankItem());

		verify(menu, never()).createMenuEntry(anyInt());
	}

	@Test
	public void markedPlaceholderOffersUnflagForItsItem()
	{
		showBank(true);
		when(config.markPlaceholders()).thenReturn(true);

		plugin.onMenuOpened(menuOverBankItem(PLACEHOLDER));

		verify(created).setOption("Unflag Item");
	}

	@Test
	public void noOptionOnAPlaceholderWhilePlaceholdersAreNotMarked()
	{
		showBank(true);
		when(config.markPlaceholders()).thenReturn(false);

		plugin.onMenuOpened(menuOverBankItem(PLACEHOLDER));

		verify(menu, never()).createMenuEntry(anyInt());
	}

	@Test
	public void bankButtonsWithoutAnItemAreNotLookedUp()
	{
		showBank(true);
		when(config.markPlaceholders()).thenReturn(true);

		plugin.onMenuOpened(menuOverBankItem(-1));

		verify(itemManager, never()).getItemComposition(-1);
		verify(menu, never()).createMenuEntry(anyInt());
	}

	@Test
	public void flaggingAPlaceholderFlagsItsItem() throws Exception
	{
		showBank(true);
		when(config.markPlaceholders()).thenReturn(true);
		setField(plugin, "ignoredItemIds", Set.of(STORABLE_ITEM));
		WastedBankSpacePanel panel = mock(WastedBankSpacePanel.class);
		setField(plugin, "panel", panel);

		plugin.onMenuOpened(menuOverBankItem(PLACEHOLDER));

		ArgumentCaptor<Consumer<MenuEntry>> click = ArgumentCaptor.forClass(Consumer.class);
		verify(created).onClick(click.capture());
		click.getValue().accept(created);
		SwingUtilities.invokeAndWait(() ->
		{
		});
		verify(panel).removeFilteredItem(any(), eq(STORABLE_ITEM));
	}

	@Test
	public void noOptionOnAnItemThePluginDoesNotCover() throws Exception
	{
		// The player typed its id in the filter
		showBank(true);
		setField(plugin, "ignoredItemIds", Set.of(UNCOVERED_ITEM));

		plugin.onMenuOpened(menuOverBankItem(UNCOVERED_ITEM));

		verify(menu, never()).createMenuEntry(anyInt());
	}

	@Test
	public void noFlagOptionOnceTheBankIsClosed()
	{
		showBank(false);

		plugin.onMenuOpened(menuOverBankItem());

		verify(menu, never()).createMenuEntry(anyInt());
	}

	private void showBank(boolean showing)
	{
		when(client.getWidget(InterfaceID.Bankmain.ITEMS)).thenReturn(showing ? bankItems : null);
	}

	private static ItemComposition composition(int placeholderTemplateId, int placeholderId)
	{
		ItemComposition composition = mock(ItemComposition.class);
		when(composition.getPlaceholderTemplateId()).thenReturn(placeholderTemplateId);
		when(composition.getPlaceholderId()).thenReturn(placeholderId);
		return composition;
	}

	private static MenuOpened menuOverBankItem()
	{
		return menuOverBankItem(STORABLE_ITEM);
	}

	private static MenuOpened menuOverBankItem(int itemId)
	{
		Widget item = mock(Widget.class);
		when(item.getId()).thenReturn(InterfaceID.Bankmain.ITEMS);
		when(item.getItemId()).thenReturn(itemId);
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getWidget()).thenReturn(item);
		when(entry.getTarget()).thenReturn("item");
		MenuOpened event = new MenuOpened();
		event.setMenuEntries(new MenuEntry[]{entry});
		return event;
	}

	private static void setField(Object target, String name, Object value) throws Exception
	{
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
