package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
        RenderSystem.enableDepthTest();
        RenderSystem.shadeModel(7425);
        RenderSystem.enableAlphaTest();
        RenderSystem.defaultAlphaFunc();
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        double g = this.minecraft.level.getMinBuildHeight() - e;
        double h = this.minecraft.level.getMaxBuildHeight() - e;
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        ChunkPos chunkPos = entity.chunkPosition();
        double i = chunkPos.getMinBlockX() - d;
        double j = chunkPos.getMinBlockZ() - f;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(VertexFormat.Mode.LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int k = -16; k <= 32; k += 16) {
            for (int l = -16; l <= 32; l += 16) {
                bufferBuilder.vertex(i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for (int m = 2; m < 16; m += 2) {
            bufferBuilder.vertex(i + m, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + m, g, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + m, h, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + m, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + m, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + m, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + m, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + m, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int n = 2; n < 16; n += 2) {
            bufferBuilder.vertex(i, g, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, g, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, h, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, h, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int o = this.minecraft.level.getMinBuildHeight(); o <= this.minecraft.level.getMaxBuildHeight(); o += 2) {
            double p = o - e;
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, p, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, p, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, p, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(VertexFormat.Mode.LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int q = 0; q <= 16; q += 16) {
            for (int r = 0; r <= 16; r += 16) {
                bufferBuilder.vertex(i + q, g, j + r).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + q, g, j + r).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + q, h, j + r).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + q, h, j + r).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int s = this.minecraft.level.getMinBuildHeight(); s <= this.minecraft.level.getMaxBuildHeight(); s += 16) {
            double t = s - e;
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, t, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        RenderSystem.shadeModel(7424);
    }
}

