package com.chaos.eki_lib.gui.widgets;

import com.chaos.eki_lib.station.data.Station;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

/** Unused upstream as well (kept for API parity). 1.20.1 list constructor: (mc, width, height, top, bottom, itemHeight). */
public class StationListWidget extends ObjectSelectionList<StationListWidget.Entry> {
    public StationListWidget(Minecraft mcIn, int widthIn, int heightIn, int topIn, int bottomIn, int slotHeightIn) {
        super(mcIn, widthIn, heightIn, topIn, bottomIn, slotHeightIn);
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        public Station station;

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTicks) {
        }

        @Override
        public Component getNarration() {
            return Component.empty();
        }
    }
}
