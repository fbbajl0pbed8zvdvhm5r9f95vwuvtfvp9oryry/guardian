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
    public void render(PoseStack poseStack, MultiBufferSource buffer, double camX, double camY, double camZ) {
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        float f = (float)(this.minecraft.level.getMinBuildHeight() - camY);
        float g = (float)(this.minecraft.level.getMaxBuildHeight() - camY);
        ChunkPos chunkPos = entity.chunkPosition();
        float h = (float)(chunkPos.getMinBlockX() - camX);
        float i = (float)(chunkPos.getMinBlockZ() - camZ);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.debugLineStrip(1.0));
        Matrix4f matrix4f = poseStack.last().pose();

        for (int j = -16; j <= 32; j += 16) {
            for (int k = -16; k <= 32; k += 16) {
                vertexConsumer.vertex(matrix4f, h + j, f, i + k).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, h + j, f, i + k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                vertexConsumer.vertex(matrix4f, h + j, g, i + k).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                vertexConsumer.vertex(matrix4f, h + j, g, i + k).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for (int l = 2; l < 16; l += 2) {
            int m = l % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.vertex(matrix4f, h + l, f, i).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, f, i).color(m).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, g, i).color(m).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, g, i).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, f, i + 16.0F).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, f, i + 16.0F).color(m).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, g, i + 16.0F).color(m).endVertex();
            vertexConsumer.vertex(matrix4f, h + l, g, i + 16.0F).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int n = 2; n < 16; n += 2) {
            int o = n % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.vertex(matrix4f, h, f, i + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h, f, i + n).color(o).endVertex();
            vertexConsumer.vertex(matrix4f, h, g, i + n).color(o).endVertex();
            vertexConsumer.vertex(matrix4f, h, g, i + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, f, i + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, f, i + n).color(o).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, g, i + n).color(o).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, g, i + n).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int p = this.minecraft.level.getMinBuildHeight(); p <= this.minecraft.level.getMaxBuildHeight(); p += 2) {
            float q = (float)(p - camY);
            int r = p % 8 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.vertex(matrix4f, h, q, i).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h, q, i).color(r).endVertex();
            vertexConsumer.vertex(matrix4f, h, q, i + 16.0F).color(r).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, q, i + 16.0F).color(r).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, q, i).color(r).endVertex();
            vertexConsumer.vertex(matrix4f, h, q, i).color(r).endVertex();
            vertexConsumer.vertex(matrix4f, h, q, i).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        vertexConsumer = buffer.getBuffer(RenderType.debugLineStrip(2.0));

        for (int s = 0; s <= 16; s += 16) {
            for (int t = 0; t <= 16; t += 16) {
                vertexConsumer.vertex(matrix4f, h + s, f, i + t).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                vertexConsumer.vertex(matrix4f, h + s, f, i + t).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                vertexConsumer.vertex(matrix4f, h + s, g, i + t).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                vertexConsumer.vertex(matrix4f, h + s, g, i + t).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int u = this.minecraft.level.getMinBuildHeight(); u <= this.minecraft.level.getMaxBuildHeight(); u += 16) {
            float v = (float)(u - camY);
            vertexConsumer.vertex(matrix4f, h, v, i).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h, v, i).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h, v, i + 16.0F).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, v, i + 16.0F).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h + 16.0F, v, i).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h, v, i).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            vertexConsumer.vertex(matrix4f, h, v, i).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }
    }
}

