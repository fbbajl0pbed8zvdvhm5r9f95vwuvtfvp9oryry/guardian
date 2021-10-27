package net.minecraft.client.render.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.BackgroundHelper;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.ChunkPos;

@Environment(EnvType.CLIENT)
public class ChunkBorderDebugRenderer implements DebugRenderer.Renderer {
    private final MinecraftClient client;
    private static final int field_35557 = BackgroundHelper.ColorMixer.getArgb(255, 0, 155, 155);
    private static final int field_35558 = BackgroundHelper.ColorMixer.getArgb(255, 255, 255, 0);

    public ChunkBorderDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ) {
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Entity entity = this.client.gameRenderer.getCamera().getFocusedEntity();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double d = this.client.world.getBottomY() - cameraY;
        double e = this.client.world.getTopY() - cameraY;
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        ChunkPos chunkPos = entity.getChunkPos();
        double f = chunkPos.getStartX() - cameraX;
        double g = chunkPos.getStartZ() - cameraZ;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        for (int i = -16; i <= 32; i += 16) {
            for (int j = -16; j <= 32; j += 16) {
                bufferBuilder.vertex(f + i, d, g + j).color(1.0F, 0.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(f + i, d, g + j).color(1.0F, 0.0F, 0.0F, 0.5F).next();
                bufferBuilder.vertex(f + i, e, g + j).color(1.0F, 0.0F, 0.0F, 0.5F).next();
                bufferBuilder.vertex(f + i, e, g + j).color(1.0F, 0.0F, 0.0F, 0.0F).next();
            }
        }

        for (int k = 2; k < 16; k += 2) {
            int l = k % 4 == 0 ? field_35557 : field_35558;
            bufferBuilder.vertex(f + k, d, g).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f + k, d, g).color(l).next();
            bufferBuilder.vertex(f + k, e, g).color(l).next();
            bufferBuilder.vertex(f + k, e, g).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f + k, d, g + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f + k, d, g + 16.0).color(l).next();
            bufferBuilder.vertex(f + k, e, g + 16.0).color(l).next();
            bufferBuilder.vertex(f + k, e, g + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        for (int m = 2; m < 16; m += 2) {
            int n = m % 4 == 0 ? field_35557 : field_35558;
            bufferBuilder.vertex(f, d, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f, d, g + m).color(n).next();
            bufferBuilder.vertex(f, e, g + m).color(n).next();
            bufferBuilder.vertex(f, e, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f + 16.0, d, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f + 16.0, d, g + m).color(n).next();
            bufferBuilder.vertex(f + 16.0, e, g + m).color(n).next();
            bufferBuilder.vertex(f + 16.0, e, g + m).color(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        for (int o = this.client.world.getBottomY(); o <= this.client.world.getTopY(); o += 2) {
            double h = o - cameraY;
            int p = o % 8 == 0 ? field_35557 : field_35558;
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(f, h, g).color(p).next();
            bufferBuilder.vertex(f, h, g + 16.0).color(p).next();
            bufferBuilder.vertex(f + 16.0, h, g + 16.0).color(p).next();
            bufferBuilder.vertex(f + 16.0, h, g).color(p).next();
            bufferBuilder.vertex(f, h, g).color(p).next();
            bufferBuilder.vertex(f, h, g).color(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        tessellator.draw();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        for (int q = 0; q <= 16; q += 16) {
            for (int r = 0; r <= 16; r += 16) {
                bufferBuilder.vertex(f + q, d, g + r).color(0.25F, 0.25F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(f + q, d, g + r).color(0.25F, 0.25F, 1.0F, 1.0F).next();
                bufferBuilder.vertex(f + q, e, g + r).color(0.25F, 0.25F, 1.0F, 1.0F).next();
                bufferBuilder.vertex(f + q, e, g + r).color(0.25F, 0.25F, 1.0F, 0.0F).next();
            }
        }

        for (int s = this.client.world.getBottomY(); s <= this.client.world.getTopY(); s += 16) {
            double t = s - cameraY;
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 0.0F).next();
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(f, t, g + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(f + 16.0, t, g + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(f + 16.0, t, g).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(f, t, g).color(0.25F, 0.25F, 1.0F, 0.0F).next();
        }

        tessellator.draw();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
    }
}

