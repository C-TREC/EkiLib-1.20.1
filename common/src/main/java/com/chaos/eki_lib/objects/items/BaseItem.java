package com.chaos.eki_lib.objects.items;

import net.minecraft.world.item.Item;

/** Upstream put every BaseItem in the Eki Lib item group; on Fabric the tab membership is set at registration. */
public class BaseItem extends Item {
    public BaseItem(Properties properties) {
        super(properties);
    }
}
