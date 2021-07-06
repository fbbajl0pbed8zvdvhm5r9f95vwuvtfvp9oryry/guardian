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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        double d = this.minecraft.level.getMinBuildHeight() - camY;
        double e = this.minecraft.level.getMaxBuildHeight() - camY;
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        ChunkPos chunkPos = entity.chunkPosition();
        double f = chunkPos.getMinBlockX() - camX;
        double g = chunkPos.getMinBlockZ() - camZ;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int i = -16; i <= 32; i += 16) {
            for (int j = -16; j <= 32; j += 16) {
                bufferBuilder.vertex(f + i, d, g + j).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                bufferBuilder.vertex(f + i, d, g + j).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(f + i, e, g + j).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(f + i, e, g + j).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for (int k = 2; k < 16; k += 2) {
            bufferBuilder.vertex(f + k, d, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + k, d, g).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + k, e, g).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + k, e, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + k, d, g + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + k, d, g + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + k, e, g + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + k, e, g + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int l = 2; l < 16; l += 2) {
            bufferBuilder.vertex(f, d, g + l).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f, d, g + l).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, e, g + l).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, e, g + l).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, d, g + l).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, d, g + l).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, e, g + l).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, e, g + l).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int m = this.minecraft.level.getMinBuildHeight(); m <= this.minecraft.level.getMaxBuildHeight(); m += 2) {
            double h = m - camY;
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, h, g + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, h, g + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, h, g).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int n = 0; n <= 16; n += 16) {
            for (int o = 0; o <= 16; o += 16) {
                bufferBuilder.vertex(f + n, d, g + o).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(f + n, d, g + o).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(f + n, e, g + o).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(f + n, e, g + o).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int p = this.minecraft.level.getMinBuildHeight(); p <= this.minecraft.level.getMaxBuildHeight(); p += 16) {
            double q = p - camY;
            bufferBuilder.vertex(f, q, g).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f, q, g).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, q, g + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, q, g + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, q, g).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, q, g).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, q, g).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
    }
}

