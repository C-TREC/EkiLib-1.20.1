package com.chaos.eki_lib.utils.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class UtilDimensionHelper {
    public static ResourceLocation getDimension(Level world) {
        return world.dimension().location();
    }
}
