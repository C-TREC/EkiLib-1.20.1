package com.chaos.eki_lib.utils.handlers;

import com.chaos.eki_lib.EkiLib;
import com.chaos.eki_lib.gui.container.TicketVendorContainer;
import com.chaos.eki_lib.platform.EkiLibPlatform;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;

public class ContainerHandler {
    // upstream: IForgeContainerType.create(TicketVendorContainer::new)
    // Architectury MenuRegistry.ofExtended = Fabric ExtendedScreenHandlerType / Forge IForgeMenuType
    public static final MenuType<TicketVendorContainer> TICKET_VENDOR_CONTAINER = register(
            new ResourceLocation(EkiLib.MODID, "ticket_vendor_container"),
            MenuRegistry.ofExtended((id, inv, buf) -> new TicketVendorContainer(id, inv, buf)));

    private static <T extends MenuType<?>> T register(ResourceLocation id, T type) {
        EkiLibPlatform.register(BuiltInRegistries.MENU, id, type);
        return type;
    }

    public static void init() {
    }
}
