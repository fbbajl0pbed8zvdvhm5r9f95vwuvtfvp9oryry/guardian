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
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private static final int CELL_BORDER = FastColor.ARGB32.color(255, 0, 155, 155);
    private static final int YELLOW = FastColor.ARGB32.color(255, 255, 255, 0);

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        double g = (double)this.minecraft.level.getMinBuildHeight() - e;
        double h = (double)this.minecraft.level.getMaxBuildHeight() - e;
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        ChunkPos chunkPos = entity.chunkPosition();
        double i = (double)chunkPos.getMinBlockX() - d;
        double j = (double)chunkPos.getMinBlockZ() - f;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        int v;
        int u;
        for(v = -16; v <= 32; v += 16) {
            for(u = -16; u <= 32; u += 16) {
                bufferBuilder.vertex(i + (double)v, g, j + (double)u).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + (double)v, g, j + (double)u).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + (double)v, h, j + (double)u).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + (double)v, h, j + (double)u).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for(v = 2; v < 16; v += 2) {
            u = v % 4 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(i + (double)v, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + (double)v, g, j).color(u).endVertex();
            bufferBuilder.vertex(i + (double)v, h, j).color(u).endVertex();
            bufferBuilder.vertex(i + (double)v, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + (double)v, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + (double)v, g, j + 16.0).color(u).endVertex();
            bufferBuilder.vertex(i + (double)v, h, j + 16.0).color(u).endVertex();
            bufferBuilder.vertex(i + (double)v, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for(v = 2; v < 16; v += 2) {
            u = v % 4 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(i, g, j + (double)v).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, g, j + (double)v).color(u).endVertex();
            bufferBuilder.vertex(i, h, j + (double)v).color(u).endVertex();
            bufferBuilder.vertex(i, h, j + (double)v).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + (double)v).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + (double)v).color(u).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + (double)v).color(u).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + (double)v).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        double w;
        for(v = this.minecraft.level.getMinBuildHeight(); v <= this.minecraft.level.getMaxBuildHeight(); v += 2) {
            w = (double)v - e;
            int s = v % 8 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(i, w, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, w, j).color(s).endVertex();
            bufferBuilder.vertex(i, w, j + 16.0).color(s).endVertex();
            bufferBuilder.vertex(i + 16.0, w, j + 16.0).color(s).endVertex();
            bufferBuilder.vertex(i + 16.0, w, j).color(s).endVertex();
            bufferBuilder.vertex(i, w, j).color(s).endVertex();
            bufferBuilder.vertex(i, w, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for(v = 0; v <= 16; v += 16) {
            for(u = 0; u <= 16; u += 16) {
                bufferBuilder.vertex(i + (double)v, g, j + (double)u).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + (double)v, g, j + (double)u).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + (double)v, h, j + (double)u).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + (double)v, h, j + (double)u).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for(v = this.minecraft.level.getMinBuildHeight(); v <= this.minecraft.level.getMaxBuildHeight(); v += 16) {
            w = (double)v - e;
            bufferBuilder.vertex(i, w, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, w, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, w, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, w, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, w, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, w, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, w, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
    }
}

