package com.chaos.eki_lib.utils.handlers;

import com.chaos.eki_lib.EkiLib;
import com.chaos.eki_lib.objects.items.TicketItem;
import com.chaos.eki_lib.station.data.Station;
import com.chaos.eki_lib.tileentity.TicketVendorTileEntity;
import com.chaos.eki_lib.utils.util.UtilPacketBuffer;
import com.chaos.eki_lib.utils.util.UtilStationConverter;
import com.google.common.collect.Lists;
import io.netty.buffer.Unpooled;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * Upstream: a Forge SimpleChannel "eki_lib:main" (protocol 7) with 5 messages. Here: one play channel per message
 * (Architectury NetworkManager; on Fabric plain Fabric play channels, as the 1.20.4 port), same payloads (PacketNoticeStationChanged, PacketInitStationHandler, PacketReloadStationHandler, PacketBindTuner,
 * PacketVendorSpawnTicket). Client-side receivers/senders are in {@link com.chaos.eki_lib.client.EkiLibClientNetwork}.
 */
public class PacketHandler {
    public static final ResourceLocation NOTICE_STATION_CHANGED = new ResourceLocation(EkiLib.MODID, "notice_station_changed");
    public static final ResourceLocation INIT_STATION_HANDLER = new ResourceLocation(EkiLib.MODID, "init_station_handler");
    public static final ResourceLocation RELOAD_STATION_HANDLER = new ResourceLocation(EkiLib.MODID, "reload_station_handler");
    public static final ResourceLocation BIND_TUNER = new ResourceLocation(EkiLib.MODID, "bind_tuner");
    public static final ResourceLocation VENDOR_SPAWN_TICKET = new ResourceLocation(EkiLib.MODID, "vendor_spawn_ticket");

    public static void init() {
        // PacketReloadStationHandler (client -> server)
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, RELOAD_STATION_HANDLER, (buf, context) -> {
            List<Station> stations = decodeStations(buf);
            MinecraftServer server = ((ServerPlayer) context.getPlayer()).server;
            context.queue(() -> {
                StationHandler.INSTANCE.reload(stations);
                sendToAll(server, NOTICE_STATION_CHANGED, encodeStations(StationHandler.INSTANCE.getStations()));
            });
        });
        // PacketBindTuner (client -> server)
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, BIND_TUNER, (buf, context) -> {
            ServerPlayer player = (ServerPlayer) context.getPlayer();
            Station targetStation = UtilPacketBuffer.decodeStation(buf);
            CompoundTag nbt = new CompoundTag();
            nbt.putIntArray(UtilStationConverter.POSITION, UtilStationConverter.toIntegerArray(targetStation.getPosition()));
            context.queue(() -> player.getMainHandItem().setTag(nbt));
        });
        // PacketVendorSpawnTicket (client -> server)
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, VENDOR_SPAWN_TICKET, (buf, context) -> {
            ServerPlayer player = (ServerPlayer) context.getPlayer();
            BlockPos pos = buf.readBlockPos();
            int ticketType = buf.readVarInt();
            double value = buf.readDouble();
            context.queue(() -> vendorSpawnTicket(player, pos, ticketType, value));
        });
    }

    private static void vendorSpawnTicket(ServerPlayer sender, BlockPos pos, int ticketType, double value) {
        TicketItem ticket;
        ServerLevel world = sender.serverLevel();
        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof TicketVendorTileEntity) {
            TicketVendorTileEntity TVte = (TicketVendorTileEntity) te;
            switch (ticketType) {
                case 2:
                    ticket = RegistryHandler.IC_TICKET;
                    break;
                case 1:
                default:
                    ticket = RegistryHandler.TICKET;
            }
            CompoundTag nbt = new CompoundTag();
            nbt.putDouble("value", value);
            ItemStack stack = new ItemStack(ticket, 1);
            stack.setTag(nbt);
            if (!TVte.getItems().get(0).isEmpty())
                world.addFreshEntity(new ItemEntity(world, pos.getX(), pos.getY(), pos.getZ(), stack));
            else {
                TVte.setItem(0, stack);
                TVte.setChanged();
            }
        }
    }

    /** PacketInitStationHandler (server -> one client), sent on login. */
    public static void sendInitStationHandler(ServerPlayer player, List<Station> stations) {
        NetworkManager.sendToPlayer(player, INIT_STATION_HANDLER, encodeStations(stations));
    }

    private static void sendToAll(MinecraftServer server, ResourceLocation id, FriendlyByteBuf buf) {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
            NetworkManager.sendToPlayer(player, id, new FriendlyByteBuf(buf.copy()));
    }

    public static FriendlyByteBuf encodeStations(List<Station> stations) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeVarInt(stations.size());
        stations.forEach(station -> UtilPacketBuffer.encodeStation(station, buf));
        return buf;
    }

    public static List<Station> decodeStations(FriendlyByteBuf buf) {
        List<Station> stations = Lists.newArrayList();
        int counter = buf.readVarInt();
        for (int i = 0; i < counter; i++)
            stations.add(UtilPacketBuffer.decodeStation(buf));
        return stations;
    }
}
