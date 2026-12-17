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

package com.wastedbankspace.model.locations;

import com.wastedbankspace.model.StorableItem;
import lombok.Getter;
import net.runelite.api.gameval.ItemID;

@Getter
public enum MasterScrollBook implements StorableItem {
    /* https://oldschool.runescape.wiki/w/Teleport_scrolls */
    /* Treasure Trail Rewards */
    DIGSITE_TELEPORT(ItemID.TELEPORTSCROLL_DIGSITE),
    FELDIP_HILLS_TELEPORT(ItemID.TELEPORTSCROLL_FELDIP),
    IORWERTH_CAMP_TELEPORT(ItemID.TELEPORTSCROLL_ELF),
    LUMBERYARD_TELEPORT(ItemID.TELEPORTSCROLL_LUMBERYARD),
    LUNAR_ISLE_TELEPORT(ItemID.TELEPORTSCROLL_LUNARISLE),
    MORTTON_TELEPORT(ItemID.TELEPORTSCROLL_MORTTON),
    MOS_LEHARMLESS_TELEPORT(ItemID.TELEPORTSCROLL_MOSLES),
    NARDAH_TELEPORT(ItemID.TELEPORTSCROLL_NARDAH),
    PEST_CONTROL_TELEPORT(ItemID.TELEPORTSCROLL_PESTCONTROL),
    PISCATORIS_TELEPORT(ItemID.TELEPORTSCROLL_PISCATORIS),
    TAI_BWO_WANNAI_TELEPORT(ItemID.TELEPORTSCROLL_TAIBWO),
    /* Other */
    CHASM_TELEPORT_SCROLL(ItemID.TELEPORTSCROLL_CHASMOFFIRE),
    COLOSSAL_WYRM_TELEPORT_SCROLL(ItemID.TELEPORTSCROLL_COLOSSAL_WYRM),
    GUTHIXIAN_TEMPLE_TELEPORT(ItemID.TELEPORTSCROLL_GUTHIXIAN_TEMPLE),
    KEY_MASTER_TELEPORT(ItemID.TELEPORTSCROLL_CERBERUS),
    REVENANT_CAVE_TELEPORT(ItemID.TELEPORTSCROLL_REVENANTS),
    SPIDER_CAVE_TELEPORT(ItemID.TELEPORTSCROLL_SPIDERCAVE),
    WATSON_TELEPORT(ItemID.TELEPORTSCROLL_WATSON),
    ZULANDRA_TELEPORT(ItemID.TELEPORTSCROLL_ZULANDRA),

    ARDEAGLAIS_TELEPORT(ItemID.TELEPORTSCROLL_ARDEAGLAIS);
    private final int itemID;
    @Getter
    private final String location = "Master Scroll Book";
    @Getter
    private final boolean isBis;

    MasterScrollBook(int itemID) {
        this.itemID = itemID;
        this.isBis = false;
    }
}
