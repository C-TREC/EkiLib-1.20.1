package com.chaos.eki_lib.objects.blocks;

import com.chaos.eki_lib.api.EkiLibApi;
import com.chaos.eki_lib.objects.blocks.base.HorizontalBaseBlock;
import com.chaos.eki_lib.objects.items.StationTunerItem;
import com.chaos.eki_lib.objects.items.TicketItem;
import com.chaos.eki_lib.station.data.Station;
import com.chaos.eki_lib.tileentity.TicketGateTileEntity;
import com.chaos.eki_lib.utils.handlers.RegistryHandler;
import com.chaos.eki_lib.utils.util.UtilCastMagic;
import com.chaos.eki_lib.utils.util.UtilDimensionHelper;
import com.chaos.eki_lib.utils.util.UtilDistanceHelper;
import com.chaos.eki_lib.utils.util.UtilStationConverter;
import com.chaos.eki_lib.utils.util.voxel_shapes.HorizontalVoxelShapes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.stream.Stream;

public class TicketGateBlock extends HorizontalBaseBlock implements EntityBlock {
    public static final BooleanProperty OPEN = BooleanProperty.create("open");

    public static final HorizontalVoxelShapes UNOPENED_SHAPES = new HorizontalVoxelShapes(
            Stream.of(
                    Block.box(0.5, 3, 0.25, 2.5, 12.75, 15.75),
                    Block.box(0.5, 0, 2, 3, 3, 14),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.75, 3, 0, 16, 12.75, 16),
                    Block.box(15.5, 6, 0, 15.75, 11, 9.25),
                    Block.box(15.5, 6, 15.75, 15.75, 11, 16),
                    Block.box(2.75, 6, 0.25, 3, 11, 9.25),
                    Block.box(15.5, 3, 0, 15.75, 6, 16),
                    Block.box(2.75, 3, 0.25, 3, 6, 15.75),
                    Block.box(2.75, 11, 0.25, 3, 12.75, 15.75),
                    Block.box(15.5, 11, 0, 15.75, 12.75, 16),
                    Block.box(0, 3, 0, 0.5, 12.75, 16),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(0.5, 13, 12.75, 3, 13.25, 14),
                    Block.box(0.5, 12.75, 5, 3, 13, 16),
                    Block.box(0.5, 12.75, 2, 3, 13.25, 5),
                    Block.box(0.5, 12.75, 0, 3, 13.5, 2),
                    Block.box(0.5, 10.5, 0, 3, 12.75, 0.25),
                    Block.box(0.5, 10.5, 15.75, 3, 12.75, 16),
                    Block.box(0.5, 3, 0, 3, 8, 0.25),
                    Block.box(0.5, 3, 15.75, 3, 8, 16),
                    Block.box(0.5, 8, 0, 3, 10.5, 0.25),
                    Block.box(0.5, 8, 15.75, 3, 10.5, 16),
                    Block.box(9.25, 6, 9, 15.75, 24, 9.5),
                    Block.box(2.5, 6, 9, 9, 24, 9.5)
            ),
            Stream.of(
                    Block.box(13.5, 3, 0.25, 15.5, 12.75, 15.75),
                    Block.box(13, 0, 2, 15.5, 3, 14),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 3, 0, 0.25, 12.75, 16),
                    Block.box(0.25, 6, 6.75, 0.5, 11, 16),
                    Block.box(0.25, 6, 0, 0.5, 11, 0.25),
                    Block.box(13, 6, 6.75, 13.25, 11, 15.75),
                    Block.box(0.25, 3, 0, 0.5, 6, 16),
                    Block.box(13, 3, 0.25, 13.25, 6, 15.75),
                    Block.box(13, 11, 0.25, 13.25, 12.75, 15.75),
                    Block.box(0.25, 11, 0, 0.5, 12.75, 16),
                    Block.box(15.5, 3, 0, 16, 12.75, 16),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(13, 13, 2, 15.5, 13.25, 3.25),
                    Block.box(13, 12.75, 0, 15.5, 13, 11),
                    Block.box(13, 12.75, 11, 15.5, 13.25, 14),
                    Block.box(13, 12.75, 14, 15.5, 13.5, 16),
                    Block.box(13, 10.5, 15.75, 15.5, 12.75, 16),
                    Block.box(13, 10.5, 0, 15.5, 12.75, 0.25),
                    Block.box(13, 3, 15.75, 15.5, 8, 16),
                    Block.box(13, 3, 0, 15.5, 8, 0.25),
                    Block.box(13, 8, 15.75, 15.5, 10.5, 16),
                    Block.box(13, 8, 0, 15.5, 10.5, 0.25),
                    Block.box(0.25, 6, 6.5, 6.75, 24, 7),
                    Block.box(7, 6, 6.5, 13.5, 24, 7)
            ),
            Stream.of(
                    Block.box(0.25, 3, 0.5, 15.75, 12.75, 2.5),
                    Block.box(2, 0, 0.5, 14, 3, 3),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(0, 3, 15.75, 16, 12.75, 16),
                    Block.box(6.75, 6, 15.5, 16, 11, 15.75),
                    Block.box(0, 6, 15.5, 0.25, 11, 15.75),
                    Block.box(6.75, 6, 2.75, 15.75, 11, 3),
                    Block.box(0, 3, 15.5, 16, 6, 15.75),
                    Block.box(0.25, 3, 2.75, 15.75, 6, 3),
                    Block.box(0.25, 11, 2.75, 15.75, 12.75, 3),
                    Block.box(0, 11, 15.5, 16, 12.75, 15.75),
                    Block.box(0, 3, 0, 16, 12.75, 0.5),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(2, 13, 0.5, 3.25, 13.25, 3),
                    Block.box(0, 12.75, 0.5, 11, 13, 3),
                    Block.box(11, 12.75, 0.5, 14, 13.25, 3),
                    Block.box(14, 12.75, 0.5, 16, 13.5, 3),
                    Block.box(15.75, 10.5, 0.5, 16, 12.75, 3),
                    Block.box(0, 10.5, 0.5, 0.25, 12.75, 3),
                    Block.box(15.75, 3, 0.5, 16, 8, 3),
                    Block.box(0, 3, 0.5, 0.25, 8, 3),
                    Block.box(15.75, 8, 0.5, 16, 10.5, 3),
                    Block.box(0, 8, 0.5, 0.25, 10.5, 3),
                    Block.box(6.5, 6, 9.25, 7, 24, 15.75),
                    Block.box(6.5, 6, 2.5, 7, 24, 9)
            ),
            Stream.of(
                    Block.box(0.25, 3, 13.5, 15.75, 12.75, 15.5),
                    Block.box(2, 0, 13, 14, 3, 15.5),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(0, 3, 0, 16, 12.75, 0.25),
                    Block.box(0, 6, 0.25, 9.25, 11, 0.5),
                    Block.box(15.75, 6, 0.25, 16, 11, 0.5),
                    Block.box(0.25, 6, 13, 9.25, 11, 13.25),
                    Block.box(0, 3, 0.25, 16, 6, 0.5),
                    Block.box(0.25, 3, 13, 15.75, 6, 13.25),
                    Block.box(0.25, 11, 13, 15.75, 12.75, 13.25),
                    Block.box(0, 11, 0.25, 16, 12.75, 0.5),
                    Block.box(0, 3, 15.5, 16, 12.75, 16),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(12.75, 13, 13, 14, 13.25, 15.5),
                    Block.box(5, 12.75, 13, 16, 13, 15.5),
                    Block.box(2, 12.75, 13, 5, 13.25, 15.5),
                    Block.box(0, 12.75, 13, 2, 13.5, 15.5),
                    Block.box(0, 10.5, 13, 0.25, 12.75, 15.5),
                    Block.box(15.75, 10.5, 13, 16, 12.75, 15.5),
                    Block.box(0, 3, 13, 0.25, 8, 15.5),
                    Block.box(15.75, 3, 13, 16, 8, 15.5),
                    Block.box(0, 8, 13, 0.25, 10.5, 15.5),
                    Block.box(15.75, 8, 13, 16, 10.5, 15.5),
                    Block.box(9, 6, 0.25, 9.5, 24, 6.75),
                    Block.box(9, 6, 7, 9.5, 24, 13.5)
            ));

    public static final HorizontalVoxelShapes OPENED_SHAPES = new HorizontalVoxelShapes(
            Stream.of(
                    Block.box(2.75, 6, 9.25, 3.25, 11, 15.75),
                    Block.box(15.25, 6, 9.25, 15.75, 11, 15.75),
                    Block.box(0.5, 3, 0.25, 2.5, 12.75, 15.75),
                    Block.box(0.5, 0, 2, 3, 3, 14),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.75, 3, 0, 16, 12.75, 16),
                    Block.box(15.5, 6, 0, 15.75, 11, 9.25),
                    Block.box(15.5, 6, 15.75, 15.75, 11, 16),
                    Block.box(2.75, 6, 0.25, 3, 11, 9.25),
                    Block.box(15.5, 3, 0, 15.75, 6, 16),
                    Block.box(2.75, 3, 0.25, 3, 6, 15.75),
                    Block.box(15.5, 11, 0, 15.75, 12.75, 16),
                    Block.box(2.75, 11, 0.25, 3, 12.75, 15.75),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(0, 3, 0, 0.5, 12.75, 16),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(0.5, 13, 12.75, 3, 13.25, 14),
                    Block.box(0.5, 12.75, 5, 3, 13, 16),
                    Block.box(0.5, 12.75, 2, 3, 13.25, 5),
                    Block.box(0.5, 12.75, 0, 3, 13.5, 2),
                    Block.box(0.5, 10.5, 0, 3, 12.75, 0.25),
                    Block.box(0.5, 10.5, 15.75, 3, 12.75, 16),
                    Block.box(0.5, 3, 0, 3, 8, 0.25),
                    Block.box(0.5, 3, 15.75, 3, 8, 16),
                    Block.box(0.5, 8, 0, 3, 10.5, 0.25),
                    Block.box(0.5, 8, 15.75, 3, 10.5, 16)
            ),
            Stream.of(
                    Block.box(12.75, 6, 0.25, 13.25, 11, 6.75),
                    Block.box(0.25, 6, 0.25, 0.75, 11, 6.75),
                    Block.box(13.5, 3, 0.25, 15.5, 12.75, 15.75),
                    Block.box(13, 0, 2, 15.5, 3, 14),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 3, 0, 0.25, 12.75, 16),
                    Block.box(0.25, 6, 6.75, 0.5, 11, 16),
                    Block.box(0.25, 6, 0, 0.5, 11, 0.25),
                    Block.box(13, 6, 6.75, 13.25, 11, 15.75),
                    Block.box(0.25, 3, 0, 0.5, 6, 16),
                    Block.box(13, 3, 0.25, 13.25, 6, 15.75),
                    Block.box(0.25, 11, 0, 0.5, 12.75, 16),
                    Block.box(13, 11, 0.25, 13.25, 12.75, 15.75),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(15.5, 3, 0, 16, 12.75, 16),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(13, 13, 2, 15.5, 13.25, 3.25),
                    Block.box(13, 12.75, 0, 15.5, 13, 11),
                    Block.box(13, 12.75, 11, 15.5, 13.25, 14),
                    Block.box(13, 12.75, 14, 15.5, 13.5, 16),
                    Block.box(13, 10.5, 15.75, 15.5, 12.75, 16),
                    Block.box(13, 10.5, 0, 15.5, 12.75, 0.25),
                    Block.box(13, 3, 15.75, 15.5, 8, 16),
                    Block.box(13, 3, 0, 15.5, 8, 0.25),
                    Block.box(13, 8, 15.75, 15.5, 10.5, 16),
                    Block.box(13, 8, 0, 15.5, 10.5, 0.25)
            ),
            Stream.of(
                    Block.box(0.25, 6, 2.75, 6.75, 11, 3.25),
                    Block.box(0.25, 6, 15.25, 6.75, 11, 15.75),
                    Block.box(0.25, 3, 0.5, 15.75, 12.75, 2.5),
                    Block.box(2, 0, 0.5, 14, 3, 3),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(0, 3, 15.75, 16, 12.75, 16),
                    Block.box(6.75, 6, 15.5, 16, 11, 15.75),
                    Block.box(0, 6, 15.5, 0.25, 11, 15.75),
                    Block.box(6.75, 6, 2.75, 15.75, 11, 3),
                    Block.box(0, 3, 15.5, 16, 6, 15.75),
                    Block.box(0.25, 3, 2.75, 15.75, 6, 3),
                    Block.box(0, 11, 15.5, 16, 12.75, 15.75),
                    Block.box(0.25, 11, 2.75, 15.75, 12.75, 3),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(0, 3, 0, 16, 12.75, 0.5),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(2, 13, 0.5, 3.25, 13.25, 3),
                    Block.box(0, 12.75, 0.5, 11, 13, 3),
                    Block.box(11, 12.75, 0.5, 14, 13.25, 3),
                    Block.box(14, 12.75, 0.5, 16, 13.5, 3),
                    Block.box(15.75, 10.5, 0.5, 16, 12.75, 3),
                    Block.box(0, 10.5, 0.5, 0.25, 12.75, 3),
                    Block.box(15.75, 3, 0.5, 16, 8, 3),
                    Block.box(0, 3, 0.5, 0.25, 8, 3),
                    Block.box(15.75, 8, 0.5, 16, 10.5, 3),
                    Block.box(0, 8, 0.5, 0.25, 10.5, 3)
            ),
            Stream.of(
                    Block.box(9.25, 6, 12.75, 15.75, 11, 13.25),
                    Block.box(9.25, 6, 0.25, 15.75, 11, 0.75),
                    Block.box(0.25, 3, 13.5, 15.75, 12.75, 15.5),
                    Block.box(2, 0, 13, 14, 3, 15.5),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(0, 3, 0, 16, 12.75, 0.25),
                    Block.box(0, 6, 0.25, 9.25, 11, 0.5),
                    Block.box(15.75, 6, 0.25, 16, 11, 0.5),
                    Block.box(0.25, 6, 13, 9.25, 11, 13.25),
                    Block.box(0, 3, 0.25, 16, 6, 0.5),
                    Block.box(0.25, 3, 13, 15.75, 6, 13.25),
                    Block.box(0, 11, 0.25, 16, 12.75, 0.5),
                    Block.box(0.25, 11, 13, 15.75, 12.75, 13.25),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(0, 3, 15.5, 16, 12.75, 16),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(12.75, 13, 13, 14, 13.25, 15.5),
                    Block.box(5, 12.75, 13, 16, 13, 15.5),
                    Block.box(2, 12.75, 13, 5, 13.25, 15.5),
                    Block.box(0, 12.75, 13, 2, 13.5, 15.5),
                    Block.box(0, 10.5, 13, 0.25, 12.75, 15.5),
                    Block.box(15.75, 10.5, 13, 16, 12.75, 15.5),
                    Block.box(0, 3, 13, 0.25, 8, 15.5),
                    Block.box(15.75, 3, 13, 16, 8, 15.5),
                    Block.box(0, 8, 13, 0.25, 10.5, 15.5),
                    Block.box(15.75, 8, 13, 16, 10.5, 15.5)
            ));

    public static final HorizontalVoxelShapes COLLISION_UNOPENED_SHAPES = new HorizontalVoxelShapes(
            Stream.of(
                    Block.box(0.5, 3, 0.25, 2.5, 12.75, 15.75),
                    Block.box(0.5, 0, 2, 3, 3, 14),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.75, 3, 0, 16, 12.75, 16),
                    Block.box(15.5, 6, 0, 15.75, 11, 9.25),
                    Block.box(15.5, 6, 15.75, 15.75, 11, 16),
                    Block.box(2.75, 6, 0.25, 3, 11, 9.25),
                    Block.box(15.5, 3, 0, 15.75, 6, 16),
                    Block.box(2.75, 3, 0.25, 3, 6, 15.75),
                    Block.box(2.75, 11, 0.25, 3, 12.75, 15.75),
                    Block.box(15.5, 11, 0, 15.75, 12.75, 16),
                    Block.box(0, 3, 0, 0.5, 12.75, 16),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(0.5, 13, 12.75, 3, 13.25, 14),
                    Block.box(0.5, 12.75, 5, 3, 13, 16),
                    Block.box(0.5, 12.75, 2, 3, 13.25, 5),
                    Block.box(0.5, 12.75, 0, 3, 13.5, 2),
                    Block.box(0.5, 10.5, 0, 3, 12.75, 0.25),
                    Block.box(0.5, 10.5, 15.75, 3, 12.75, 16),
                    Block.box(0.5, 3, 0, 3, 8, 0.25),
                    Block.box(0.5, 3, 15.75, 3, 8, 16),
                    Block.box(0.5, 8, 0, 3, 10.5, 0.25),
                    Block.box(0.5, 8, 15.75, 3, 10.5, 16),
                    Block.box(9.25, 6, 9, 15.75, 24, 9.5),
                    Block.box(2.5, 6, 9, 9, 24, 9.5)
            ),
            Stream.of(
                    Block.box(13.5, 3, 0.25, 15.5, 12.75, 15.75),
                    Block.box(13, 0, 2, 15.5, 3, 14),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 3, 0, 0.25, 12.75, 16),
                    Block.box(0.25, 6, 6.75, 0.5, 11, 16),
                    Block.box(0.25, 6, 0, 0.5, 11, 0.25),
                    Block.box(13, 6, 6.75, 13.25, 11, 15.75),
                    Block.box(0.25, 3, 0, 0.5, 6, 16),
                    Block.box(13, 3, 0.25, 13.25, 6, 15.75),
                    Block.box(13, 11, 0.25, 13.25, 12.75, 15.75),
                    Block.box(0.25, 11, 0, 0.5, 12.75, 16),
                    Block.box(15.5, 3, 0, 16, 12.75, 16),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(13, 13, 2, 15.5, 13.25, 3.25),
                    Block.box(13, 12.75, 0, 15.5, 13, 11),
                    Block.box(13, 12.75, 11, 15.5, 13.25, 14),
                    Block.box(13, 12.75, 14, 15.5, 13.5, 16),
                    Block.box(13, 10.5, 15.75, 15.5, 12.75, 16),
                    Block.box(13, 10.5, 0, 15.5, 12.75, 0.25),
                    Block.box(13, 3, 15.75, 15.5, 8, 16),
                    Block.box(13, 3, 0, 15.5, 8, 0.25),
                    Block.box(13, 8, 15.75, 15.5, 10.5, 16),
                    Block.box(13, 8, 0, 15.5, 10.5, 0.25),
                    Block.box(0.25, 6, 6.5, 6.75, 24, 7),
                    Block.box(7, 6, 6.5, 13.5, 24, 7)
            ),
            Stream.of(
                    Block.box(0.25, 3, 0.5, 15.75, 12.75, 2.5),
                    Block.box(2, 0, 0.5, 14, 3, 3),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(0, 3, 15.75, 16, 12.75, 16),
                    Block.box(6.75, 6, 15.5, 16, 11, 15.75),
                    Block.box(0, 6, 15.5, 0.25, 11, 15.75),
                    Block.box(6.75, 6, 2.75, 15.75, 11, 3),
                    Block.box(0, 3, 15.5, 16, 6, 15.75),
                    Block.box(0.25, 3, 2.75, 15.75, 6, 3),
                    Block.box(0.25, 11, 2.75, 15.75, 12.75, 3),
                    Block.box(0, 11, 15.5, 16, 12.75, 15.75),
                    Block.box(0, 3, 0, 16, 12.75, 0.5),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(2, 13, 0.5, 3.25, 13.25, 3),
                    Block.box(0, 12.75, 0.5, 11, 13, 3),
                    Block.box(11, 12.75, 0.5, 14, 13.25, 3),
                    Block.box(14, 12.75, 0.5, 16, 13.5, 3),
                    Block.box(15.75, 10.5, 0.5, 16, 12.75, 3),
                    Block.box(0, 10.5, 0.5, 0.25, 12.75, 3),
                    Block.box(15.75, 3, 0.5, 16, 8, 3),
                    Block.box(0, 3, 0.5, 0.25, 8, 3),
                    Block.box(15.75, 8, 0.5, 16, 10.5, 3),
                    Block.box(0, 8, 0.5, 0.25, 10.5, 3),
                    Block.box(6.5, 6, 9.25, 7, 24, 15.75),
                    Block.box(6.5, 6, 2.5, 7, 24, 9)
            ),
            Stream.of(
                    Block.box(0.25, 3, 13.5, 15.75, 12.75, 15.5),
                    Block.box(2, 0, 13, 14, 3, 15.5),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(0, 3, 0, 16, 12.75, 0.25),
                    Block.box(0, 6, 0.25, 9.25, 11, 0.5),
                    Block.box(15.75, 6, 0.25, 16, 11, 0.5),
                    Block.box(0.25, 6, 13, 9.25, 11, 13.25),
                    Block.box(0, 3, 0.25, 16, 6, 0.5),
                    Block.box(0.25, 3, 13, 15.75, 6, 13.25),
                    Block.box(0.25, 11, 13, 15.75, 12.75, 13.25),
                    Block.box(0, 11, 0.25, 16, 12.75, 0.5),
                    Block.box(0, 3, 15.5, 16, 12.75, 16),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(12.75, 13, 13, 14, 13.25, 15.5),
                    Block.box(5, 12.75, 13, 16, 13, 15.5),
                    Block.box(2, 12.75, 13, 5, 13.25, 15.5),
                    Block.box(0, 12.75, 13, 2, 13.5, 15.5),
                    Block.box(0, 10.5, 13, 0.25, 12.75, 15.5),
                    Block.box(15.75, 10.5, 13, 16, 12.75, 15.5),
                    Block.box(0, 3, 13, 0.25, 8, 15.5),
                    Block.box(15.75, 3, 13, 16, 8, 15.5),
                    Block.box(0, 8, 13, 0.25, 10.5, 15.5),
                    Block.box(15.75, 8, 13, 16, 10.5, 15.5),
                    Block.box(9, 6, 0.25, 9.5, 24, 6.75),
                    Block.box(9, 6, 7, 9.5, 24, 13.5)
            ));

    public static final HorizontalVoxelShapes COLLISION_OPENED_SHAPES = new HorizontalVoxelShapes(
            Stream.of(
                    Block.box(2.75, 6, 9.25, 3.25, 11, 15.75),
                    Block.box(15.25, 6, 9.25, 15.75, 11, 15.75),
                    Block.box(0.5, 3, 0.25, 2.5, 12.75, 15.75),
                    Block.box(0.5, 0, 2, 3, 3, 14),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.75, 3, 0, 16, 12.75, 16),
                    Block.box(15.5, 6, 0, 15.75, 11, 9.25),
                    Block.box(15.5, 6, 15.75, 15.75, 11, 16),
                    Block.box(2.75, 6, 0.25, 3, 11, 9.25),
                    Block.box(15.5, 3, 0, 15.75, 6, 16),
                    Block.box(2.75, 3, 0.25, 3, 6, 15.75),
                    Block.box(15.5, 11, 0, 15.75, 12.75, 16),
                    Block.box(2.75, 11, 0.25, 3, 12.75, 15.75),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(0, 3, 0, 0.5, 12.75, 16),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(0.5, 13, 12.75, 3, 13.25, 14),
                    Block.box(0.5, 12.75, 5, 3, 13, 16),
                    Block.box(0.5, 12.75, 2, 3, 13.25, 5),
                    Block.box(0.5, 12.75, 0, 3, 13.5, 2),
                    Block.box(0.5, 10.5, 0, 3, 12.75, 0.25),
                    Block.box(0.5, 10.5, 15.75, 3, 12.75, 16),
                    Block.box(0.5, 3, 0, 3, 8, 0.25),
                    Block.box(0.5, 3, 15.75, 3, 8, 16),
                    Block.box(0.5, 8, 0, 3, 10.5, 0.25),
                    Block.box(0.5, 8, 15.75, 3, 10.5, 16)
            ),
            Stream.of(
                    Block.box(12.75, 6, 0.25, 13.25, 11, 6.75),
                    Block.box(0.25, 6, 0.25, 0.75, 11, 6.75),
                    Block.box(13.5, 3, 0.25, 15.5, 12.75, 15.75),
                    Block.box(13, 0, 2, 15.5, 3, 14),
                    Block.box(0, 12.75, 0, 0.5, 24, 16),
                    Block.box(0, 3, 0, 0.25, 12.75, 16),
                    Block.box(0.25, 6, 6.75, 0.5, 11, 16),
                    Block.box(0.25, 6, 0, 0.5, 11, 0.25),
                    Block.box(13, 6, 6.75, 13.25, 11, 15.75),
                    Block.box(0.25, 3, 0, 0.5, 6, 16),
                    Block.box(13, 3, 0.25, 13.25, 6, 15.75),
                    Block.box(0.25, 11, 0, 0.5, 12.75, 16),
                    Block.box(13, 11, 0.25, 13.25, 12.75, 15.75),
                    Block.box(0, 0, 2, 0.5, 3, 14),
                    Block.box(15.5, 3, 0, 16, 12.75, 16),
                    Block.box(15.5, 12.75, 0, 16, 24, 16),
                    Block.box(15.5, 0, 2, 16, 3, 14),
                    Block.box(13, 13, 2, 15.5, 13.25, 3.25),
                    Block.box(13, 12.75, 0, 15.5, 13, 11),
                    Block.box(13, 12.75, 11, 15.5, 13.25, 14),
                    Block.box(13, 12.75, 14, 15.5, 13.5, 16),
                    Block.box(13, 10.5, 15.75, 15.5, 12.75, 16),
                    Block.box(13, 10.5, 0, 15.5, 12.75, 0.25),
                    Block.box(13, 3, 15.75, 15.5, 8, 16),
                    Block.box(13, 3, 0, 15.5, 8, 0.25),
                    Block.box(13, 8, 15.75, 15.5, 10.5, 16),
                    Block.box(13, 8, 0, 15.5, 10.5, 0.25)
            ),
            Stream.of(
                    Block.box(0.25, 6, 2.75, 6.75, 11, 3.25),
                    Block.box(0.25, 6, 15.25, 6.75, 11, 15.75),
                    Block.box(0.25, 3, 0.5, 15.75, 12.75, 2.5),
                    Block.box(2, 0, 0.5, 14, 3, 3),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(0, 3, 15.75, 16, 12.75, 16),
                    Block.box(6.75, 6, 15.5, 16, 11, 15.75),
                    Block.box(0, 6, 15.5, 0.25, 11, 15.75),
                    Block.box(6.75, 6, 2.75, 15.75, 11, 3),
                    Block.box(0, 3, 15.5, 16, 6, 15.75),
                    Block.box(0.25, 3, 2.75, 15.75, 6, 3),
                    Block.box(0, 11, 15.5, 16, 12.75, 15.75),
                    Block.box(0.25, 11, 2.75, 15.75, 12.75, 3),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(0, 3, 0, 16, 12.75, 0.5),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(2, 13, 0.5, 3.25, 13.25, 3),
                    Block.box(0, 12.75, 0.5, 11, 13, 3),
                    Block.box(11, 12.75, 0.5, 14, 13.25, 3),
                    Block.box(14, 12.75, 0.5, 16, 13.5, 3),
                    Block.box(15.75, 10.5, 0.5, 16, 12.75, 3),
                    Block.box(0, 10.5, 0.5, 0.25, 12.75, 3),
                    Block.box(15.75, 3, 0.5, 16, 8, 3),
                    Block.box(0, 3, 0.5, 0.25, 8, 3),
                    Block.box(15.75, 8, 0.5, 16, 10.5, 3),
                    Block.box(0, 8, 0.5, 0.25, 10.5, 3)
            ),
            Stream.of(
                    Block.box(9.25, 6, 12.75, 15.75, 11, 13.25),
                    Block.box(9.25, 6, 0.25, 15.75, 11, 0.75),
                    Block.box(0.25, 3, 13.5, 15.75, 12.75, 15.5),
                    Block.box(2, 0, 13, 14, 3, 15.5),
                    Block.box(0, 12.75, 0, 16, 24, 0.5),
                    Block.box(0, 3, 0, 16, 12.75, 0.25),
                    Block.box(0, 6, 0.25, 9.25, 11, 0.5),
                    Block.box(15.75, 6, 0.25, 16, 11, 0.5),
                    Block.box(0.25, 6, 13, 9.25, 11, 13.25),
                    Block.box(0, 3, 0.25, 16, 6, 0.5),
                    Block.box(0.25, 3, 13, 15.75, 6, 13.25),
                    Block.box(0, 11, 0.25, 16, 12.75, 0.5),
                    Block.box(0.25, 11, 13, 15.75, 12.75, 13.25),
                    Block.box(2, 0, 0, 14, 3, 0.5),
                    Block.box(0, 3, 15.5, 16, 12.75, 16),
                    Block.box(0, 12.75, 15.5, 16, 24, 16),
                    Block.box(2, 0, 15.5, 14, 3, 16),
                    Block.box(12.75, 13, 13, 14, 13.25, 15.5),
                    Block.box(5, 12.75, 13, 16, 13, 15.5),
                    Block.box(2, 12.75, 13, 5, 13.25, 15.5),
                    Block.box(0, 12.75, 13, 2, 13.5, 15.5),
                    Block.box(0, 10.5, 13, 0.25, 12.75, 15.5),
                    Block.box(15.75, 10.5, 13, 16, 12.75, 15.5),
                    Block.box(0, 3, 13, 0.25, 8, 15.5),
                    Block.box(15.75, 3, 13, 16, 8, 15.5),
                    Block.box(0, 8, 13, 0.25, 10.5, 15.5),
                    Block.box(15.75, 8, 13, 16, 10.5, 15.5)
            ));


    public TicketGateBlock() {
        // upstream: Material.IRON, hardness 5 / resistance 6, METAL sound, iron pickaxe (harvest level 2), requires tool
        // (tool: data tags minecraft:mineable/pickaxe + minecraft:needs_iron_tool)
        super(Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0f, 6.0f)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops());
        this.registerDefaultState(this.defaultBlockState().setValue(OPEN, false));
    }

    @Override
    public InteractionResult use(BlockState state, Level worldIn, BlockPos pos, Player player, InteractionHand handIn, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(handIn);
        BlockEntity te = worldIn.getBlockEntity(pos);
        if (!worldIn.isClientSide && te instanceof TicketGateTileEntity) {
            TicketGateTileEntity TGte = (TicketGateTileEntity) te;
            if (!TGte.checkStation())
                TGte.setStationPos(null);
            if (stack.getItem() instanceof StationTunerItem) {
                if (!stack.hasTag()) {
                    player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.SUCCESS;
                }
                CompoundTag nbt = stack.getTag();
                if (UtilCastMagic.castItem(StationTunerItem.class, stack.getItem()).getStation(nbt, worldIn).isPresent() && nbt.contains(UtilStationConverter.POSITION)) {
                    TGte.setStationPos(UtilStationConverter.toBlockPos(nbt, UtilStationConverter.POSITION));
                    TGte.setChanged();
                    player.displayClientMessage(Component.translatable("eki_lib.message.station_bind")
                            .append(Component.literal(TGte.getStation().getName()).withStyle(ChatFormatting.BOLD))
                            .withStyle(ChatFormatting.GREEN), true);
                } else {
                    player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.SUCCESS;
            } else if (!state.getValue(OPEN) && stack.getItem() instanceof TicketItem) {
                TicketItem ticket = (TicketItem) stack.getItem();
                if (!stack.hasTag()) {
                    player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.PASS;
                }
                if (stack.getTag().contains("value")) {
                    if (hit.getDirection() == Direction.UP || hit.getDirection() == state.getValue(FACING)) {
                        CompoundTag nbt = stack.getTag();
                        if (nbt.contains("startPos")) {
                            BlockPos fromPos = UtilStationConverter.toBlockPos(nbt.getIntArray("startPos"));
                            double requiredPrice = UtilDistanceHelper.calculatePrice(
                                    fromPos, TGte.hasStationPos() ? TGte.getStationPos() : pos);
                            double value = nbt.getDouble("value");
                            if (value >= requiredPrice) {
                                switch (ticket.getType()) {
                                    case 2:
                                        stack.getTag().putDouble("value", nbt.getDouble("value") - requiredPrice);
                                        stack.getTag().remove("startPos");
                                        open(player, worldIn, pos, state);
                                        break;
                                    case 1:
                                        stack.shrink(1);
                                    default:
                                        open(player, worldIn, pos, state);
                                }
                                Component
                                        subtext = Component.translatable("eki_lib.message.unknown_station").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                                        from = nbt.contains("fromStation") ? Component.literal(nbt.getString("fromStation")).withStyle(ChatFormatting.BOLD) : Component.translatable("eki_lib.message.unknown_station").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);
                                if (TGte.hasStationPos())
                                    player.displayClientMessage(Component.translatable("eki_lib.message.exit", Component.literal(TGte.getStation().getName()).withStyle(ChatFormatting.BOLD), from).withStyle(ChatFormatting.GREEN), true);
                                else
                                    player.displayClientMessage(Component.translatable("eki_lib.message.exit", subtext, from).withStyle(ChatFormatting.GREEN), true);
                                open(player, worldIn, pos, state);
                            } else {
                                player.displayClientMessage(Component.translatable("eki_lib.message.balance_shortage", requiredPrice, value), true);
                            }
                        } else {
                            nbt.putIntArray("startPos", UtilStationConverter.toIntegerArray(TGte.hasStationPos() ? TGte.getStationPos() : pos));
                            if (TGte.hasStationPos())
                                nbt.putString("fromStation", EkiLibApi.getStationByPosition(TGte.getStationPos(), UtilDimensionHelper.getDimension(worldIn)).orElse(Station.DUMMY).getName());
                            if (ticket.getType() == 2) {
                                stack.setTag(nbt);
                            } else {
                                ItemStack cutTicket = new ItemStack(RegistryHandler.CUT_TICKET, 1);
                                cutTicket.setTag(nbt);
                                player.setItemInHand(handIn, cutTicket);
                            }
                            open(player, worldIn, pos, state);
                        }
                        return InteractionResult.SUCCESS;
                    }
                } else {
                    player.displayClientMessage(Component.translatable("eki_lib.message.invalid_item").withStyle(ChatFormatting.RED), true);
                }
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void tick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource rand) {
        if (state.getValue(OPEN)) {
            worldIn.setBlockAndUpdate(pos, state.setValue(OPEN, false));
            worldIn.updateNeighborsAt(pos, this);
            worldIn.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1F, 1F);
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return state.getValue(OPEN) ? COLLISION_OPENED_SHAPES.getByDirection(state.getValue(FACING)) : COLLISION_UNOPENED_SHAPES.getByDirection(state.getValue(FACING));
    }

    // upstream: getRenderShape (MCP) = getOcclusionShape
    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return state.getValue(OPEN) ? OPENED_SHAPES.getByDirection(state.getValue(FACING)) : UNOPENED_SHAPES.getByDirection(state.getValue(FACING));
    }

    // upstream: getRayTraceShape (MCP) = getInteractionShape
    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter reader, BlockPos pos) {
        return state.getValue(OPEN) ? OPENED_SHAPES.getByDirection(state.getValue(FACING)) : UNOPENED_SHAPES.getByDirection(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TicketGateTileEntity(pos, state);
    }

    @Override
    public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock())
            super.onRemove(state, worldIn, pos, newState, isMoving);
    }

    public void open(Player playerIn, Level worldIn, BlockPos pos, BlockState state) {
        worldIn.setBlockAndUpdate(pos, state.setValue(OPEN, true));
        worldIn.scheduleTick(pos, this, 5 * 20);
        worldIn.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1, 1);
    }
}
