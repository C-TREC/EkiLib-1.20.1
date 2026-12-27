package com.chaos.eki_lib.objects.blocks;

import com.chaos.eki_lib.objects.blocks.base.HorizontalBaseBlock;
import com.chaos.eki_lib.objects.items.StationTunerItem;
import com.chaos.eki_lib.utils.util.UtilCastMagic;
import com.chaos.eki_lib.utils.util.UtilStationConverter;
import com.chaos.eki_lib.utils.util.voxel_shapes.HorizontalVoxelShapes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.stream.Stream;

import com.chaos.eki_lib.tileentity.StationNameplateTileEntity;

public class StationNameplateBlock extends HorizontalBaseBlock implements EntityBlock {
    public static final HorizontalVoxelShapes SHAPES = new HorizontalVoxelShapes(
            Stream.of(
                    Block.box(-6.0, 6.0, 15.0, 22.0, 16.0, 16.75),
                    Block.box(-6.0, 6.0, 14.5, -5.0, 16.0, 15.0),
                    Block.box(-6.0, 6.0, 16.75, 22.0, 16.0, 17.25),
                    Block.box(21.0, 6.0, 14.5, 22.0, 16.0, 15.0),
                    Block.box(-5.0, 6.0, 14.5, 21.0, 6.75, 15.0),
                    Block.box(-5.0, 15.25, 14.5, 21.0, 16.0, 15.0)
            ),
            Stream.of(
                    Block.box(-6.0, 6.0, -0.75, 22.0, 16.0, 1.0),
                    Block.box(21.0, 6.0, 1.0, 22.0, 16.0, 1.5),
                    Block.box(-6.0, 6.0, -1.25, 22.0, 16.0, -0.75),
                    Block.box(-6.0, 6.0, 1.0, -5.0, 16.0, 1.5),
                    Block.box(-5.0, 6.0, 1.0, 21.0, 6.75, 1.5),
                    Block.box(-5.0, 15.25, 1.0, 21.0, 16.0, 1.5)
            ),
            Stream.of(
                    Block.box(-0.75, 6.0, -6.0, 1.0, 16.0, 22.0),
                    Block.box(1.0, 6.0, -6.0, 1.5, 16.0, -5.0),
                    Block.box(-1.25, 6.0, -6.0, -0.75, 16.0, 22.0),
                    Block.box(1.0, 6.0, 21.0, 1.5, 16.0, 22.0),
                    Block.box(1.0, 6.0, -5.0, 1.5, 6.75, 21.0),
                    Block.box(1.0, 15.25, -5.0, 1.5, 16.0, 21.0)
            ),
            Stream.of(
                    Block.box(15.0, 6.0, -6.0, 16.75, 16.0, 22.0),
                    Block.box(14.5, 6.0, 21.0, 15.0, 16.0, 22.0),
                    Block.box(16.75, 6.0, -6.0, 17.25, 16.0, 22.0),
                    Block.box(14.5, 6.0, -6.0, 15.0, 16.0, -5.0),
                    Block.box(14.5, 6.0, -5.0, 15.0, 6.75, 21.0),
                    Block.box(14.5, 15.25, -5.0, 15.0, 16.0, 21.0)
            ));


    public StationNameplateBlock() {
        // upstream: Material.BARRIER, hardness 2 / resistance 3, BASALT sound
        super(Properties.of()
                .mapColor(MapColor.NONE)
                .strength(2.0f, 3.0f)
                .sound(SoundType.BASALT));
    }

    @Override
    public InteractionResult use(BlockState state, Level worldIn, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (player.getItemInHand(handIn).getItem() instanceof StationTunerItem && te instanceof StationNameplateTileEntity) {
            StationNameplateTileEntity SNte = (StationNameplateTileEntity) te;
            if (!SNte.checkStation())
                SNte.setStationPos(null);
            ItemStack stack = player.getItemInHand(handIn);
            if (!stack.hasTag()) {
                player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }
            CompoundTag nbt = stack.getTag();
            if (UtilCastMagic.castItem(StationTunerItem.class, stack.getItem()).getStation(nbt, worldIn).isPresent()) {
                SNte.setStationPos(UtilStationConverter.toBlockPos(nbt, UtilStationConverter.POSITION));
                player.displayClientMessage(Component.translatable("eki_lib.message.station_bind")
                        .append(Component.literal(SNte.getStation().getName()).withStyle(ChatFormatting.BOLD))
                        .withStyle(ChatFormatting.GREEN), true);
            } else {
                player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return SHAPES.getByDirection(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StationNameplateTileEntity(pos, state);
    }
}
