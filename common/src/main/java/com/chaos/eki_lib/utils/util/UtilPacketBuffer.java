package com.chaos.eki_lib.utils.util;

import com.chaos.eki_lib.station.data.EnumStationLevel;
import com.chaos.eki_lib.station.data.Station;
import net.minecraft.network.FriendlyByteBuf;

public class UtilPacketBuffer {
    public static void encodeStation(Station station, FriendlyByteBuf buf) {
        buf.writeUtf(station.getName(), 100);
        buf.writeBlockPos(station.getPosition());
        buf.writeEnum(station.getLevel());
        buf.writeResourceLocation(station.getDimension());
    }

    public static Station decodeStation(FriendlyByteBuf buf) {
        return new Station(buf.readUtf(100),
                buf.readBlockPos(),
                buf.readEnum(EnumStationLevel.class),
                buf.readResourceLocation());
    }
}
