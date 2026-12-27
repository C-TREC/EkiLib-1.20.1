package com.chaos.eki_lib.gui.screen;

import com.chaos.eki_lib.api.EkiLibApi;
import com.chaos.eki_lib.station.data.EnumStationLevel;
import com.chaos.eki_lib.station.data.Station;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public class ModifyStationScreen extends BaseScreen {
    private EditBox textFieldStationName;
    private Button buttonCreate;
    private EnumStationLevel stationLevel;
    private Optional<Station> station = Optional.empty();
    private BlockPos pos;

    public ModifyStationScreen(Screen previous, ResourceLocation dimension, Player player) {
        super(Component.translatable("eki_lib.screen.modify_station"), previous, dimension, player);
        this.stationLevel = EnumStationLevel.THRID;
        this.pos = player.blockPosition();
    }

    public ModifyStationScreen(Screen previous, ResourceLocation dimension, Player player, Station station) {
        this(previous, dimension, player);
        this.station = Optional.of(station);
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("eki_lib.screen.back"),
                v -> minecraft.setScreen(this.previous)).bounds(this.width / 2 - 110, this.height / 2 + 50, 100, 20).build());
        this.buttonCreate = this.addRenderableWidget(Button.builder(Component.translatable("eki_lib.screen.create_modify"),
                v -> {
                    Station station = new Station(this.textFieldStationName.getValue(), this.pos, this.stationLevel, this.dimension);
                    if (this.station.isPresent())
                        EkiLibApi.replaceStations(station);
                    else
                        EkiLibApi.addStations(station);
                    EkiLibApi.markDirty();
                    MutableComponent boldPart = Component.literal(this.textFieldStationName.getValue()).withStyle(ChatFormatting.BOLD);
                    this.player.displayClientMessage(Component.translatable("eki_lib.screen.create_accept").append(boldPart), true);
                    this.onClose();
                }).bounds(this.width / 2 + 10, this.height / 2 + 50, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("<"),
                v -> this.stationLevel = EnumStationLevel.values[(this.stationLevel.ordinal() - 1 < 0 ? EnumStationLevel.values.length - 1 : this.stationLevel.ordinal() - 1) % EnumStationLevel.values.length])
                .bounds(this.width / 2 + 110, this.height / 2 - 80, 20, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"),
                v -> this.stationLevel = EnumStationLevel.values[(this.stationLevel.ordinal() + 1) % EnumStationLevel.values.length])
                .bounds(this.width / 2 + 130, this.height / 2 - 80, 20, 20).build());
        super.init();
        this.textFieldStationName =
                new EditBox(
                        font, this.width / 2 - 100, this.height / 2 - 100, 200, 20, Component.literal(""));
        this.textFieldStationName.setResponder(this::buttonRespond);
        this.addRenderableWidget(this.textFieldStationName);
        this.station.ifPresent(sta -> {
            this.textFieldStationName.setValue(sta.getName());
            this.pos = sta.getPosition();
            this.stationLevel = sta.getLevel();
            this.dimension = sta.getDimension();
        });
        this.buttonRespond(this.textFieldStationName.getValue());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(g); // 1.20.1: not part of Screen#render (as upstream)
        super.render(g, mouseX, mouseY, partialTicks);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 130, 16777215);
        g.drawCenteredString(this.font, Component.translatable("eki_lib.station.name"), this.width / 2, this.height / 2 - 110, 16777215);
        g.drawString(this.font, Component.translatable("eki_lib.station.pos", pos.getX(), pos.getY(), pos.getZ()), this.width / 2 + 110, this.height / 2 - 110, 16777215);
        g.drawString(this.font, Component.translatable("eki_lib.station.level", EnumStationLevel.toTranslated(this.stationLevel)), this.width / 2 + 110, this.height / 2 - 90, 16777215);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void buttonRespond(String s) {
        this.buttonCreate.active = !this.textFieldStationName.getValue().isEmpty();
    }
}
