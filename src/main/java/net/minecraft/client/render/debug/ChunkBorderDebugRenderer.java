package net.minecraft.client.render.debug;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;

@Environment(EnvType.CLIENT)
public class ChunkBorderDebugRenderer implements DebugRenderer.Renderer {
    private final MinecraftClient client;

    public ChunkBorderDebugRenderer(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
    }

    @Override
    public void method_23109(long l) {
        RenderSystem.shadeModel(7425);
        RenderSystem.enableAlphaTest();
        RenderSystem.defaultAlphaFunc();
        Camera camera = this.client.gameRenderer.getCamera();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        double d = camera.getPos().x;
        double e = camera.getPos().y;
        double f = camera.getPos().z;
        double g = 0.0 - e;
        double h = 256.0 - e;
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        double i = (camera.getFocusedEntity().chunkX << 4) - d;
        double j = (camera.getFocusedEntity().chunkZ << 4) - f;
        RenderSystem.lineWidth(1.0F);
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);

        for (int k = -16; k <= 32; k += 16) {
            for (int m = -16; m <= 32; m += 16) {
                bufferBuilder.vertex(i + k, g, j + m).method_22915(1.0F, 0.0F, 0.0F, 0.0F).next();
                bufferBuilder.vertex(i + k, g, j + m).method_22915(1.0F, 0.0F, 0.0F, 0.5F).next();
                bufferBuilder.vertex(i + k, h, j + m).method_22915(1.0F, 0.0F, 0.0F, 0.5F).next();
                bufferBuilder.vertex(i + k, h, j + m).method_22915(1.0F, 0.0F, 0.0F, 0.0F).next();
            }
        }

        for (int n = 2; n < 16; n += 2) {
            bufferBuilder.vertex(i + n, g, j).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + n, g, j).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + n, h, j).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + n, h, j).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + n, g, j + 16.0).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + n, g, j + 16.0).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + n, h, j + 16.0).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + n, h, j + 16.0).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        for (int o = 2; o < 16; o += 2) {
            bufferBuilder.vertex(i, g, j + o).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i, g, j + o).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, h, j + o).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, h, j + o).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + 16.0, g, j + o).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i + 16.0, g, j + o).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, h, j + o).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, h, j + o).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        for (int p = 0; p <= 256; p += 2) {
            double q = p - e;
            bufferBuilder.vertex(i, q, j).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
            bufferBuilder.vertex(i, q, j).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, q, j + 16.0).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, q, j + 16.0).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, q, j).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, q, j).method_22915(1.0F, 1.0F, 0.0F, 1.0F).next();
            bufferBuilder.vertex(i, q, j).method_22915(1.0F, 1.0F, 0.0F, 0.0F).next();
        }

        tessellator.draw();
        RenderSystem.lineWidth(2.0F);
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);

        for (int r = 0; r <= 16; r += 16) {
            for (int s = 0; s <= 16; s += 16) {
                bufferBuilder.vertex(i + r, g, j + s).method_22915(0.25F, 0.25F, 1.0F, 0.0F).next();
                bufferBuilder.vertex(i + r, g, j + s).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
                bufferBuilder.vertex(i + r, h, j + s).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
                bufferBuilder.vertex(i + r, h, j + s).method_22915(0.25F, 0.25F, 1.0F, 0.0F).next();
            }
        }

        for (int t = 0; t <= 256; t += 16) {
            double u = t - e;
            bufferBuilder.vertex(i, u, j).method_22915(0.25F, 0.25F, 1.0F, 0.0F).next();
            bufferBuilder.vertex(i, u, j).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i, u, j + 16.0).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, u, j + 16.0).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i + 16.0, u, j).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i, u, j).method_22915(0.25F, 0.25F, 1.0F, 1.0F).next();
            bufferBuilder.vertex(i, u, j).method_22915(0.25F, 0.25F, 1.0F, 0.0F).next();
        }

        tessellator.draw();
        RenderSystem.lineWidth(1.0F);
        RenderSystem.enableBlend();
        RenderSystem.enableTexture();
        RenderSystem.shadeModel(7424);
    }
}

