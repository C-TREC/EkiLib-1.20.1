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

import com.chaos.eki_lib.tileentity.TicketVendorTileEntity;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;

public class TicketVendorBlock extends HorizontalBaseBlock implements EntityBlock {
    public static final HorizontalVoxelShapes SHAPES = new HorizontalVoxelShapes(
            Stream.of(
                    Block.box(4, 6, 2.5, 13, 7.25, 4.75),
                    Block.box(4, 0.8934, 4.697039999999999, 13, 3.6434, 6.697039999999999),
                    Block.box(7.5, 0.25, 2, 13, 1.5, 3),
                    Block.box(7.5, 1.5, 1, 13, 5, 2),
                    Block.box(4, 0.25, 7, 13, 16, 16),
                    Block.box(4, 5, 0, 7.5, 5.75, 1.5),
                    Block.box(4, 0.25, 0, 7.5, 5, 2),
                    Block.box(3.5, 0.25, 0, 4, 5, 15),
                    Block.box(13, 0.25, 0, 13.5, 5, 15),
                    Block.box(0, 0.25, 1, 3.5, 5, 15),
                    Block.box(13.5, 0.25, 1, 16, 5, 15),
                    Block.box(0, 5, 4.75, 3.5, 9, 15),
                    Block.box(13.5, 5, 4.75, 16, 9, 15),
                    Block.box(0, 9, 6.5, 3.5, 13, 15),
                    Block.box(13.5, 9, 6.5, 16, 13, 15),
                    Block.box(4, 13, 6, 13, 16, 7),
                    Block.box(0, 13, 7, 3.5, 16, 15),
                    Block.box(13.5, 13, 7, 16, 16, 15),
                    Block.box(3.5, 13, 6, 4, 16, 7),
                    Block.box(13, 13, 6, 13.5, 16, 7),
                    Block.box(13, 0.25, 7, 13.5, 16, 16),
                    Block.box(3.5, 0.25, 7, 4, 16, 16),
                    Block.box(0, 0.25, 15, 3.5, 16, 16),
                    Block.box(13.5, 0.25, 15, 16, 16, 16),
                    Block.box(0, 0, 0, 16, 0.25, 16),
                    Block.box(13, 2.20881, 4.049759999999999, 13.5, 12.20881, 6.299759999999999),
                    Block.box(3.5, 2.20881, 4.049759999999999, 4, 12.20881, 6.299759999999999),
                    Block.box(13.5, 2.40015, 4.511699999999999, 16, 13.90015, 6.761699999999999),
                    Block.box(0, 2.40015, 4.511699999999999, 3.5, 13.90015, 6.761699999999999),
                    Block.box(4, 5.20881, 4.299759999999999, 13, 12.20881, 5.299759999999999)
            ),
            Stream.of(
                    Block.box(3, 6, 11.25, 12, 7.25, 13.5),
                    Block.box(3, 0.8934, 9.30296, 12, 3.6434, 11.30296),
                    Block.box(3, 0.25, 13, 8.5, 1.5, 14),
                    Block.box(3, 1.5, 14, 8.5, 5, 15),
                    Block.box(3, 0.25, 0, 12, 16, 9),
                    Block.box(8.5, 5, 14.5, 12, 5.75, 16),
                    Block.box(8.5, 0.25, 14, 12, 5, 16),
                    Block.box(12, 0.25, 1, 12.5, 5, 16),
                    Block.box(2.5, 0.25, 1, 3, 5, 16),
                    Block.box(12.5, 0.25, 1, 16, 5, 15),
                    Block.box(0, 0.25, 1, 2.5, 5, 15),
                    Block.box(12.5, 5, 1, 16, 9, 11.25),
                    Block.box(0, 5, 1, 2.5, 9, 11.25),
                    Block.box(12.5, 9, 1, 16, 13, 9.5),
                    Block.box(0, 9, 1, 2.5, 13, 9.5),
                    Block.box(3, 13, 9, 12, 16, 10),
                    Block.box(12.5, 13, 1, 16, 16, 9),
                    Block.box(0, 13, 1, 2.5, 16, 9),
                    Block.box(12, 13, 9, 12.5, 16, 10),
                    Block.box(2.5, 13, 9, 3, 16, 10),
                    Block.box(2.5, 0.25, 0, 3, 16, 9),
                    Block.box(12, 0.25, 0, 12.5, 16, 9),
                    Block.box(12.5, 0.25, 0, 16, 16, 1),
                    Block.box(0, 0.25, 0, 2.5, 16, 1),
                    Block.box(0, 0, 0, 16, 0.25, 16),
                    Block.box(2.5, 2.20881, 9.70024, 3, 12.20881, 11.95024),
                    Block.box(12, 2.20881, 9.70024, 12.5, 12.20881, 11.95024),
                    Block.box(0, 2.40015, 9.2383, 2.5, 13.90015, 11.4883),
                    Block.box(12.5, 2.40015, 9.2383, 16, 13.90015, 11.4883),
                    Block.box(3, 5.20881, 10.70024, 12, 12.20881, 11.70024)
            ),
            Stream.of(
                    Block.box(11.25, 6, 4, 13.5, 7.25, 13),
                    Block.box(9.30296, 0.8934, 4, 11.30296, 3.6434, 13),
                    Block.box(13, 0.25, 7.5, 14, 1.5, 13),
                    Block.box(14, 1.5, 7.5, 15, 5, 13),
                    Block.box(0, 0.25, 4, 9, 16, 13),
                    Block.box(14.5, 5, 4, 16, 5.75, 7.5),
                    Block.box(14, 0.25, 4, 16, 5, 7.5),
                    Block.box(1, 0.25, 3.5, 16, 5, 4),
                    Block.box(1, 0.25, 13, 16, 5, 13.5),
                    Block.box(1, 0.25, 0, 15, 5, 3.5),
                    Block.box(1, 0.25, 13.5, 15, 5, 16),
                    Block.box(1, 5, 0, 11.25, 9, 3.5),
                    Block.box(1, 5, 13.5, 11.25, 9, 16),
                    Block.box(1, 9, 0, 9.5, 13, 3.5),
                    Block.box(1, 9, 13.5, 9.5, 13, 16),
                    Block.box(9, 13, 4, 10, 16, 13),
                    Block.box(1, 13, 0, 9, 16, 3.5),
                    Block.box(1, 13, 13.5, 9, 16, 16),
                    Block.box(9, 13, 3.5, 10, 16, 4),
                    Block.box(9, 13, 13, 10, 16, 13.5),
                    Block.box(0, 0.25, 13, 9, 16, 13.5),
                    Block.box(0, 0.25, 3.5, 9, 16, 4),
                    Block.box(0, 0.25, 0, 1, 16, 3.5),
                    Block.box(0, 0.25, 13.5, 1, 16, 16),
                    Block.box(0, 0, 0, 16, 0.25, 16),
                    Block.box(9.70024, 2.20881, 13, 11.95024, 12.20881, 13.5),
                    Block.box(9.70024, 2.20881, 3.5, 11.95024, 12.20881, 4),
                    Block.box(9.2383, 2.40015, 13.5, 11.4883, 13.90015, 16),
                    Block.box(9.2383, 2.40015, 0, 11.4883, 13.90015, 3.5),
                    Block.box(10.70024, 5.20881, 4, 11.70024, 12.20881, 13)
            ),
            Stream.of(
                    Block.box(2.5, 6, 3, 4.75, 7.25, 12),
                    Block.box(4.697039999999999, 0.8934, 3, 6.697039999999999, 3.6434, 12),
                    Block.box(2, 0.25, 3, 3, 1.5, 8.5),
                    Block.box(1, 1.5, 3, 2, 5, 8.5),
                    Block.box(7, 0.25, 3, 16, 16, 12),
                    Block.box(0, 5, 8.5, 1.5, 5.75, 12),
                    Block.box(0, 0.25, 8.5, 2, 5, 12),
                    Block.box(0, 0.25, 12, 15, 5, 12.5),
                    Block.box(0, 0.25, 2.5, 15, 5, 3),
                    Block.box(1, 0.25, 12.5, 15, 5, 16),
                    Block.box(1, 0.25, 0, 15, 5, 2.5),
                    Block.box(4.75, 5, 12.5, 15, 9, 16),
                    Block.box(4.75, 5, 0, 15, 9, 2.5),
                    Block.box(6.5, 9, 12.5, 15, 13, 16),
                    Block.box(6.5, 9, 0, 15, 13, 2.5),
                    Block.box(6, 13, 3, 7, 16, 12),
                    Block.box(7, 13, 12.5, 15, 16, 16),
                    Block.box(7, 13, 0, 15, 16, 2.5),
                    Block.box(6, 13, 12, 7, 16, 12.5),
                    Block.box(6, 13, 2.5, 7, 16, 3),
                    Block.box(7, 0.25, 2.5, 16, 16, 3),
                    Block.box(7, 0.25, 12, 16, 16, 12.5),
                    Block.box(15, 0.25, 12.5, 16, 16, 16),
                    Block.box(15, 0.25, 0, 16, 16, 2.5),
                    Block.box(0, 0, 0, 16, 0.25, 16),
                    Block.box(4.049759999999999, 2.20881, 2.5, 6.299759999999999, 12.20881, 3),
                    Block.box(4.049759999999999, 2.20881, 12, 6.299759999999999, 12.20881, 12.5),
                    Block.box(4.511699999999999, 2.40015, 0, 6.761699999999999, 13.90015, 2.5),
                    Block.box(4.511699999999999, 2.40015, 12.5, 6.761699999999999, 13.90015, 16),
                    Block.box(4.299759999999999, 5.20881, 3, 5.299759999999999, 12.20881, 12)
            ));


    public TicketVendorBlock() {
        // upstream: Material.IRON, hardness 5 / resistance 6, METAL sound, iron pickaxe (harvest level 2), requires tool
        super(Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0f, 6.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops());
    }

    @Override
    public InteractionResult use(BlockState state, Level worldIn, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(handIn);
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (te instanceof TicketVendorTileEntity) {
            TicketVendorTileEntity TVte = (TicketVendorTileEntity) te;
            if (!TVte.checkStation())
                TVte.setStationPos(null);
            if (stack.getItem() instanceof StationTunerItem) {
                if (!stack.hasTag()) {
                    player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.SUCCESS;
                }
                CompoundTag nbt = stack.getTag();
                if (UtilCastMagic.castItem(StationTunerItem.class, stack.getItem()).getStation(nbt, worldIn).isPresent() && nbt.contains(UtilStationConverter.POSITION)) {
                    TVte.setStationPos(UtilStationConverter.toBlockPos(nbt, UtilStationConverter.POSITION));
                    player.displayClientMessage(Component.translatable("eki_lib.message.station_bind")
                            .append(Component.literal(TVte.getStation().getName()).withStyle(ChatFormatting.BOLD))
                            .withStyle(ChatFormatting.GREEN), true);
                } else {
                    player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.SUCCESS;
            }
            if (!worldIn.isClientSide) {
                // upstream: NetworkHooks.openGui(player, TVte, pos)
                dev.architectury.registry.menu.MenuRegistry.openExtendedMenu((net.minecraft.server.level.ServerPlayer) player, TVte);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity te = worldIn.getBlockEntity(pos);
            if (te instanceof TicketVendorTileEntity)
                Containers.dropContents(worldIn, pos, (Container) te);
        }
        super.onRemove(state, worldIn, pos, newState, isMoving);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return SHAPES.getByDirection(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TicketVendorTileEntity(pos, state);
    }
}
