package com.chaos.eki_lib.platform.fabric;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/** Fabric side of {@link com.chaos.eki_lib.platform.EkiLibPlatform} */
public final class EkiLibPlatformImpl {
    private EkiLibPlatformImpl() {
    }

    public static <T> void register(Registry<T> registry, ResourceLocation id, T entry) {
        Registry.register(registry, id, entry);
    }

    public static Runnable openRegistries() {
        return () -> {
        };
    }
}
