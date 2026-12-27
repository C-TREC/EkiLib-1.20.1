package com.chaos.eki_lib.objects.blocks;

import com.chaos.eki_lib.objects.blocks.base.HorizontalBaseBlock;
import com.chaos.eki_lib.utils.util.voxel_shapes.HorizontalVoxelShapes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

public class SideSlabBlock<T extends Block> extends HorizontalBaseBlock {
    public static final HorizontalVoxelShapes SHAPES = new HorizontalVoxelShapes(
            Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0),
            Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 8.0),
            Block.box(0.0, 0.0, 0.0, 8.0, 16.0, 16.0),
            Block.box(8.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    );

    /** Upstream took a Forge RegistryObject; any supplier of the (already registered) parent block works here. */
    public SideSlabBlock(Supplier<T> parentBlock) {
        super(Properties.copy(parentBlock.get()));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return SHAPES.getByDirection(state.getValue(FACING));
    }

    @Override
    public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
        if (newState.getBlock() == state.getBlock())
            return;
    }
}
