package com.chaos.eki_lib.utils.util;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class UtilCastMagic {
    public static <T extends Item> T castItem(Class<T> clazz, Item item) {
        return cast(clazz, item);
    }

    public static <T extends Block> T castBlock(Class<T> clazz, Block blk) {
        return cast(clazz, blk);
    }

    public static <T extends BlockEntity> T castTileEntity(Class<T> clazz, BlockEntity te) {
        return cast(clazz, te);
    }

    private static <T, K extends T> K cast(Class<K> clazz, T obj) {
        return clazz.cast(obj);
    }
}
