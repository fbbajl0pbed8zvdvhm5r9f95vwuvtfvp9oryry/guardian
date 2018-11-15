package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChunkBorderRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public ChunkBorderRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double d = MathHelper.m_23874002(f, playerEntity.prevX, playerEntity.x);
        double e = MathHelper.m_23874002(f, playerEntity.prevY, playerEntity.y);
        double g = MathHelper.m_23874002(f, playerEntity.prevZ, playerEntity.z);
        double h = 0.0 - e;
        double i = 256.0 - e;
        GlStateManager.disableBoundTexture();
        GlStateManager.disableBlend();
        double j = (playerEntity.chunkX << 4) - d;
        double k = (playerEntity.chunkZ << 4) - g;
        GlStateManager.lineWidth(1.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int m = -16; m <= 32; m += 16) {
            for (int n = -16; n <= 32; n += 16) {
                bufferBuilder.vertex(j + m, h, k + n).color(1.0F, 0.0F, 0.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(j + m, h, k + n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                bufferBuilder.vertex(j + m, i, k + n).color(1.0F, 0.0F, 0.0F, 0.5F).nextVertex();
                bufferBuilder.vertex(j + m, i, k + n).color(1.0F, 0.0F, 0.0F, 0.0F).nextVertex();
            }
        }

        for (int o = 2; o < 16; o += 2) {
            bufferBuilder.vertex(j + o, h, k).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j + o, h, k).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + o, i, k).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + o, i, k).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j + o, h, k + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j + o, h, k + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + o, i, k + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + o, i, k + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
        }

        for (int p = 2; p < 16; p += 2) {
            bufferBuilder.vertex(j, h, k + p).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j, h, k + p).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, i, k + p).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, i, k + p).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, h, k + p).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, h, k + p).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, i, k + p).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, i, k + p).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
        }

        for (int q = 0; q <= 256; q += 2) {
            double r = q - e;
            bufferBuilder.vertex(j, r, k).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j, r, k).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, r, k + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, r, k + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, r, k).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, r, k).color(1.0F, 1.0F, 0.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, r, k).color(1.0F, 1.0F, 0.0F, 0.0F).nextVertex();
        }

        tessellator.end();
        GlStateManager.lineWidth(2.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int s = 0; s <= 16; s += 16) {
            for (int t = 0; t <= 16; t += 16) {
                bufferBuilder.vertex(j + s, h, k + t).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
                bufferBuilder.vertex(j + s, h, k + t).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(j + s, i, k + t).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
                bufferBuilder.vertex(j + s, i, k + t).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
            }
        }

        for (int u = 0; u <= 256; u += 16) {
            double v = u - e;
            bufferBuilder.vertex(j, v, k).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(j, v, k).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, v, k + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, v, k + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j + 16.0, v, k).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, v, k).color(0.25F, 0.25F, 1.0F, 1.0F).nextVertex();
            bufferBuilder.vertex(j, v, k).color(0.25F, 0.25F, 1.0F, 0.0F).nextVertex();
        }

        tessellator.end();
        GlStateManager.lineWidth(1.0F);
        GlStateManager.enableBlend();
        GlStateManager.enableBoundTexture();
    }
}

