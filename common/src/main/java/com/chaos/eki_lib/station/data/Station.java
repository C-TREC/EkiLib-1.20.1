package com.chaos.eki_lib.station.data;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class Station {
    // upstream: World.OVERWORLD.getRegistryName() (the key's registry name, "minecraft:dimension")
    public static final Station DUMMY = new Station("", new BlockPos(-1, -1, -1), EnumStationLevel.NON, Level.OVERWORLD.registry());

    protected String name;
    protected BlockPos position;
    protected EnumStationLevel level;
    protected ResourceLocation dimension;

    public Station(String name, BlockPos pos, EnumStationLevel lvl, ResourceLocation dimension) {
        this.name = name;
        this.position = pos;
        this.level = lvl;
        this.dimension = dimension;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BlockPos getPosition() {
        return position;
    }

    public String getFormattedPosition() {
        return String.format("(%d, %d, %d)", position.getX(), position.getY(), position.getZ());
    }

    public EnumStationLevel getLevel() {
        return level;
    }

    public void setLevel(EnumStationLevel level) {
        this.level = level;
    }

    public ResourceLocation getDimension() {
        return dimension;
    }

    public boolean hasNull() {
        return name == null || position == null || level == null;
    }

    public boolean equalsByName(Station station, boolean sensitive) {
        return sensitive ? name.equals(station.name) : name.equalsIgnoreCase(station.name);
    }

    public boolean equalsByName(String name, boolean sensitive) {
        return sensitive ? this.name.equals(name) : this.name.equalsIgnoreCase(name);
    }

    public boolean equalsByPos(Station station) {
        return station.position.equals(position);
    }

    public boolean equalsByPos(BlockPos pos) {
        return position.equals(pos);
    }
}
