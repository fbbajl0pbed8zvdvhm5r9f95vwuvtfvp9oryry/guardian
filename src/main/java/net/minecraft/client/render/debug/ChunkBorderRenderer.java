package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_96156592();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
        double g = 0.0 - e;
        double h = 256.0 - e;
        GlStateManager.disableBoundTexture();
        GlStateManager.disableBlend();
        double i = (camera.m_09950619().chunkX << 4) - d;
        double j = (camera.m_09950619().chunkZ << 4) - f;
        GlStateManager.lineWidth(1.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int k = -16; k <= 32; k += 16) {
            for (int m = -16; m <= 32; m += 16) {
                bufferBuilder.vertex(i + k, g, j + m).color(1.0F, 0.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(i + k, g, j + m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                bufferBuilder.vertex(i + k, h, j + m).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                bufferBuilder.vertex(i + k, h, j + m).color(1.0F, 0.0F, 0.0F, 0.0F).nextVertex();
            }
        }

        for (int n = 2; n < 16; n += 2) {
            bufferBuilder.vertex(i + n, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i + n, g, j).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + n, h, j).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + n, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i + n, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i + n, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + n, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + n, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
        }

        for (int o = 2; o < 16; o += 2) {
            bufferBuilder.vertex(i, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i, g, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, h, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, g, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, g, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, h, j + o).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, h, j + o).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
        }

        for (int p = 0; p <= 256; p += 2) {
            double q = p - e;
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, q, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, q, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, q, j).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, q, j).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
        }

        tessellator.end();
        GlStateManager.lineWidth(2.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int r = 0; r <= 16; r += 16) {
            for (int s = 0; s <= 16; s += 16) {
                bufferBuilder.vertex(i + r, g, j + s).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(i + r, g, j + s).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(i + r, h, j + s).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(i + r, h, j + s).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
            }
        }

        for (int t = 0; t <= 256; t += 16) {
            double u = t - e;
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, u, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, u, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i + 16.0, u, j).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(i, u, j).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
        }

        tessellator.end();
        GlStateManager.lineWidth(1.0F);
        GlStateManager.enableBlend();
        GlStateManager.enableBoundTexture();
    }
}

