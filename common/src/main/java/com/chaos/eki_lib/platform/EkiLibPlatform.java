package com.chaos.eki_lib.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/**
 * Loader services of Eki Lib (com.chaos.eki_lib.platform.fabric / .forge). Eki Lib and the mods built on it register
 * at once (as the 1.20.4 Fabric port and upstream's static holders): {@link #register} is Registry#register on Fabric
 * and the Forge registry's register on Forge, where the vanilla registries are locked against Registry#register.
 */
public final class EkiLibPlatform {
    private EkiLibPlatform() {
    }

    /** registers {@code entry} as {@code id} at once */
    @ExpectPlatform
    public static <T> void register(Registry<T> registry, ResourceLocation id, T entry) {
        throw new AssertionError();
    }

    /**
     * Opens the registries for registering at once (and for making blocks / items: their holders need open registries);
     * the result closes them again. Fabric: nothing to do. Forge: unfreezes the frozen registries, re-entrant (the
     * outermost close freezes them again); call it on the main thread, in FMLConstructModEvent work.
     */
    @ExpectPlatform
    public static Runnable openRegistries() {
        throw new AssertionError();
    }
}
