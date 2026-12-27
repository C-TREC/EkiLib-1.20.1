package com.chaos.eki_lib.tileentity.renderer;

import com.chaos.eki_lib.objects.blocks.base.HorizontalBaseBlock;
import com.chaos.eki_lib.tileentity.StationNameplateTileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import java.nio.charset.StandardCharsets;

public class StationNameplateTER implements BlockEntityRenderer<StationNameplateTileEntity> {
    private final Font font;

    public StationNameplateTER(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(StationNameplateTileEntity tileEntityIn, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn, int combinedLightIn, int combinedOverlayIn) {
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.5D, 0.5D, 0.5D);
        matrixStackIn.mulPose(Axis.YP.rotationDegrees(-tileEntityIn.getBlockState().getValue(HorizontalBaseBlock.FACING).toYRot()));
        matrixStackIn.translate(0.0D, -0.3125D, -0.42D);
        matrixStackIn.scale(0.010416667F, -0.010416667F, 0.010416667F);
        matrixStackIn.scale(2F, 3F, 2F);
        String s = toUnicode(tileEntityIn.checkStation() ? tileEntityIn.getStation().getName() : "");
        if (s.length() > 17) {
            matrixStackIn.scale(0.75F, 1.25F, 0.75F);
            matrixStackIn.translate(0D, 3.5D, 0D);
        }
        // upstream colour NativeImage.getCombined(1, 256, 256, 256) = 0x01000000 -> the font makes it opaque black
        font.drawInBatch(toUnicode(tileEntityIn.checkStation() ? tileEntityIn.getStation().getName() : ""), -(font.width(s) / 2), -20, 0x01000000, false, matrixStackIn.last().pose(), bufferIn, Font.DisplayMode.NORMAL, 0, combinedLightIn);
        matrixStackIn.popPose();
    }

    public String toUnicode(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
