package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.joml.Matrix4f;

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
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        float g = (float)(this.minecraft.level.getMinBuildHeight() - e);
        float h = (float)(this.minecraft.level.getMaxBuildHeight() - e);
        ChunkPos chunkPos = entity.chunkPosition();
        float i = (float)(chunkPos.getMinBlockX() - d);
        float j = (float)(chunkPos.getMinBlockZ() - f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.debugLineStrip(1.0));
        Matrix4f matrix4f = poseStack.last().pose();

        for (int k = -16; k <= 32; k += 16) {
            for (int l = -16; l <= 32; l += 16) {
                vertexConsumer.vertex(matrix4f, i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                vertexConsumer.vertex(matrix4f, i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                vertexConsumer.vertex(matrix4f, i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.vertex(matrix4f, i + m, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, g, j).color(n).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, h, j).color(n).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, g, j + 16.0F).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, g, j + 16.0F).color(n).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, h, j + 16.0F).color(n).endVertex();
            vertexConsumer.vertex(matrix4f, i + m, h, j + 16.0F).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int o = 2; o < 16; o += 2) {
            int p = o % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.vertex(matrix4f, i, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i, g, j + o).color(p).endVertex();
            vertexConsumer.vertex(matrix4f, i, h, j + o).color(p).endVertex();
            vertexConsumer.vertex(matrix4f, i, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, g, j + o).color(p).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, h, j + o).color(p).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int q = this.minecraft.level.getMinBuildHeight(); q <= this.minecraft.level.getMaxBuildHeight(); q += 2) {
            float r = (float)(q - e);
            int s = q % 8 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.vertex(matrix4f, i, r, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i, r, j).color(s).endVertex();
            vertexConsumer.vertex(matrix4f, i, r, j + 16.0F).color(s).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, r, j + 16.0F).color(s).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, r, j).color(s).endVertex();
            vertexConsumer.vertex(matrix4f, i, r, j).color(s).endVertex();
            vertexConsumer.vertex(matrix4f, i, r, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        vertexConsumer = multiBufferSource.getBuffer(RenderType.debugLineStrip(2.0));

        for (int t = 0; t <= 16; t += 16) {
            for (int u = 0; u <= 16; u += 16) {
                vertexConsumer.vertex(matrix4f, i + t, g, j + u).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, i + t, g, j + u).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                vertexConsumer.vertex(matrix4f, i + t, h, j + u).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                vertexConsumer.vertex(matrix4f, i + t, h, j + u).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int v = this.minecraft.level.getMinBuildHeight(); v <= this.minecraft.level.getMaxBuildHeight(); v += 16) {
            float w = (float)(v - e);
            vertexConsumer.vertex(matrix4f, i, w, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i, w, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i, w, j + 16.0F).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, w, j + 16.0F).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i + 16.0F, w, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i, w, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, i, w, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }
    }
}

