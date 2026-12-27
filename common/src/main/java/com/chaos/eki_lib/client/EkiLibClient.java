package com.chaos.eki_lib.client;

import com.chaos.eki_lib.gui.screen.StationSelectionScreen;
import com.chaos.eki_lib.gui.screen.TicketVendorScreen;
import com.chaos.eki_lib.tileentity.renderer.StationNameplateTER;
import com.chaos.eki_lib.utils.handlers.ContainerHandler;
import com.chaos.eki_lib.utils.handlers.RegistryHandler;
import com.chaos.eki_lib.utils.handlers.TileEntityHandler;
import com.chaos.eki_lib.utils.util.UtilDimensionHelper;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.client.rendering.RenderTypeRegistry;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import org.lwjgl.glfw.GLFW;

/**
 * Upstream ClientHandler (FMLClientSetupEvent): render layer, TER, screen factory, key binding (L, category "eki")
 * and a ClientTickEvent listener that opens the station menu. Called by the loader glue (Fabric "client" entrypoint,
 * Forge client init).
 */
public class EkiLibClient {
    public static KeyMapping[] keyBindings;

    public static void init() {
        keyBindings = new KeyMapping[1];
        keyBindings[0] = new KeyMapping("Open Eki Lib's Menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, "eki");
        KeyMappingRegistry.register(keyBindings[0]);

        RenderTypeRegistry.register(RenderType.solid(), RegistryHandler.STATION_NAME_PLATE);
        BlockEntityRendererRegistry.register(TileEntityHandler.STATION_NAMEPLATE, StationNameplateTER::new);
        MenuRegistry.registerScreenFactory(ContainerHandler.TICKET_VENDOR_CONTAINER, TicketVendorScreen::new);
        EkiLibClientNetwork.init();
        ClientTickEvent.CLIENT_POST.register(EkiLibClient::onClientTick);
    }

    public static void onClientTick(Minecraft mc) {
        if (keyBindings[0].consumeClick() && mc.player != null && mc.level != null) {
            mc.setScreen(
                    new StationSelectionScreen(
                            null,
                            UtilDimensionHelper.getDimension(mc.level),
                            mc.player));
        }
    }
}
