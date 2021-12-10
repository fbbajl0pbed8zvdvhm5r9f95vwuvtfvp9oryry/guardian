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
            int l = k % 4 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(f + k, d, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + k, d, g).color(l).endVertex();
            bufferBuilder.vertex(f + k, e, g).color(l).endVertex();
            bufferBuilder.vertex(f + k, e, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + k, d, g + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + k, d, g + 16.0).color(l).endVertex();
            bufferBuilder.vertex(f + k, e, g + 16.0).color(l).endVertex();
            bufferBuilder.vertex(f + k, e, g + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(f, d, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f, d, g + m).color(n).endVertex();
            bufferBuilder.vertex(f, e, g + m).color(n).endVertex();
            bufferBuilder.vertex(f, e, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, d, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, d, g + m).color(n).endVertex();
            bufferBuilder.vertex(f + 16.0, e, g + m).color(n).endVertex();
            bufferBuilder.vertex(f + 16.0, e, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int o = this.minecraft.level.getMinBuildHeight(); o <= this.minecraft.level.getMaxBuildHeight(); o += 2) {
            double h = o - camY;
            int p = o % 8 == 0 ? CELL_BORDER : YELLOW;
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f, h, g).color(p).endVertex();
            bufferBuilder.vertex(f, h, g + 16.0).color(p).endVertex();
            bufferBuilder.vertex(f + 16.0, h, g + 16.0).color(p).endVertex();
            bufferBuilder.vertex(f + 16.0, h, g).color(p).endVertex();
            bufferBuilder.vertex(f, h, g).color(p).endVertex();
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for (int q = 0; q <= 16; q += 16) {
            for (int r = 0; r <= 16; r += 16) {
                bufferBuilder.vertex(f + q, d, g + r).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(f + q, d, g + r).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(f + q, e, g + r).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(f + q, e, g + r).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int s = this.minecraft.level.getMinBuildHeight(); s <= this.minecraft.level.getMaxBuildHeight(); s += 16) {
            double t = s - camY;
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, t, g + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, t, g + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f + 16.0, t, g).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
    }
}

