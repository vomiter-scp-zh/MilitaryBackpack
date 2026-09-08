package com.vomiter.militarybackpack.compat.taczmagazines;

import java.util.UUID;

/** Additional source information carried by TaCZMagazines' existing selection packet. */
public interface BackpackMagazineSelection {
    int militarybackpack$getSlot();
    UUID militarybackpack$getBackpackId();
    void militarybackpack$setBackpackId(UUID backpackId);
}
