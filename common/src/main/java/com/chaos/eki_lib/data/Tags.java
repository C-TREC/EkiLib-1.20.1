package com.chaos.eki_lib.data;

import com.chaos.eki_lib.EkiLib;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class Tags {
    public static final TagKey<Item> ticketTag = TagKey.create(Registries.ITEM, new ResourceLocation(EkiLib.MODID, "ticket"));
    public static final TagKey<Block> registrableTag = TagKey.create(Registries.BLOCK, new ResourceLocation(EkiLib.MODID, "station_registrable"));
}
