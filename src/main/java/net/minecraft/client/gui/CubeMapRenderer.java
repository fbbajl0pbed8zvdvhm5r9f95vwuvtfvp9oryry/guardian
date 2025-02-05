package net.minecraft.client.gui;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

@Environment(EnvType.CLIENT)
public class CubeMapRenderer {
    private static final int FACES_COUNT = 6;
    private final List<Identifier> faces;
    private final VertexBuffer[] buffers = new VertexBuffer[6];

    public CubeMapRenderer(Identifier faces) {
        this.faces = IntStream.range(0, 6).mapToObj(face -> faces.withPath(faces.getPath() + "_" + face + ".png")).toList();
    }

    public void draw(MinecraftClient client, float x, float y, float alpha) {
        if (this.buffers[0] == null) {
            this.upload();
        }

        Matrix4f matrix4f = new Matrix4f()
            .setPerspective(1.4835298F, (float)client.getWindow().getFramebufferWidth() / client.getWindow().getFramebufferHeight(), 0.05F, 10.0F);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.PERSPECTIVE);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.rotationX((float) Math.PI);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        int i = 2;

        for (int j = 0; j < 4; j++) {
            matrix4fStack.pushMatrix();
            float f = (j % 2 / 2.0F - 0.5F) / 256.0F;
            float g = (j / 2 / 2.0F - 0.5F) / 256.0F;
            float h = 0.0F;
            matrix4fStack.translate(f, g, 0.0F);
            matrix4fStack.rotateX(x * (float) (Math.PI / 180.0));
            matrix4fStack.rotateY(y * (float) (Math.PI / 180.0));
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha / (j + 1));

            for (int k = 0; k < 6; k++) {
                RenderSystem.setShaderTexture(0, this.faces.get(k));
                this.buffers[k].bind();
                this.buffers[k].draw(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            }

            VertexBuffer.unbind();
            matrix4fStack.popMatrix();
            RenderSystem.colorMask(true, true, true, false);
        }

        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.restoreProjectionMatrix();
        matrix4fStack.popMatrix();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
    }

    private void upload() {
        try (BufferAllocator bufferAllocator = new BufferAllocator(VertexFormats.POSITION_TEXTURE.getVertexSizeByte() * 4)) {
            for (int i = 0; i < 6; i++) {
                BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
                if (i == 0) {
                    bufferBuilder.vertex(-1.0F, -1.0F, 1.0F).texture(0.0F, 0.0F);
                    bufferBuilder.vertex(-1.0F, 1.0F, 1.0F).texture(0.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, 1.0F, 1.0F).texture(1.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, -1.0F, 1.0F).texture(1.0F, 0.0F);
                }

                if (i == 1) {
                    bufferBuilder.vertex(1.0F, -1.0F, 1.0F).texture(0.0F, 0.0F);
                    bufferBuilder.vertex(1.0F, 1.0F, 1.0F).texture(0.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, 1.0F, -1.0F).texture(1.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, -1.0F, -1.0F).texture(1.0F, 0.0F);
                }

                if (i == 2) {
                    bufferBuilder.vertex(1.0F, -1.0F, -1.0F).texture(0.0F, 0.0F);
                    bufferBuilder.vertex(1.0F, 1.0F, -1.0F).texture(0.0F, 1.0F);
                    bufferBuilder.vertex(-1.0F, 1.0F, -1.0F).texture(1.0F, 1.0F);
                    bufferBuilder.vertex(-1.0F, -1.0F, -1.0F).texture(1.0F, 0.0F);
                }

                if (i == 3) {
                    bufferBuilder.vertex(-1.0F, -1.0F, -1.0F).texture(0.0F, 0.0F);
                    bufferBuilder.vertex(-1.0F, 1.0F, -1.0F).texture(0.0F, 1.0F);
                    bufferBuilder.vertex(-1.0F, 1.0F, 1.0F).texture(1.0F, 1.0F);
                    bufferBuilder.vertex(-1.0F, -1.0F, 1.0F).texture(1.0F, 0.0F);
                }

                if (i == 4) {
                    bufferBuilder.vertex(-1.0F, -1.0F, -1.0F).texture(0.0F, 0.0F);
                    bufferBuilder.vertex(-1.0F, -1.0F, 1.0F).texture(0.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, -1.0F, 1.0F).texture(1.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, -1.0F, -1.0F).texture(1.0F, 0.0F);
                }

                if (i == 5) {
                    bufferBuilder.vertex(-1.0F, 1.0F, 1.0F).texture(0.0F, 0.0F);
                    bufferBuilder.vertex(-1.0F, 1.0F, -1.0F).texture(0.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, 1.0F, -1.0F).texture(1.0F, 1.0F);
                    bufferBuilder.vertex(1.0F, 1.0F, 1.0F).texture(1.0F, 0.0F);
                }

                this.buffers[i] = new VertexBuffer(GlUsage.STATIC_WRITE);
                this.buffers[i].bind();
                this.buffers[i].upload(bufferBuilder.end());
                VertexBuffer.unbind();
            }
        }
    }

    public void registerTextures(TextureManager textureManager) {
        for (Identifier identifier : this.faces) {
            textureManager.registerTexture(identifier);
        }
    }
}

