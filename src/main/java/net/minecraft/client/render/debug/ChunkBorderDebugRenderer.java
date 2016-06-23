package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.player.PlayerEntity;

@Environment(EnvType.CLIENT)
public class ChunkBorderDebugRenderer implements DebugRenderer.DebugRenderable {
    private final MinecraftClient client;

    public ChunkBorderDebugRenderer(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
    }

    @Override
    public void render(float tickDelta, long limitTime) {
        PlayerEntity playerEntity = this.client.player;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double d = playerEntity.prevTickX + (playerEntity.x - playerEntity.prevTickX) * tickDelta;
        double e = playerEntity.prevTickY + (playerEntity.y - playerEntity.prevTickY) * tickDelta;
        double f = playerEntity.prevTickZ + (playerEntity.z - playerEntity.prevTickZ) * tickDelta;
        double g = 0.0 - e;
        double h = 256.0 - e;
        GlStateManager.disableTexture();
        GlStateManager.disableBlend();
        double i = (playerEntity.chunkX << 4) - d;
        double j = (playerEntity.chunkZ << 4) - f;
        GlStateManager.method_12304(1.0F);
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);

        for (int k = -16; k <= 32; k += 16) {
            for (int l = -16; l <= 32; l += 16) {
                bufferBuilder.vertex(i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(i + k, g, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).next();
                bufferBuilder.vertex(i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.5F).next();
                bufferBuilder.vertex(i + k, h, j + l).color(1.0F, 0.0F, 0.0F, 0.0F).next();
            }
        }

        for (int m = 2; m < 16; m += 2) {
            bufferBuilder.vertex(i + m, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + m, g, j).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + m, h, j).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + m, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + m, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + m, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + m, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + m, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        for (int n = 2; n < 16; n += 2) {
            bufferBuilder.vertex(i, g, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i, g, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, h, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, h, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + 16.0, g, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + 16.0, g, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, h, j + n).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, h, j + n).color(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        for (int o = 0; o <= 256; o += 2) {
            double p = o - e;
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, p, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, p, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, p, j).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, p, j).color(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        tessellator.draw();
        GlStateManager.method_12304(2.0F);
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);

        for (int q = 0; q <= 16; q += 16) {
            for (int r = 0; r <= 16; r += 16) {
                bufferBuilder.vertex(i + q, g, j + r).color(0.25F, 0.25F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(i + q, g, j + r).color(0.25F, 0.25F, 1.0F, 1.0F).next();
                bufferBuilder.vertex(i + q, h, j + r).color(0.25F, 0.25F, 1.0F, 1.0F).next();
                bufferBuilder.vertex(i + q, h, j + r).color(0.25F, 0.25F, 1.0F, 0.0F).next();
            }
        }

        for (int s = 0; s <= 256; s += 16) {
            double t = s - e;
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 0.0F).next();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i, t, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, t, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 0.0F).next();
        }

        tessellator.draw();
        GlStateManager.method_12304(1.0F);
        GlStateManager.enableBlend();
        GlStateManager.enableTexture();
    }
}

