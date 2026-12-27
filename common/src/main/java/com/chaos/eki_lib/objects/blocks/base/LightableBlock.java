package com.chaos.eki_lib.objects.blocks.base;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LightableBlock extends BaseBlock {
    public LightableBlock(Properties properties, int light) {
        super(setLightLevel(properties, light));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    // upstream: getRenderShape (MCP) = getOcclusionShape (Mojang)
    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return Shapes.empty();
    }

    /** As upstream, this mutates (and returns) the given properties. */
    private static Properties setLightLevel(Properties p, int l) {
        return p.lightLevel(s -> l);
    }

    public static class LightableHorizontalBlock extends HorizontalBaseBlock {
        public LightableHorizontalBlock(Properties properties, int light) {
            super(setLightLevel(properties, light));
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        public VoxelShape getOcclusionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
            return Shapes.empty();
        }
    }

    public static class LightableDirectionalBlock extends DirectionalBaseBlock {
        public LightableDirectionalBlock(Properties properties, int light) {
            super(setLightLevel(properties, light));
        }

        @Override
        public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }

        @Override
        public VoxelShape getOcclusionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
            return Shapes.empty();
        }
    }
}
