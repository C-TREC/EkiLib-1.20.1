package com.chaos.eki_lib.gui.screen;

import com.chaos.eki_lib.EkiLib;
import com.chaos.eki_lib.client.EkiLibClientNetwork;
import com.chaos.eki_lib.gui.container.TicketVendorContainer;
import com.chaos.eki_lib.tileentity.TicketVendorTileEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.regex.Pattern;

public class TicketVendorScreen extends AbstractContainerScreen<TicketVendorContainer> {
    private static final ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation(EkiLib.MODID, "textures/gui/container/ticket_vendor.png");
    private static final Pattern regex = Pattern.compile("\\d*");
    private final TicketVendorTileEntity TVte;
    private EditBox priceInputTextField;
    private Button clearButton;
    private Button confirmedButton;

    public TicketVendorScreen(TicketVendorContainer screenContainer, Inventory inv, Component titleIn) {
        super(screenContainer, inv, titleIn);
        this.TVte = screenContainer.getVendor();
        this.leftPos = 0;
        this.topPos = 0;
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void init() {
        super.init();
        this.clearButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("eki_lib.screen.clear"),
                        v -> this.priceInputTextField.setValue(""))
                .bounds(this.leftPos + 18, this.topPos + 47, 50, 20).build());
        this.confirmedButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("eki_lib.screen.confirmed"),
                        v -> {
                            double value = Double.parseDouble(this.priceInputTextField.getValue().isEmpty() ? "0" : this.priceInputTextField.getValue());
                            EkiLibClientNetwork.sendVendorSpawnTicket(this.TVte.getBlockPos(), 0, value);
                        })
                .bounds(this.leftPos + 85, this.topPos + 47, 50, 20).build());
        this.priceInputTextField = new EditBox(this.font,
                this.leftPos + 18,
                this.topPos + 32,
                117,
                13,
                Component.literal(""));
        this.priceInputTextField.setResponder(s -> this.confirmedButton.active = !s.isEmpty());
        this.priceInputTextField.setFilter(s -> regex.matcher(s).matches());
        this.addRenderableWidget(this.priceInputTextField);
        this.confirmedButton.active = !this.priceInputTextField.getValue().isEmpty();
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTicks) {
        this.renderBackground(g); // 1.20.1: not part of Screen#render (as upstream)
        super.render(g, mouseX, mouseY, partialTicks);
        this.renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTicks, final int mouseX, final int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        g.blit(BACKGROUND_TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
