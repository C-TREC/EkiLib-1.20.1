package com.chaos.eki_lib.platform.forge;

import com.chaos.eki_lib.forge.EkiLibForge;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

/** Forge side of {@link com.chaos.eki_lib.platform.EkiLibPlatform} */
public final class EkiLibPlatformImpl {
    private EkiLibPlatformImpl() {
    }

    /**
     * Forge wraps the vanilla registries (NamespacedWrapper) and locks Registry#register on them ("Can not register to a
     * locked registry"): those go through their Forge registry, the others (not wrapped) through Registry#register.
     * The registries are held open for the call (re-entrant; outside an open window the entry is registered all the same).
     */
    public static <T> void register(Registry<T> registry, ResourceLocation id, T entry) {
        Runnable close = EkiLibForge.openRegistries();
        try {
            ForgeRegistry<T> fr = RegistryManager.ACTIVE.getRegistry(registry.key().location());
            if (fr != null) {
                fr.register(id, entry);
            } else {
                Registry.register(registry, id, entry);
            }
        } finally {
            close.run();
        }
    }

    public static Runnable openRegistries() {
        return EkiLibForge.openRegistries();
    }
}
