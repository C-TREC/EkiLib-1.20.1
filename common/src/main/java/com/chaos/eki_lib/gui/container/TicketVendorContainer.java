package com.chaos.eki_lib.gui.container;

import com.chaos.eki_lib.data.Tags;
import com.chaos.eki_lib.tileentity.TicketVendorTileEntity;
import com.chaos.eki_lib.utils.handlers.ContainerHandler;
import com.chaos.eki_lib.utils.handlers.RegistryHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

public class TicketVendorContainer extends AbstractContainerMenu {
    private final TicketVendorSlot slot;
    private final TicketVendorTileEntity TVte;

    public TicketVendorContainer(final Container inventory, final int id, final TicketVendorTileEntity TVte) {
        super(ContainerHandler.TICKET_VENDOR_CONTAINER, id);
        this.TVte = TVte;
        this.slot = new TicketVendorSlot(TVte, 0, 140, 50);
        this.addSlot(this.slot);
        for (int l = 0; l < 3; ++l) {
            for (int j1 = 0; j1 < 9; ++j1) {
                this.addSlot(new Slot(inventory, j1 + l * 9 + 9, 8 + j1 * 18, 84 + l * 18));
            }
        }
        for (int i1 = 0; i1 < 9; ++i1) {
            this.addSlot(new Slot(inventory, i1, 8 + i1 * 18, 142));
        }
    }

    public TicketVendorContainer(final int ID, final Inventory inv, final FriendlyByteBuf buf) {
        this(inv, ID, getTicketVendorTileEntity(inv, buf));
    }

    public TicketVendorTileEntity getVendor() {
        return this.TVte;
    }

    private static TicketVendorTileEntity getTicketVendorTileEntity(final Inventory inv, final FriendlyByteBuf buf) {
        Objects.requireNonNull(inv, "PlayerInventory cannot be null");
        Objects.requireNonNull(buf, "PacketBuffer cannot be null");
        final BlockEntity te = inv.player.level().getBlockEntity(buf.readBlockPos());
        if (te instanceof TicketVendorTileEntity)
            return (TicketVendorTileEntity) te;
        throw new IllegalStateException("TileEntity is not correct at this moment. Required : " + TicketVendorTileEntity.class.getTypeName() + ", but GOT : " + (te == null ? "null" : te.getClass().getTypeName()));
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(itemstack1, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(itemstack1, itemstack);
            } else if (this.moveItemStackTo(itemstack1, 0, 1, false)) { //Forge Fix Shift Clicking in beacons with stacks larger then 1.
                return ItemStack.EMPTY;
            } else if (index >= 1 && index < 28) {
                if (!this.moveItemStackTo(itemstack1, 28, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 28 && index < 37) {
                if (!this.moveItemStackTo(itemstack1, 1, 28, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 1, 37, false)) {
                return ItemStack.EMPTY;
            }
            if (itemstack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(playerIn, itemstack1);
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player playerIn) {
        return stillValid(ContainerLevelAccess.NULL, playerIn, RegistryHandler.TICKET_VENDOR);
    }

    public class TicketVendorSlot extends Slot {
        public TicketVendorSlot(Container inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(Tags.ticketTag);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
