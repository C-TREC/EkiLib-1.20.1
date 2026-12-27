package com.chaos.eki_lib;

import com.chaos.eki_lib.station.StationWorldData;
import com.chaos.eki_lib.utils.handlers.ContainerHandler;
import com.chaos.eki_lib.utils.handlers.PacketHandler;
import com.chaos.eki_lib.utils.handlers.RegistryHandler;
import com.chaos.eki_lib.utils.handlers.StationHandler;
import com.chaos.eki_lib.utils.handlers.TileEntityHandler;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.registry.CreativeTabRegistry;
import com.chaos.eki_lib.platform.EkiLibPlatform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Common init, called by the loader glue (Fabric "main" entrypoint com.chaos.eki_lib.fabric.EkiLibFabric, Forge
 * com.chaos.eki_lib.forge.EkiLibForge). Upstream (Forge 1.16) hooks and their replacements:
 * DeferredRegister -> registered at once (EkiLibPlatform#register; Registry#register on Fabric, as the 1.20.4 port); FMLCommonSetupEvent (packet init)
 * -> init; WorldEvent.Load -> LifecycleEvent.SERVER_LEVEL_LOAD; WorldEvent.Save/Unload -> StationWorldData always
 * dirty, writes the current list when saved; PlayerLoggedInEvent -> PlayerEvent.PLAYER_JOIN.
 */
public class EkiLib {
    public static final String MODID = "eki_lib";
    public static final Logger LOGGER = LogManager.getLogger("Eki Lib");

    public static CreativeModeTab EkiLibGroup;

    public static void init() {
        // Forge: the blocks / items / ... are made and registered at once (static init of RegistryHandler and the
        // other holders), so the registries are held open for all of it (re-entrant: a caller may hold them already)
        Runnable closeRegistries = EkiLibPlatform.openRegistries();
        try {
            RegistryHandler.init();
            TileEntityHandler.init();
            ContainerHandler.init();
            EkiLibGroup = CreativeTabRegistry.create(builder -> builder
                    .title(Component.translatable("itemGroup.eki_lib_tab"))
                    .icon(() -> new ItemStack(RegistryHandler.STATION_TUNER))
                    .displayItems((params, output) -> RegistryHandler.EKI_LIB_GROUP.forEach(output::accept)));
            EkiLibPlatform.register(BuiltInRegistries.CREATIVE_MODE_TAB, new ResourceLocation(MODID, "eki_lib_tab"), EkiLibGroup);
        } finally {
            closeRegistries.run();
        }
        PacketHandler.init();

        LifecycleEvent.SERVER_LEVEL_LOAD.register((ServerLevel world) -> {
            StationWorldData saver = StationWorldData.forWorld(world);
            StationHandler.INSTANCE.init(saver.stations);
        });
        PlayerEvent.PLAYER_JOIN.register(player ->
                PacketHandler.sendInitStationHandler(player, StationHandler.INSTANCE.getStations()));
    }
}
