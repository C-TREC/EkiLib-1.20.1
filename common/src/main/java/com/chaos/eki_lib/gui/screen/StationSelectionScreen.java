package com.chaos.eki_lib.gui.screen;

import com.chaos.eki_lib.api.EkiLibApi;
import com.chaos.eki_lib.client.EkiLibClientNetwork;
import com.chaos.eki_lib.objects.items.StationTunerItem;
import com.chaos.eki_lib.station.data.Station;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class StationSelectionScreen extends BaseScreen {
    private Button bindButton;
    private StationSelectionScreen.List list;

    public StationSelectionScreen(Screen previous, ResourceLocation dimension, Player player) {
        super(Component.translatable("eki_lib.screen.station_selection"), previous, dimension, player);
    }

    @Override
    protected void init() {
        this.list = new StationSelectionScreen.List(this.minecraft);
        this.addRenderableWidget(this.list);
        this.addRenderableWidget(Button.builder(
                        Component.translatable("eki_lib.screen.create_modify"),
                        v -> {
                            if (this.list.getSelected() != null)
                                this.minecraft.setScreen(
                                        new ModifyStationScreen(
                                                this,
                                                this.dimension,
                                                this.player,
                                                this.list.getSelected().station));
                            else
                                this.minecraft.setScreen(
                                        new ModifyStationScreen(
                                                this,
                                                this.dimension,
                                                this.player
                                        )
                                );
                        })
                .bounds(this.width / 2 - 200, this.height - 50, 100, 20).build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("eki_lib.screen.remove"),
                        v -> {
                            if (this.list.getSelected() != null) {
                                // upstream: list.getListener() (the focused entry = the clicked one)
                                EkiLibApi.deleteStationsByPosition(this.list.getSelected().station);
                                EkiLibApi.markDirty();
                                this.minecraft.setScreen(this);
                            }
                        })
                .bounds(this.width / 2 - 50, this.height - 50, 100, 20).build());
        // upstream rendered this tooltip from the button's ITooltip while hovered; the held item can't change while
        // the screen is open, so it is built once here
        Component tooltip = Component.translatable("eki_lib.screen.bind.description");
        if (!(this.player.getMainHandItem().getItem() instanceof StationTunerItem))
            tooltip = tooltip.copy().append("\n").append(Component.translatable("eki_lib.screen.bind.warning")
                    .withStyle(ChatFormatting.RED));
        this.bindButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("eki_lib.screen.bind"),
                        v -> {
                            if (this.list.getSelected() == null)
                                return;
                            if (this.list.getSelected().station == null)
                                return;
                            EkiLibClientNetwork.sendBindTuner(this.list.getSelected().station);
                            Component msg = Component.translatable("eki_lib.screen.bind_accept");
                            this.player.displayClientMessage(msg, true);
                            this.onClose();
                        })
                .bounds(this.width / 2 + 100, this.height - 50, 100, 20)
                .tooltip(Tooltip.create(tooltip)).build());
        this.addRenderableWidget(Button.builder(
                        Component.literal("X"),
                        v -> {
                            this.minecraft.setScreen(this);
                            this.bindButton.active = false;
                        })
                .bounds(this.width - 60, 5, 20, 20).build());
        if (!(this.player.getMainHandItem().getItem() instanceof StationTunerItem))
            this.bindButton.active = false;
        super.init();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        super.render(g, mouseX, mouseY, partialTicks);
        g.drawCenteredString(this.font, this.title, this.width / 2, 16, 16777215);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    class List extends ObjectSelectionList<StationSelectionScreen.List.StationEntry> {
        public List(Minecraft mcIn) {
            // upstream (1.16): top 32, bottom height - 65 + 4
            super(mcIn, StationSelectionScreen.this.width, StationSelectionScreen.this.height, 32, StationSelectionScreen.this.height - 65 + 4, 18);
            for (Station station : EkiLibApi.getStationList(StationSelectionScreen.this.dimension)) {
                this.addEntry(new StationEntry(station));
            }
            if (this.getSelected() != null) {
                this.centerScrollOn(this.getSelected());
            }
        }

        @Override
        protected int getScrollbarPosition() {
            return super.getScrollbarPosition() + 20;
        }

        @Override
        public int getRowWidth() {
            return super.getRowWidth() + 50;
        }

        public class StationEntry extends ObjectSelectionList.Entry<StationSelectionScreen.List.StationEntry> {
            private final Station station;

            public StationEntry(Station station) {
                this.station = station;
            }

            @Override
            public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTicks) {
                String s = this.station.getName() + " - " + this.station.getFormattedPosition();
                g.drawString(StationSelectionScreen.this.font, s, StationSelectionScreen.List.this.width / 2 - StationSelectionScreen.this.font.width(s) / 2, top + 1, 16777215, true);
            }

            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button) {
                if (button == 0) {
                    StationSelectionScreen.this.bindButton.active = true;
                    this.select();
                    return true;
                } else {
                    return false;
                }
            }

            private void select() {
                StationSelectionScreen.List.this.setSelected(this);
            }

            @Override
            public Component getNarration() {
                return Component.literal(this.station.getName());
            }
        }
    }
}
