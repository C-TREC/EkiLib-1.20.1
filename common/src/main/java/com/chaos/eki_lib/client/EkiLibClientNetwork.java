package com.chaos.eki_lib.client;

import com.chaos.eki_lib.station.data.Station;
import com.chaos.eki_lib.utils.handlers.PacketHandler;
import com.chaos.eki_lib.utils.handlers.StationHandler;
import com.chaos.eki_lib.utils.util.UtilPacketBuffer;
import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.List;

/**
 * Client half of {@link PacketHandler}. Only touched from client code. Architectury NetworkManager: on Fabric the same
 * play channels as before (eki_lib:*), handled on the network thread, the work queued to the client thread.
 */
public class EkiLibClientNetwork {
    public static void init() {
        // PacketInitStationHandler
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, PacketHandler.INIT_STATION_HANDLER, (buf, context) -> {
            List<Station> stations = PacketHandler.decodeStations(buf);
            context.queue(() -> StationHandler.INSTANCE.init(stations));
        });
        // PacketNoticeStationChanged
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, PacketHandler.NOTICE_STATION_CHANGED, (buf, context) -> {
            List<Station> stations = PacketHandler.decodeStations(buf);
            context.queue(() -> {
                if (Minecraft.getInstance().isSingleplayer())
                    return;
                StationHandler.INSTANCE.reload(stations);
            });
        });
    }

    public static void sendReloadStationHandler(List<Station> stations) {
        NetworkManager.sendToServer(PacketHandler.RELOAD_STATION_HANDLER, PacketHandler.encodeStations(stations));
    }

    public static void sendBindTuner(Station station) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        UtilPacketBuffer.encodeStation(station, buf);
        NetworkManager.sendToServer(PacketHandler.BIND_TUNER, buf);
    }

    public static void sendVendorSpawnTicket(BlockPos pos, int ticketType, double value) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(pos);
        buf.writeVarInt(ticketType);
        buf.writeDouble(value);
        NetworkManager.sendToServer(PacketHandler.VENDOR_SPAWN_TICKET, buf);
    }
}
