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

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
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
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int k = -16; k <= 32; k += 16) {
            for (int l = -16; l <= 32; l += 16) {
                bufferBuilder.vertex(i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(i + m, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + m, g, j).color(n).endVertex();
            bufferBuilder.vertex(i + m, h, j).color(n).endVertex();
            bufferBuilder.vertex(i + m, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + m, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + m, g, j + 16.0).color(n).endVertex();
            bufferBuilder.vertex(i + m, h, j + 16.0).color(n).endVertex();
            bufferBuilder.vertex(i + m, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int o = 2; o < 16; o += 2) {
            int p = o % 4 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(i, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, g, j + o).color(p).endVertex();
            bufferBuilder.vertex(i, h, j + o).color(p).endVertex();
            bufferBuilder.vertex(i, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + o).color(p).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + o).color(p).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int q = this.minecraft.level.getMinBuildHeight(); q <= this.minecraft.level.getMaxBuildHeight(); q += 2) {
            double r = q - e;
            int s = q % 8 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(i, r, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, r, j).color(s).endVertex();
            bufferBuilder.vertex(i, r, j + 16.0).color(s).endVertex();
            bufferBuilder.vertex(i + 16.0, r, j + 16.0).color(s).endVertex();
            bufferBuilder.vertex(i + 16.0, r, j).color(s).endVertex();
            bufferBuilder.vertex(i, r, j).color(s).endVertex();
            bufferBuilder.vertex(i, r, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int t = 0; t <= 16; t += 16) {
            for (int u = 0; u <= 16; u += 16) {
                bufferBuilder.vertex(i + t, g, j + u).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + t, g, j + u).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + t, h, j + u).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + t, h, j + u).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int v = this.minecraft.level.getMinBuildHeight(); v <= this.minecraft.level.getMaxBuildHeight(); v += 16) {
            double w = v - e;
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

