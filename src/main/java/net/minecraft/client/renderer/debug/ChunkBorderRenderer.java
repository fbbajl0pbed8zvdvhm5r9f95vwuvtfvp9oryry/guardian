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
        PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f, DebugValueAccess debugValueAccess, Frustum frustum
    ) {
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        float g = (float)(this.minecraft.level.getMinY() - e);
        float h = (float)(this.minecraft.level.getMaxY() + 1 - e);
        ChunkPos chunkPos = entity.chunkPosition();
        float i = (float)(chunkPos.getMinBlockX() - d);
        float j = (float)(chunkPos.getMinBlockZ() - f);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.debugLineStrip(1.0));
        Matrix4f matrix4f = poseStack.last().pose();

        for (int k = -16; k <= 32; k += 16) {
            for (int l = -16; l <= 32; l += 16) {
                vertexConsumer.addVertex(matrix4f, i + k, g, j + l).setColor(1.0F, 0.0F, 0.0F, 0.0F);
                vertexConsumer.addVertex(matrix4f, i + k, g, j + l).setColor(1.0F, 0.0F, 0.0F, 0.5F);
                vertexConsumer.addVertex(matrix4f, i + k, h, j + l).setColor(1.0F, 0.0F, 0.0F, 0.5F);
                vertexConsumer.addVertex(matrix4f, i + k, h, j + l).setColor(1.0F, 0.0F, 0.0F, 0.0F);
            }
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.addVertex(matrix4f, i + m, g, j).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i + m, g, j).setColor(n);
            vertexConsumer.addVertex(matrix4f, i + m, h, j).setColor(n);
            vertexConsumer.addVertex(matrix4f, i + m, h, j).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i + m, g, j + 16.0F).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i + m, g, j + 16.0F).setColor(n);
            vertexConsumer.addVertex(matrix4f, i + m, h, j + 16.0F).setColor(n);
            vertexConsumer.addVertex(matrix4f, i + m, h, j + 16.0F).setColor(1.0F, 1.0F, 0.0F, 0.0F);
        }

        for (int o = 2; o < 16; o += 2) {
            int p = o % 4 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.addVertex(matrix4f, i, g, j + o).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i, g, j + o).setColor(p);
            vertexConsumer.addVertex(matrix4f, i, h, j + o).setColor(p);
            vertexConsumer.addVertex(matrix4f, i, h, j + o).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, g, j + o).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, g, j + o).setColor(p);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, h, j + o).setColor(p);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, h, j + o).setColor(1.0F, 1.0F, 0.0F, 0.0F);
        }

        for (int q = this.minecraft.level.getMinY(); q <= this.minecraft.level.getMaxY() + 1; q += 2) {
            float r = (float)(q - e);
            int s = q % 8 == 0 ? CELL_BORDER : YELLOW;
            vertexConsumer.addVertex(matrix4f, i, r, j).setColor(1.0F, 1.0F, 0.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i, r, j).setColor(s);
            vertexConsumer.addVertex(matrix4f, i, r, j + 16.0F).setColor(s);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, r, j + 16.0F).setColor(s);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, r, j).setColor(s);
            vertexConsumer.addVertex(matrix4f, i, r, j).setColor(s);
            vertexConsumer.addVertex(matrix4f, i, r, j).setColor(1.0F, 1.0F, 0.0F, 0.0F);
        }

        vertexConsumer = multiBufferSource.getBuffer(RenderType.debugLineStrip(2.0));

        for (int t = 0; t <= 16; t += 16) {
            for (int u = 0; u <= 16; u += 16) {
                vertexConsumer.addVertex(matrix4f, i + t, g, j + u).setColor(0.25F, 0.25F, 1.0F, 0.0F);
                vertexConsumer.addVertex(matrix4f, i + t, g, j + u).setColor(0.25F, 0.25F, 1.0F, 1.0F);
                vertexConsumer.addVertex(matrix4f, i + t, h, j + u).setColor(0.25F, 0.25F, 1.0F, 1.0F);
                vertexConsumer.addVertex(matrix4f, i + t, h, j + u).setColor(0.25F, 0.25F, 1.0F, 0.0F);
            }
        }

        for (int v = this.minecraft.level.getMinY(); v <= this.minecraft.level.getMaxY() + 1; v += 16) {
            float w = (float)(v - e);
            vertexConsumer.addVertex(matrix4f, i, w, j).setColor(0.25F, 0.25F, 1.0F, 0.0F);
            vertexConsumer.addVertex(matrix4f, i, w, j).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, i, w, j + 16.0F).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, w, j + 16.0F).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, i + 16.0F, w, j).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, i, w, j).setColor(0.25F, 0.25F, 1.0F, 1.0F);
            vertexConsumer.addVertex(matrix4f, i, w, j).setColor(0.25F, 0.25F, 1.0F, 0.0F);
        }
    }
}

