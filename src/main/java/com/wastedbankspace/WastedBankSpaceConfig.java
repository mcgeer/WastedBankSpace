/*
 * BSD 2-Clause License
 *
 * Copyright (c) 2021, Riley McGee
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

import com.wastedbankspace.banktag.WastedBankTag;
import com.wastedbankspace.model.stash.StashIconMode;
import com.wastedbankspace.model.stash.StashUnitFilter;
import com.wastedbankspace.ui.overlay.HouseIcon;
import com.wastedbankspace.ui.overlay.OverlayImage;
import com.wastedbankspace.ui.overlay.StashIcon;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

import java.util.Set;

@ConfigGroup(WastedBankSpaceConfig.GROUP)
public interface WastedBankSpaceConfig extends Config
{
	String GROUP = "Wasted Bank Space";
	/* Storage Location Keys */
	String CLUE_ITEM_CHECK_KEY = "clueItemCheck";
	String FANCY_DRESS_BOX_KEY = "poHFancyDressBox";
	String MAGIC_WARDROBE_KEY = "poHMagicWardrobe";
	String GRACEFUL_CHECK_KEY = "gracefulCheck";
	String SEED_CHECK_KEY = "seedCheck";
	String TACKLE_BOX_CHECK_KEY = "tackleBoxCheck";
	String STEEL_KEY_RING_CHECK_KEY = "keyRingCheck";
	String TOOL_LEP_CHECK_KEY = "toolLepCheck";
	String MASTER_SCROLL_BOOK_CHECK_KEY = "masterScrollBookCheck";
	String FOSSIL_STORAGE_CHECK_KEY = "fossilStorageCheck";
	String ELNOCK_INQUISITOR_CHECK_KEY = "elnockInquisitorCheck";
	String FLAMTAER_BAG_CHECK_KEY = "flamtaerBagCheck";
	String NIGHTMARE_ZONE_CHECK_KEY = "nightmareZoneCheck";
	String TOY_BOX_CHECK_KEY = "toyBoxCheck";
	String SPICE_RACK_CHECK_KEY = "spiceRackCheck";
	String ARMOUR_CASE_CHECK_KEY = "armourCaseCheck";
	String FORESTRY_KIT_CHECK_KEY = "forestryKitCheck";
	String MYSTERIOUS_STRANGER_CHECK_KEY = "mysteriousStrangerCheck";
	String PET_HOUSE_SPACE_CHECK_KEY = "petHouseSpaceCheck";
	String HOUSE_BOOKCASE_CHECK_KEY = "bookcaseHouseSpaceCheck";
	String CAPE_RACK_CHECK_KEY = "capeRackCheck";
	String HUNTSMANS_KIT_SPACE_CHECK_KEY = "huntsmansKitSpaceCheck";

	/* Filtering and Blacklist Flags */
	String FILTER_ENABLED_CHECK_KEY = "filterEnabledCheck";
	String BIS_FILTER_ENABLED_CHECK_KEY = "bisFilterEnabledCheck";

	/* Bank Interface Keys */
	String BANK_TAG_TAB_KEY = "bankTagTab";
	String BANK_TAG_PLACEHOLDERS_KEY = "bankTagPlaceholders";
	String SHOW_WASTED_BUTTON_KEY = "showWastedButton";
	String BANK_BUTTON_KEY = "bankButton";
	String UPDATE_MESSAGE_KEY = "updateMessage";
	String LAST_VERSION_KEY = "lastVersion";

	/* STASH Unit Keys */
	String STASH_UNITS_KEY = "stashUnits";
	String STASH_UNIT_FILTER_KEY = "stashUnitFilter";

	static Set<String> getStorageLocationKeys()
	{
		return Set.of(
			CLUE_ITEM_CHECK_KEY,
			FANCY_DRESS_BOX_KEY,
			MAGIC_WARDROBE_KEY,
			GRACEFUL_CHECK_KEY,
			SEED_CHECK_KEY,
			TACKLE_BOX_CHECK_KEY,
			STEEL_KEY_RING_CHECK_KEY,
			TOOL_LEP_CHECK_KEY,
			MASTER_SCROLL_BOOK_CHECK_KEY,
			FOSSIL_STORAGE_CHECK_KEY,
			ELNOCK_INQUISITOR_CHECK_KEY,
			FLAMTAER_BAG_CHECK_KEY,
			NIGHTMARE_ZONE_CHECK_KEY,
			TOY_BOX_CHECK_KEY,
			SPICE_RACK_CHECK_KEY,
			ARMOUR_CASE_CHECK_KEY,
			FORESTRY_KIT_CHECK_KEY,
			MYSTERIOUS_STRANGER_CHECK_KEY,
			PET_HOUSE_SPACE_CHECK_KEY,
			HOUSE_BOOKCASE_CHECK_KEY,
			CAPE_RACK_CHECK_KEY,
			HUNTSMANS_KIT_SPACE_CHECK_KEY);
	}

	@ConfigSection(
		name = "General Config",
		description = "General plugin config flags",
		position = 0
	)
	String generalConfig = "generalConfig";

	@ConfigSection(
		name = "Non Flagged Items",
		description = "Items blacklisted for being flagged",
		position = 1
	)
	String nonFlaggedItems = "nonFlaggedItems";

	@ConfigSection(
		name = "Bank Interface Config",
		description = "Configure bank interface changes",
		position = 2
	)
	String bankInterfaceConfig = "bankInterfaceConfig";

	@ConfigSection(
		name = "Inventory & Equipment",
		description = "Mark storable items outside the bank",
		position = 3
	)
	String inventoryEquipmentConfig = "inventoryEquipmentConfig";

	@ConfigItem(
		keyName = "markInventoryItems",
		name = "Mark Inventory Items",
		description = "Show the overlay image and storage location tooltip on storable items in your inventory."
			+ " While off, inventory items get no house or STASH icons either.",
		position = 0,
		section = inventoryEquipmentConfig
	)
	default boolean markInventoryItems()
	{
		return false;
	}

	@ConfigItem(
		keyName = "markEquippedItems",
		name = "Mark Equipped Items",
		description = "Show the overlay image and storage location tooltip on storable items in the worn equipment tab."
			+ " While off, worn items get no house or STASH icons either.",
		position = 1,
		section = inventoryEquipmentConfig
	)
	default boolean markEquippedItems()
	{
		return false;
	}

	@ConfigSection(
		name = "Already In House",
		description = "Flagged items you already have stored in your POH costume room. Their hover box says where,"
			+ " with the house icon. Open any costume room storage in your house to update what's stored.",
		position = 4
	)
	String alreadyInHouseConfig = "alreadyInHouseConfig";

	@ConfigItem(
		keyName = "houseIconInBank",
		name = "House Icon in Bank",
		description = "Also draw the house icon on flagged bank items you already have stored in your POH costume room"
			+ " (treasure chest, armour case, magic wardrobe, cape rack, toy box, fancy dress box)."
			+ " Off: it only shows in the hover box.",
		position = 0,
		section = alreadyInHouseConfig
	)
	default boolean houseIconInBank()
	{
		return false;
	}

	@ConfigItem(
		keyName = "houseIconInInventory",
		name = "House Icon in Inventory",
		description = "Also draw the house icon on flagged inventory and worn equipment items you already have stored"
			+ " in your POH costume room. Off: it only shows in the hover box."
			+ " Needs Mark Inventory Items or Mark Equipped Items on.",
		position = 1,
		section = alreadyInHouseConfig
	)
	default boolean houseIconInInventory()
	{
		return false;
	}

	@ConfigItem(
		keyName = "houseIcon",
		name = "House Icon",
		description = "Icon for items already stored in your POH, in the hover box and on items",
		position = 2,
		section = alreadyInHouseConfig
	)
	default HouseIcon houseIcon()
	{
		return HouseIcon.TELEPORT_SPELL;
	}

	@ConfigItem(
		keyName = "houseIconReplacesMarker",
		name = "Replace Marker With House Icon",
		description = "For items already stored in your POH, show only the house icon, in the bottom-right where the"
			+ " overlay image normally goes, instead of both icons. Needs House Icon in Bank or House Icon in Inventory on.",
		position = 3,
		section = alreadyInHouseConfig
	)
	default boolean houseIconReplacesMarker()
	{
		return false;
	}

	@ConfigSection(
		name = "STASH Units",
		description = "Mark items that can be stored in a STASH unit, the storage for emote clue items."
			+ " Each unit takes the full set of items its clue asks for.",
		position = 5
	)
	String stashUnitsConfig = "stashUnitsConfig";

	@ConfigItem(
		keyName = STASH_UNITS_KEY,
		name = "Mark STASH Unit Items",
		description = "Flag items that can be stored in a STASH unit. Their hover box names the units.",
		position = 0,
		section = stashUnitsConfig
	)
	default boolean stashUnits()
	{
		return false;
	}

	@ConfigItem(
		keyName = STASH_UNIT_FILTER_KEY,
		name = "STASH Units",
		description = "Only built units: only flag items for STASH units you've built."
			+ " All units: flag items for every STASH unit.",
		position = 1,
		section = stashUnitsConfig
	)
	default StashUnitFilter stashUnitFilter()
	{
		return StashUnitFilter.BUILT;
	}

	@ConfigItem(
		keyName = "stashIconInBank",
		name = "STASH Icon in Bank",
		description = "Also draw the STASH icon on flagged bank items that are already stashed."
			+ " Off: it only shows in the hover box.",
		position = 2,
		section = stashUnitsConfig
	)
	default boolean stashIconInBank()
	{
		return false;
	}

	@ConfigItem(
		keyName = "stashIconInInventory",
		name = "STASH Icon in Inventory",
		description = "Also draw the STASH icon on flagged inventory and worn equipment items that are already stashed."
			+ " Off: it only shows in the hover box. Needs Mark Inventory Items or Mark Equipped Items on.",
		position = 3,
		section = stashUnitsConfig
	)
	default boolean stashIconInInventory()
	{
		return false;
	}

	@ConfigItem(
		keyName = "stashIcon",
		name = "STASH Icon",
		description = "Icon for items that are already stashed, in the hover box and on items."
			+ " Open the STASH chart in your POH to update which units are filled.",
		position = 4,
		section = stashUnitsConfig
	)
	default StashIcon stashIcon()
	{
		return StashIcon.CLUE_SCROLL;
	}

	@ConfigItem(
		keyName = "stashIconMode",
		name = "Show STASH Icon When",
		description = "In at least one unit: the item is in any of the STASH units that take it."
			+ " In every unit: all of those STASH units are filled."
			+ " Only the units chosen under STASH Units count. For the icon on items; the hover box lists the filled units.",
		position = 5,
		section = stashUnitsConfig
	)
	default StashIconMode stashIconMode()
	{
		return StashIconMode.ANY_UNIT;
	}

	@ConfigItem(keyName = FILTER_ENABLED_CHECK_KEY,
		name = "Enable Filtering",
		description = "Enable Item Filters and Blacklist",
		position = 0,
		section = nonFlaggedItems
	)
	default boolean filterEnabledCheck()
	{
		return true;
	}

	@ConfigItem(keyName = BIS_FILTER_ENABLED_CHECK_KEY,
		name = "Never Filter BIS",
		description = "Never Filter Best in Slot Items",
		position = 1,
		section = nonFlaggedItems
	)
	default boolean bisFilterEnabledCheck()
	{
		return true;
	}

	@ConfigItem(
		keyName = "nonFlaggedItems",
		name = "",
		description = "Configures items to not be flagged as wasted bank space. Format: item, item",
		section = nonFlaggedItems,
		hidden = true
	)
	default String nonFlaggedItems()
	{
		return "";
	}

	@ConfigItem(
		keyName = "nonFlaggedItems",
		name = "",
		description = "Setter for storing notes data"
	)
	void nonFlaggedItems(String str);

	@ConfigItem(keyName = CLUE_ITEM_CHECK_KEY,
		name = "PoH Clue Item Storage",
		description = "Treasure Chest Storage",
		position = 1,
		section = generalConfig
	)
	default boolean treasureChestStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = FANCY_DRESS_BOX_KEY,
		name = "PoH Fancy Dress Box",
		description = "Random Event Items",
		position = 2,
		section = generalConfig
	)
	default boolean fancyDressBoxStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = MAGIC_WARDROBE_KEY,
		name = "PoH Magic Wardrobe Storage",
		description = "Magic armour and robe sets",
		position = 3,
		section = generalConfig
	)
	default boolean magicWardrobeStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = GRACEFUL_CHECK_KEY,
		name = "PoH Magic Wardrobe Graceful",
		description = "Graceful in every color, which the magic wardrobe also stores. Off by default, as most players"
			+ " wear it all the time.",
		position = 22,
		section = generalConfig
	)
	default boolean gracefulStorageCheck()
	{
		return false;
	}

	@ConfigItem(keyName = SEED_CHECK_KEY,
		name = "Seed Box/Vault",
		description = "Seeds can be stored in a seed box, saplings and seeds in the vault",
		position = 4,
		section = generalConfig
	)
	default boolean seedVaultStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = TACKLE_BOX_CHECK_KEY,
		name = "Tackle Box Items",
		description = "Check for items that could be in your tackle box",
		position = 5,
		section = generalConfig
	)
	default boolean tackleBoxStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = STEEL_KEY_RING_CHECK_KEY,
		name = "Steel Key Ring",
		description = "Stores some keys - One small favor reward",
		position = 6,
		section = generalConfig
	)
	default boolean steelKeyRingStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = TOOL_LEP_CHECK_KEY,
		name = "Tool Leprechaun",
		description = "Stores farming items, note low limits on many items",
		position = 7,
		section = generalConfig
	)
	default boolean toolLeprechaunStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = MASTER_SCROLL_BOOK_CHECK_KEY,
		name = "Master Scroll Book",
		description = "Stores teleport scrolls",
		position = 8,
		section = generalConfig
	)
	default boolean masterScrollBookStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = FOSSIL_STORAGE_CHECK_KEY,
		name = "Fossil Storage",
		description = "Storage for fossils on Fossil Island and in Varrock Museum",
		position = 9,
		section = generalConfig
	)
	default boolean fossilStorageStrorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = ELNOCK_INQUISITOR_CHECK_KEY,
		name = "Puro Puro Storage",
		description = "Elnock Inquisitor will hold some items in Puro Puro",
		position = 10,
		section = generalConfig
	)
	default boolean elnockInquisitorStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = FLAMTAER_BAG_CHECK_KEY,
		name = "Flamtaer Bag Storage",
		description = "Storage for Shades of Morton (minigame) items",
		position = 11,
		section = generalConfig
	)
	default boolean flamtaerBagStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = NIGHTMARE_ZONE_CHECK_KEY,
		name = "Nightmare Zone Potion Storage",
		description = "Potion's which store in the barrels at the nmz (minigame)",
		position = 12,
		section = generalConfig
	)
	default boolean nightmareZoneStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = TOY_BOX_CHECK_KEY,
		name = "PoH Toy Box Storage",
		description = "Toy and holiday item storage",
		position = 13,
		section = generalConfig
	)
	default boolean toyBoxStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = SPICE_RACK_CHECK_KEY,
		name = "Spice rack storage",
		description = "Storage for spicy stew spices in the PoH kitchen",
		position = 14,
		section = generalConfig
	)
	default boolean spiceRackStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = FORESTRY_KIT_CHECK_KEY,
		name = "Forestry kit storage",
		description = "Storage for Forestry-related items",
		position = 15,
		section = generalConfig
	)
	default boolean forestryKitStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = ARMOUR_CASE_CHECK_KEY,
		name = "PoH Armour Case storage",
		description = "Armour and outfit storage",
		position = 16,
		section = generalConfig
	)
	default boolean armourCaseStorageCheck()
	{
		return false; // Only for people to turn on if they want it on, nobody wants BIS gear with little triangles
	}

	@ConfigItem(keyName = MYSTERIOUS_STRANGER_CHECK_KEY,
		name = "Mysterious Stranger",
		description = "Storage for Hallowed Sepulchre items",
		position = 17,
		section = generalConfig
	)
	default boolean mysteriousStrangerStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = PET_HOUSE_SPACE_CHECK_KEY,
		name = "Pet House Space",
		description = "Pet House Space inside the POH",
		position = 18,
		section = generalConfig
	)
	default boolean petHouseStorageCheck()
	{
		return false; // Disabled by Default. Most people don't lose pets in their bank alike BIS gear.
	}

	@ConfigItem(keyName = HOUSE_BOOKCASE_CHECK_KEY,
		name = "PoH Bookcase",
		description = "Bookcase inside the PoH",
		position = 19,
		section = generalConfig
	)
	default boolean bookcaseStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = CAPE_RACK_CHECK_KEY,
		name = "Cape rack storage",
		description = "Storage for capes in the costume room",
		position = 20,
		section = generalConfig
	)
	default boolean capeRackStorageCheck()
	{
		return true;
	}

	@ConfigItem(keyName = HUNTSMANS_KIT_SPACE_CHECK_KEY,
		name = "Huntsman's Kit",
		description = "Check for items that could go in your Huntsman's kit",
		position = 21,
		section = generalConfig
	)
	default boolean huntsmansKitStorageCheck()
	{
		return true;
	}

	@ConfigItem(
		keyName = "overlayImage",
		name = "Overlay Image",
		description = "Configures images to overlay on items wasting space",
		position = 0,
		section = bankInterfaceConfig
	)
	default OverlayImage overlayImage()
	{
		return OverlayImage.DEFAULT;
	}

	@ConfigItem(
		keyName = BANK_TAG_TAB_KEY,
		name = "Wasted Bank Tag",
		description = "Adds a '" + WastedBankTag.TAG_NAME + "' bank tag holding every flagged item. Search the bank for tag:"
			+ WastedBankTag.TAG_NAME + ", or make a tag tab named '" + WastedBankTag.TAG_NAME + "', to see them."
			+ " Requires the Bank Tags plugin.",
		position = 1,
		section = bankInterfaceConfig
	)
	default boolean bankTagTab()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markPlaceholders",
		name = "Mark Placeholders",
		description = "Also show the overlay image and house icon on bank placeholders of storable items",
		position = 2,
		section = bankInterfaceConfig
	)
	default boolean markPlaceholders()
	{
		return true;
	}

	@ConfigItem(
		keyName = BANK_TAG_PLACEHOLDERS_KEY,
		name = "Show Placeholders in Wasted Tag",
		description = "Include bank placeholders of storable items in the '" + WastedBankTag.TAG_NAME + "' bank tag",
		position = 3,
		section = bankInterfaceConfig
	)
	default boolean bankTagPlaceholders()
	{
		return true;
	}

	@ConfigItem(
		keyName = SHOW_WASTED_BUTTON_KEY,
		name = "Show Wasted Items Button",
		description = "Shows the 'Show Wasted Items in Bank' button in the side panel",
		position = 4,
		section = bankInterfaceConfig
	)
	default boolean showWastedButton()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hoverBoxIcons",
		name = "Icons in Hover Box",
		description = "Shows the overlay image, house and STASH icons in the box that says where a flagged item goes."
			+ " Turn off for a plain text tooltip.",
		position = 5,
		section = bankInterfaceConfig
	)
	default boolean hoverBoxIcons()
	{
		return true;
	}

	@ConfigItem(
		keyName = BANK_BUTTON_KEY,
		name = "Wasted Items Button in Bank",
		description = "A small button in the bank, right of the settings button, that shows only the items wasting"
			+ " space; click it again to go back. Needs Wasted Bank Tag on.",
		position = 6,
		section = bankInterfaceConfig
	)
	default boolean bankButton()
	{
		return true;
	}

	@ConfigSection(
		name = "Chat Messages",
		description = "Lines Wasted Bank Space says in game chat",
		position = 6
	)
	String chatMessagesConfig = "chatMessagesConfig";

	@ConfigItem(
		keyName = UPDATE_MESSAGE_KEY,
		name = "Say when updated",
		description = "One line in chat, once, the first time you log in after the Plugin Hub has updated the plugin,"
			+ " saying what the new version brings",
		position = 0,
		section = chatMessagesConfig
	)
	default boolean updateMessage()
	{
		return true;
	}

	@ConfigItem(
		keyName = LAST_VERSION_KEY,
		name = "Last version",
		description = "The plugin version that last said what's new in chat",
		hidden = true
	)
	default String lastVersion()
	{
		return "";
	}
}
