package com.chaos.eki_lib.utils.handlers;

import com.chaos.eki_lib.EkiLib;
import com.chaos.eki_lib.tileentity.StationNameplateTileEntity;
import com.chaos.eki_lib.tileentity.TicketGateTileEntity;
import com.chaos.eki_lib.tileentity.TicketVendorTileEntity;
import com.chaos.eki_lib.platform.EkiLibPlatform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class TileEntityHandler {
    // NB: upstream registered the ticket gate's type as "eki_lib:ticket_gate.json" (sic); kept so saved gates load.
    public static final BlockEntityType<TicketGateTileEntity> TICKET_GATE = register("ticket_gate.json",
            BlockEntityType.Builder.of(TicketGateTileEntity::new, RegistryHandler.TICKET_GATE).build(null));
    public static final BlockEntityType<TicketVendorTileEntity> TICKET_VENDOR = register("ticket_vendor",
            BlockEntityType.Builder.of(TicketVendorTileEntity::new, RegistryHandler.TICKET_VENDOR).build(null));
    public static final BlockEntityType<StationNameplateTileEntity> STATION_NAMEPLATE = register("station_nameplate",
            BlockEntityType.Builder.of(StationNameplateTileEntity::new, RegistryHandler.STATION_NAME_PLATE).build(null));

    private static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType<T> type) {
        EkiLibPlatform.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation(EkiLib.MODID, name), type);
        return type;
    }

    public static void init() {
    }

    /**
     * Port addition: upstream only marked the tile entity dirty, so other players saw a new binding after a chunk
     * reload. Sends the block entity update packet to the watching clients (server side only).
     */
    public static void syncToClients(BlockEntity te) {
        if (te.getLevel() != null && !te.getLevel().isClientSide())
            te.getLevel().sendBlockUpdated(te.getBlockPos(), te.getBlockState(), te.getBlockState(), 3);
    }
}
