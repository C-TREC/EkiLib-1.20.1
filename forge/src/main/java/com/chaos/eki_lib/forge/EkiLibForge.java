package com.chaos.eki_lib.forge;

import com.chaos.eki_lib.EkiLib;
import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Forge mod "eki_lib". Fabric runs the "main" entrypoints on the main thread, then the "client" ones; FML constructs
 * mods in parallel on worker threads. The Eki Lib init therefore runs as FMLConstructModEvent work: on the main thread
 * once every mod is constructed, before the register events. Eki Lib creates and registers its blocks / items / ... in
 * static fields and uses them right away (as on Fabric and as upstream did in its static DeferredRegister holders):
 * the registries are opened during the init and closed again after it.
 * <p>
 * Mods built on Eki Lib (Eki Mod) call {@link #init()} first from their own FMLConstructModEvent work (FML runs the
 * queued work of different mods in no fixed order) and use {@link #openRegistries()} around their own init.
 */
@Mod(EkiLib.MODID)
public final class EkiLibForge {
    private static ModContainer container;
    private static boolean initialized;

    public EkiLibForge() {
        // Architectury needs the mod bus before any of its registries / events are used
        EventBuses.registerModEventBus(EkiLib.MODID, FMLJavaModLoadingContext.get().getModEventBus());
        container = ModLoadingContext.get().getActiveContainer();
        FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLConstructModEvent e) -> e.enqueueWork(EkiLibForge::init));
    }

    /** the Eki Lib init (common, then client); runs once, on the main thread */
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ModContainer previous = ModLoadingContext.get().getActiveContainer();
        ModLoadingContext.get().setActiveContainer(container);
        try {
            Runnable closeRegistries = openRegistries();
            try {
                EkiLib.init();
            } catch (Throwable t) {
                EkiLib.LOGGER.error("Eki Lib init failed", t);
                throw t;
            } finally {
                closeRegistries.run();
            }
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> EkiLibForgeClient::init);
        } finally {
            ModLoadingContext.get().setActiveContainer(previous);
        }
    }

    /**
     * Unfreezes the vanilla registries (Forge registry + vanilla wrapper) that are frozen now; the result freezes them
     * again. For mods built on Eki Lib that register through {@link com.chaos.eki_lib.utils.handlers.RegistryHandler}
     * (Registry#register at once) in their own init.
     */
    public static Runnable openRegistries() {
        return ForgeRegistryAccess.openRegistries();
    }
}
