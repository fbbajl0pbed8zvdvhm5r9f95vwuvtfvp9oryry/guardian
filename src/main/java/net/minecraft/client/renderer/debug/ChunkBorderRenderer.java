package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f, long l) {
        RenderSystem.enableDepthTest();
        RenderSystem.shadeModel(7425);
        RenderSystem.enableAlphaTest();
        RenderSystem.defaultAlphaFunc();
        Entity entity = this.minecraft.gameRenderer.getMainCamera().getEntity();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        double g = 0.0 - e;
        double h = 256.0 - e;
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        double i = (entity.xChunk << 4) - d;
        double j = (entity.zChunk << 4) - f;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int k = -16; k <= 32; k += 16) {
            for (int m = -16; m <= 32; m += 16) {
                bufferBuilder.vertex(i + k, g, j + m).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + k, g, j + m).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + k, h, j + m).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + k, h, j + m).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for (int n = 2; n < 16; n += 2) {
            bufferBuilder.vertex(i + n, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + n, g, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + n, h, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + n, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + n, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + n, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + n, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + n, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int o = 2; o < 16; o += 2) {
            bufferBuilder.vertex(i, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, g, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, h, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for (int p = 0; p <= 256; p += 2) {
            double q = p - e;
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, q, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, q, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, q, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int r = 0; r <= 16; r += 16) {
            for (int s = 0; s <= 16; s += 16) {
                bufferBuilder.vertex(i + r, g, j + s).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + r, g, j + s).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + r, h, j + s).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + r, h, j + s).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for (int t = 0; t <= 256; t += 16) {
            double u = t - e;
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, u, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, u, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, u, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        RenderSystem.shadeModel(7424);
    }
}

