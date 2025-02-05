package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

@Environment(EnvType.CLIENT)
public class CubeMap {
    private static final int SIDES = 6;
    private final List<ResourceLocation> sides;
    private final VertexBuffer[] vertices = new VertexBuffer[6];

    public CubeMap(ResourceLocation resourceLocation) {
        this.sides = IntStream.range(0, 6).mapToObj(i -> resourceLocation.withPath(resourceLocation.getPath() + "_" + i + ".png")).toList();
    }

    public void render(Minecraft minecraft, float f, float g, float h) {
        if (this.vertices[0] == null) {
            this.initializeVertices();
        }

        Matrix4f matrix4f = new Matrix4f()
            .setPerspective(1.4835298F, (float)minecraft.getWindow().getWidth() / minecraft.getWindow().getHeight(), 0.05F, 10.0F);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.PERSPECTIVE);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.rotationX((float) Math.PI);
        RenderSystem.setShader(CoreShaders.POSITION_TEX);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        int i = 2;

        for (int j = 0; j < 4; j++) {
            matrix4fStack.pushMatrix();
            float k = (j % 2 / 2.0F - 0.5F) / 256.0F;
            float l = (j / 2 / 2.0F - 0.5F) / 256.0F;
            float m = 0.0F;
            matrix4fStack.translate(k, l, 0.0F);
            matrix4fStack.rotateX(f * (float) (Math.PI / 180.0));
            matrix4fStack.rotateY(g * (float) (Math.PI / 180.0));
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, h / (j + 1));

            for (int n = 0; n < 6; n++) {
                RenderSystem.setShaderTexture(0, this.sides.get(n));
                this.vertices[n].bind();
                this.vertices[n].drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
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

    private void initializeVertices() {
        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(DefaultVertexFormat.POSITION_TEX.getVertexSize() * 4)) {
            for (int i = 0; i < 6; i++) {
                BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                if (i == 0) {
                    bufferBuilder.addVertex(-1.0F, -1.0F, 1.0F).setUv(0.0F, 0.0F);
                    bufferBuilder.addVertex(-1.0F, 1.0F, 1.0F).setUv(0.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, 1.0F, 1.0F).setUv(1.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, -1.0F, 1.0F).setUv(1.0F, 0.0F);
                }

                if (i == 1) {
                    bufferBuilder.addVertex(1.0F, -1.0F, 1.0F).setUv(0.0F, 0.0F);
                    bufferBuilder.addVertex(1.0F, 1.0F, 1.0F).setUv(0.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, 1.0F, -1.0F).setUv(1.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, -1.0F, -1.0F).setUv(1.0F, 0.0F);
                }

                if (i == 2) {
                    bufferBuilder.addVertex(1.0F, -1.0F, -1.0F).setUv(0.0F, 0.0F);
                    bufferBuilder.addVertex(1.0F, 1.0F, -1.0F).setUv(0.0F, 1.0F);
                    bufferBuilder.addVertex(-1.0F, 1.0F, -1.0F).setUv(1.0F, 1.0F);
                    bufferBuilder.addVertex(-1.0F, -1.0F, -1.0F).setUv(1.0F, 0.0F);
                }

                if (i == 3) {
                    bufferBuilder.addVertex(-1.0F, -1.0F, -1.0F).setUv(0.0F, 0.0F);
                    bufferBuilder.addVertex(-1.0F, 1.0F, -1.0F).setUv(0.0F, 1.0F);
                    bufferBuilder.addVertex(-1.0F, 1.0F, 1.0F).setUv(1.0F, 1.0F);
                    bufferBuilder.addVertex(-1.0F, -1.0F, 1.0F).setUv(1.0F, 0.0F);
                }

                if (i == 4) {
                    bufferBuilder.addVertex(-1.0F, -1.0F, -1.0F).setUv(0.0F, 0.0F);
                    bufferBuilder.addVertex(-1.0F, -1.0F, 1.0F).setUv(0.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, -1.0F, 1.0F).setUv(1.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, -1.0F, -1.0F).setUv(1.0F, 0.0F);
                }

                if (i == 5) {
                    bufferBuilder.addVertex(-1.0F, 1.0F, 1.0F).setUv(0.0F, 0.0F);
                    bufferBuilder.addVertex(-1.0F, 1.0F, -1.0F).setUv(0.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, 1.0F, -1.0F).setUv(1.0F, 1.0F);
                    bufferBuilder.addVertex(1.0F, 1.0F, 1.0F).setUv(1.0F, 0.0F);
                }

                this.vertices[i] = new VertexBuffer(BufferUsage.STATIC_WRITE);
                this.vertices[i].bind();
                this.vertices[i].upload(bufferBuilder.buildOrThrow());
                VertexBuffer.unbind();
            }
        }
    }

    public void registerTextures(TextureManager textureManager) {
        for (ResourceLocation resourceLocation : this.sides) {
            textureManager.registerForNextReload(resourceLocation);
        }
    }
}

