package com.chaos.eki_lib.objects.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TicketItem extends BaseItem {
    protected final int type;

    public TicketItem(int type) {
        super(new Properties().durability(1));
        this.type = type;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        // upstream read stack.getTag() unguarded (a ticket without NBT, e.g. from the creative tab, crashed the tooltip)
        tooltip.add(Component.translatable(
                "eki_lib.tooltip.balance",
                stack.getTag() == null ? 0.0D : stack.getTag().getDouble("value")
        ).withStyle(ChatFormatting.GRAY));
    }

    public int getType() {
        return type;
    }
}
