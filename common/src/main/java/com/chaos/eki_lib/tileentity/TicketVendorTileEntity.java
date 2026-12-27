package com.chaos.eki_lib.tileentity;

import com.chaos.eki_lib.api.EkiLibApi;
import com.chaos.eki_lib.gui.container.TicketVendorContainer;
import com.chaos.eki_lib.station.data.Station;
import com.chaos.eki_lib.utils.handlers.TileEntityHandler;
import com.chaos.eki_lib.utils.util.UtilDimensionHelper;
import com.chaos.eki_lib.utils.util.UtilStationConverter;
import dev.architectury.registry.menu.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Upstream: LockableLootTileEntity + Forge item handler capability (InvWrapper of itself). Vanilla hoppers, the Fabric
 * Transfer API and Forge's default container wrapper use the {@link net.minecraft.world.Container} directly, so the
 * capability is dropped. The menu is opened through Architectury's ExtendedMenuProvider (upstream: NetworkHooks.openGui
 * with the pos).
 */
public class TicketVendorTileEntity extends RandomizableContainerBlockEntity implements ExtendedMenuProvider {
    protected BlockPos stationPos;
    private NonNullList<ItemStack> vendorContent = NonNullList.withSize(1, ItemStack.EMPTY);

    public TicketVendorTileEntity(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
    }

    public TicketVendorTileEntity(BlockPos pos, BlockState state) {
        this(TileEntityHandler.TICKET_VENDOR, pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("eki_lib.container.ticket_vendor");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory player) {
        return new TicketVendorContainer(player, id, this);
    }

    @Override
    public void saveExtraData(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.worldPosition);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.vendorContent;
    }

    @Override
    public void setItems(NonNullList<ItemStack> itemsIn) {
        this.vendorContent = itemsIn;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    protected void saveAdditional(CompoundTag compound) {
        super.saveAdditional(compound);
        if (!this.trySaveLootTable(compound))
            ContainerHelper.saveAllItems(compound, this.vendorContent);
        if (hasStationPos())
            compound.putIntArray("stationPos", UtilStationConverter.toIntegerArray(this.stationPos));
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        this.vendorContent = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(nbt))
            ContainerHelper.loadAllItems(nbt, this.vendorContent);
        if (nbt.contains("stationPos"))
            this.stationPos = UtilStationConverter.toBlockPos(nbt, "stationPos");
        else
            this.stationPos = null;
    }

    public Station getStation() {
        return EkiLibApi.getStationByPosition(this.stationPos, UtilDimensionHelper.getDimension(this.level)).get();
    }

    public void setStationPos(@Nullable BlockPos stationPos) {
        this.stationPos = stationPos;
        this.setChanged();
        TileEntityHandler.syncToClients(this);
    }

    public boolean hasStationPos() {
        return this.stationPos != null;
    }

    public boolean checkStation() {
        if (hasStationPos())
            return EkiLibApi.hasStation(this.stationPos);
        return false;
    }

    public BlockPos getStationPos() {
        return this.stationPos;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }
}
