package com.chaos.eki_lib.station;

import com.chaos.eki_lib.EkiLib;
import com.chaos.eki_lib.station.data.Station;
import com.chaos.eki_lib.utils.handlers.StationHandler;
import com.chaos.eki_lib.utils.util.UtilStationConverter;
import com.google.common.collect.Lists;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.List;

/**
 * Same file and layout as upstream: data/eki_lib.dat in every dimension folder, {"Station Save Data": [station...]}.
 * Upstream copied the station list into this object on every WorldEvent.Save/Unload and marked it dirty; here the
 * list is taken from {@link StationHandler} when the game saves the data, which is always dirty (same result).
 */
public class StationWorldData extends SavedData {
    public static final String LIST_NAME = "Station Save Data";
    public List<Station> stations = Lists.newArrayList();

    public StationWorldData() {
    }

    public static StationWorldData read(CompoundTag nbt) {
        StationWorldData data = new StationWorldData();
        ListTag list = nbt.getList(LIST_NAME, Tag.TAG_COMPOUND);
        list.forEach(compound -> data.stations.add(new StationWorldDataFixer((CompoundTag) compound).tryFix().getStation()));
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        stations = StationHandler.INSTANCE.getStations();
        ListTag list = new ListTag();
        stations.forEach(station -> list.add(UtilStationConverter.toNBT(station)));
        compound.put(LIST_NAME, list);
        return compound;
    }

    @Override
    public boolean isDirty() {
        return true;
    }

    public static StationWorldData forWorld(ServerLevel world) {
        return world.getDataStorage().computeIfAbsent(StationWorldData::read, StationWorldData::new, EkiLib.MODID);
    }

    public static class StationWorldDataFixer {
        private final CompoundTag nbt;

        public StationWorldDataFixer(CompoundTag oldStationData) {
            nbt = oldStationData;
        }

        public StationWorldDataFixer tryFix() {
            if (nbt.contains("Dimension ID", Tag.TAG_INT)) {
                nbt.putString(UtilStationConverter.DIMENSION, convertIDtoResourceLocation(nbt.getInt("Dimension ID")).toString());
                nbt.remove("Dimension ID");
            }
            return this;
        }

        public Station getStation() {
            return UtilStationConverter.toStation(nbt);
        }

        public ResourceLocation convertIDtoResourceLocation(int id) {
            switch (id) {
                case -1:
                    return Level.NETHER.location();
                case 0:
                    return Level.OVERWORLD.location();
                case 1:
                default:
                    return Level.END.location();
            }
        }
    }
}
