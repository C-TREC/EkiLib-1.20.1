package com.chaos.eki_lib.utils.util.voxel_shapes;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.Arrays;
import java.util.stream.Stream;

public class HorizontalVoxelShapes {
    public final VoxelShape[] shapes = new VoxelShape[4];

    /***
     * @param shapesStream, the sequence to resolve is North -> South -> East -> West, otherwise it would return wrong VoxelShape when you call.
     */
    public HorizontalVoxelShapes(Stream<VoxelShape>... shapesStream) {
        this(Arrays.stream(shapesStream)
                .map(stream ->
                        stream.reduce((v1, v2) ->
                                Shapes.join(v1, v2, BooleanOp.OR)).get())
                .toArray(VoxelShape[]::new));
    }

    public HorizontalVoxelShapes(VoxelShape... shapes) {
        if (shapes.length != 4)
            throw new IllegalStateException("DirectionalVoxelShapes only takes six Streams of VoxelShape");
        for (int i = 0; i < 4; i++)
            this.shapes[i] = shapes[i];
    }

    public VoxelShape getByDirection(Direction direction) {
        switch (direction) {
            case SOUTH:
                return getSouth();
            case EAST:
                return getEast();
            case WEST:
                return getWest();
            case NORTH:
            default:
                return getNorth();
        }
    }

    public VoxelShape getNorth() {
        return this.shapes[0];
    }

    public VoxelShape getSouth() {
        return this.shapes[1];
    }

    public VoxelShape getEast() {
        return this.shapes[2];
    }

    public VoxelShape getWest() {
        return this.shapes[3];
    }
}
