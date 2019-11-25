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

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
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
        double i = (double)(entity.xChunk << 4) - d;
        double j = (double)(entity.zChunk << 4) - f;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        int s;
        int r;
        for(s = -16; s <= 32; s += 16) {
            for(r = -16; r <= 32; r += 16) {
                bufferBuilder.vertex(i + (double)s, g, j + (double)r).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + (double)s, g, j + (double)r).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + (double)s, h, j + (double)r).color(1.0F, 0.0F, 0.0F, 0.5F).endVertex();
                bufferBuilder.vertex(i + (double)s, h, j + (double)r).color(1.0F, 0.0F, 0.0F, 0.0F).endVertex();
            }
        }

        for(s = 2; s < 16; s += 2) {
            bufferBuilder.vertex(i + (double)s, g, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, g, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, h, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, h, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, g, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + (double)s, h, j + 16.0).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        for(s = 2; s < 16; s += 2) {
            bufferBuilder.vertex(i, g, j + (double)s).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, g, j + (double)s).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, h, j + (double)s).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, h, j + (double)s).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + (double)s).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, g, j + (double)s).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + (double)s).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, h, j + (double)s).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        double t;
        for(s = 0; s <= 256; s += 2) {
            t = (double)s - e;
            bufferBuilder.vertex(i, t, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, t, j + 16.0).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, t, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(1.0F, 1.0F, 0.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(1.0F, 1.0F, 0.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for(s = 0; s <= 16; s += 16) {
            for(r = 0; r <= 16; r += 16) {
                bufferBuilder.vertex(i + (double)s, g, j + (double)r).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(i + (double)s, g, j + (double)r).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + (double)s, h, j + (double)r).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
                bufferBuilder.vertex(i + (double)s, h, j + (double)r).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            }
        }

        for(s = 0; s <= 256; s += 16) {
            t = (double)s - e;
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, t, j + 16.0).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i + 16.0, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(i, t, j).color(0.25F, 0.25F, 1.0F, 0.0F).endVertex();
        }

        tesselator.end();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        RenderSystem.shadeModel(7424);
    }
}

