package net.minecraft.client.gui;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.DynamicUniforms;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.ProjectionMatrix3;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class CubeMapRenderer {
    private static final int FACES_COUNT = 6;
    @Nullable
    private GpuBuffer buffer = null;
    @Nullable
    private ProjectionMatrix3 projectionMatrix = null;
    private final List<Identifier> faces;

    public CubeMapRenderer(Identifier faces) {
        this.faces = IntStream.range(0, 6).mapToObj(face -> faces.withPath(faces.getPath() + "_" + face + ".png")).toList();
    }

    public void draw(MinecraftClient client, float x, float y) {
        if (this.buffer == null) {
            this.upload();
        }

        if (this.projectionMatrix == null) {
            this.projectionMatrix = new ProjectionMatrix3("cubemap", 0.05F, 10.0F);
        }

        RenderSystem.setProjectionMatrix(
            this.projectionMatrix.set(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight(), 85.0F), ProjectionType.PERSPECTIVE
        );
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.rotationX((float) Math.PI);
        int i = 2;
        RenderPipeline renderPipeline = RenderPipelines.POSITION_TEX_PANORAMA;
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        GpuTexture gpuTexture = framebuffer.getColorAttachment();
        GpuTexture gpuTexture2 = framebuffer.getDepthAttachment();
        RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
        GpuBuffer gpuBuffer = shapeIndexBuffer.getIndexBuffer(36);
        DynamicUniforms.UniformValue[] uniformValues = new DynamicUniforms.UniformValue[4];

        for (int j = 0; j < 4; j++) {
            matrix4fStack.pushMatrix();
            float f = (j % 2 / 2.0F - 0.5F) / 256.0F;
            float g = (j / 2 / 2.0F - 0.5F) / 256.0F;
            float h = 0.0F;
            matrix4fStack.translate(f, g, 0.0F);
            matrix4fStack.rotateX(x * (float) (Math.PI / 180.0));
            matrix4fStack.rotateY(y * (float) (Math.PI / 180.0));
            uniformValues[j] = new DynamicUniforms.UniformValue(
                new Matrix4f(matrix4fStack), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f(), 0.0F
            );
            matrix4fStack.popMatrix();
        }

        GpuBufferSlice[] gpuBufferSlices = RenderSystem.getDynamicUniforms().writeAll(uniformValues);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(() -> "Cubemap", gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(renderPipeline);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setVertexBuffer(0, this.buffer);
            renderPass.setIndexBuffer(gpuBuffer, shapeIndexBuffer.getIndexType());

            for (int k = 0; k < 4; k++) {
                renderPass.setUniform("DynamicTransforms", gpuBufferSlices[k]);

                for (int l = 0; l < 6; l++) {
                    renderPass.bindSampler("Sampler0", client.getTextureManager().getTexture(this.faces.get(l)).getGlTexture());
                    renderPass.drawIndexed(0, 6 * l, 6, 1);
                }
            }
        }

        matrix4fStack.popMatrix();
    }

    private void upload() {
        try (BufferAllocator bufferAllocator = new BufferAllocator(VertexFormats.POSITION_TEXTURE.getVertexSize() * 4)) {
            BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            bufferBuilder.vertex(-1.0F, -1.0F, 1.0F).texture(0.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, 1.0F, 1.0F).texture(0.0F, 1.0F);
            bufferBuilder.vertex(1.0F, 1.0F, 1.0F).texture(1.0F, 1.0F);
            bufferBuilder.vertex(1.0F, -1.0F, 1.0F).texture(1.0F, 0.0F);
            bufferBuilder.vertex(1.0F, -1.0F, 1.0F).texture(0.0F, 0.0F);
            bufferBuilder.vertex(1.0F, 1.0F, 1.0F).texture(0.0F, 1.0F);
            bufferBuilder.vertex(1.0F, 1.0F, -1.0F).texture(1.0F, 1.0F);
            bufferBuilder.vertex(1.0F, -1.0F, -1.0F).texture(1.0F, 0.0F);
            bufferBuilder.vertex(1.0F, -1.0F, -1.0F).texture(0.0F, 0.0F);
            bufferBuilder.vertex(1.0F, 1.0F, -1.0F).texture(0.0F, 1.0F);
            bufferBuilder.vertex(-1.0F, 1.0F, -1.0F).texture(1.0F, 1.0F);
            bufferBuilder.vertex(-1.0F, -1.0F, -1.0F).texture(1.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, -1.0F, -1.0F).texture(0.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, 1.0F, -1.0F).texture(0.0F, 1.0F);
            bufferBuilder.vertex(-1.0F, 1.0F, 1.0F).texture(1.0F, 1.0F);
            bufferBuilder.vertex(-1.0F, -1.0F, 1.0F).texture(1.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, -1.0F, -1.0F).texture(0.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, -1.0F, 1.0F).texture(0.0F, 1.0F);
            bufferBuilder.vertex(1.0F, -1.0F, 1.0F).texture(1.0F, 1.0F);
            bufferBuilder.vertex(1.0F, -1.0F, -1.0F).texture(1.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, 1.0F, 1.0F).texture(0.0F, 0.0F);
            bufferBuilder.vertex(-1.0F, 1.0F, -1.0F).texture(0.0F, 1.0F);
            bufferBuilder.vertex(1.0F, 1.0F, -1.0F).texture(1.0F, 1.0F);
            bufferBuilder.vertex(1.0F, 1.0F, 1.0F).texture(1.0F, 0.0F);

            try (BuiltBuffer builtBuffer = bufferBuilder.end()) {
                this.buffer = RenderSystem.getDevice().createBuffer(() -> "Cube map vertex buffer", 32, builtBuffer.getBuffer());
            }
        }
    }

    public void registerTextures(TextureManager textureManager) {
        for (Identifier identifier : this.faces) {
            textureManager.registerTexture(identifier);
        }
    }
}

