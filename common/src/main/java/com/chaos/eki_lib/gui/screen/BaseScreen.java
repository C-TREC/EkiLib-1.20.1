package com.chaos.eki_lib.gui.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class BaseScreen extends Screen {
    protected Screen previous;
    protected ResourceLocation dimension;
    protected final Player player;

    public BaseScreen(Component titleIn, Screen previous, ResourceLocation dimension, Player player) {
        super(titleIn);
        this.previous = previous;
        this.dimension = dimension;
        this.player = player;
    }
}
