package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.ARGB;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private static final int CELL_BORDER = ARGB.color(255, 0, 155, 155);
    private static final int YELLOW = ARGB.color(255, 255, 255, 0);

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(
        PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ, DebugValueAccess debugValueAccess, Frustum frustum
    ) {
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        float f = (float)(this.minecraft.level.getMinY() - camY);
        float g = (float)(this.minecraft.level.getMaxY() + 1 - camY);
        ChunkPos chunkPos = entity.chunkPosition();
        float h = (float)(chunkPos.getMinBlockX() - camX);
        float i = (float)(chunkPos.getMinBlockZ() - camZ);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.debugLineStrip(1.0));
        Matrix4f matrix4f = poseStack.last().pose();

        for (int j = -16; j <= 32; j += 16) {
            for (int k = -16; k <= 32; k += 16) {
                vertexConsumer.addVertex(matrix4f, h + j, f, i + k).setColor(1.0F, 0.0F, 0.0F, 0.0F);
                vertexConsumer.addVertex(matrix4f, h + j, f, i + k).setColor(1.0F, 0.0F, 0.0F, 0.5F);
                vertexConsumer.addVertex(matrix4f, h + j, g, i + k).setColor(1.0F, 0.0F, 0.0F, 0.5F);
                vertexConsumer.addVertex(matrix4f, h + j, g, i + k).setColor(1.0F, 0.0F, 0.0F, 0.0F);
            }
        }

        for (int l = 2; l < 16; l += 2) {
            int m = l % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.addVertex(matrix4f, h + l, f, i).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h + l, f, i).setColor(m);
            vertexConsumer.addVertex(matrix4f, h + l, g, i).setColor(m);
            vertexConsumer.addVertex(matrix4f, h + l, g, i).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h + l, f, i + 16.0F).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h + l, f, i + 16.0F).setColor(m);
            vertexConsumer.addVertex(matrix4f, h + l, g, i + 16.0F).setColor(m);
            vertexConsumer.addVertex(matrix4f, h + l, g, i + 16.0F).setColor(1.0F, 1.0F, 0.0F, 0.0F);
        }

        for (int n = 2; n < 16; n += 2) {
            int o = n % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.addVertex(matrix4f, h, f, i + n).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h, f, i + n).setColor(o);
            vertexConsumer.addVertex(matrix4f, h, g, i + n).setColor(o);
            vertexConsumer.addVertex(matrix4f, h, g, i + n).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, f, i + n).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, f, i + n).setColor(o);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, g, i + n).setColor(o);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, g, i + n).setColor(1.0F, 1.0F, 0.0F, 0.0F);
        }

        for (int p = this.minecraft.level.getMinY(); p <= this.minecraft.level.getMaxY() + 1; p += 2) {
            float q = (float)(p - camY);
            int r = p % 8 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.addVertex(matrix4f, h, q, i).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h, q, i).setColor(r);
            vertexConsumer.addVertex(matrix4f, h, q, i + 16.0F).setColor(r);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, q, i + 16.0F).setColor(r);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, q, i).setColor(r);
            vertexConsumer.addVertex(matrix4f, h, q, i).setColor(r);
            vertexConsumer.addVertex(matrix4f, h, q, i).setColor(1.0F, 1.0F, 0.0F, 0.0F);
        }

        vertexConsumer = bufferSource.getBuffer(RenderType.debugLineStrip(2.0));

        for (int s = 0; s <= 16; s += 16) {
            for (int t = 0; t <= 16; t += 16) {
                vertexConsumer.addVertex(matrix4f, h + s, f, i + t).setColor(0.25F, 0.25F, 1.0F, 0.0F);
                vertexConsumer.addVertex(matrix4f, h + s, f, i + t).setColor(0.25F, 0.25F, 1.0F, 1.0F);
                vertexConsumer.addVertex(matrix4f, h + s, g, i + t).setColor(0.25F, 0.25F, 1.0F, 1.0F);
                vertexConsumer.addVertex(matrix4f, h + s, g, i + t).setColor(0.25F, 0.25F, 1.0F, 0.0F);
            }
        }

        for (int u = this.minecraft.level.getMinY(); u <= this.minecraft.level.getMaxY() + 1; u += 16) {
            float v = (float)(u - camY);
            vertexConsumer.addVertex(matrix4f, h, v, i).setColor(0.25F, 0.25F, 1.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, h, v, i).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, h, v, i + 16.0F).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, v, i + 16.0F).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, h + 16.0F, v, i).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, h, v, i).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, h, v, i).setColor(0.25F, 0.25F, 1.0F, 0.0F);
        }
    }
}

