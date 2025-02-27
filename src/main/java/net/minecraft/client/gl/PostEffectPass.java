package net.minecraft.client.gl;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.FramePass;
import net.minecraft.client.render.RenderPass;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.FilteredTexture;
import net.minecraft.client.util.Handle;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostEffectPass {
    private final String id;
    private final ShaderPipeline shaderLayer;
    private final Identifier outputTargetId;
    private final List<PostEffectPipeline.Uniform> uniforms;
    private final List<PostEffectPass.Sampler> samplers = new ArrayList<>();

    public PostEffectPass(ShaderPipeline shaderLayer, Identifier identifier, List<PostEffectPipeline.Uniform> list) {
        this.shaderLayer = shaderLayer;
        this.id = shaderLayer.getId().toString();
        this.outputTargetId = identifier;
        this.uniforms = list;
    }

    public void addSampler(PostEffectPass.Sampler sampler) {
        this.samplers.add(sampler);
    }

    public void render(FrameGraphBuilder builder, Map<Identifier, Handle<Framebuffer>> handles, Matrix4f viewMatrix, @Nullable Consumer<RenderPass> consumer) {
        FramePass framePass = builder.createPass(this.id);

        for (PostEffectPass.Sampler sampler : this.samplers) {
            sampler.preRender(framePass, handles);
        }

        Handle<Framebuffer> handle = handles.computeIfPresent(this.outputTargetId, (id, handlex) -> framePass.transfer((Handle<Framebuffer>)handlex));
        if (handle == null) {
            throw new IllegalStateException("Missing handle for target " + this.outputTargetId);
        }

        framePass.setRenderer(
            () -> {
                Framebuffer framebuffer = handle.get();
                RenderSystem.backupProjectionMatrix();
                RenderSystem.setProjectionMatrix(viewMatrix, ProjectionType.ORTHOGRAPHIC);
                GpuBuffer gpuBuffer = RenderSystem.getQuadVertexBuffer(() -> "Post pass vertex buffer");
                RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);

                try (RenderPass renderPass = RenderSystem.getDevice()
                        .getResourceManager()
                        .newRenderPass(
                            framebuffer.getColorAttachment(),
                            OptionalInt.empty(),
                            framebuffer.useDepthAttachment ? framebuffer.getDepthAttachment() : null,
                            OptionalDouble.empty()
                        )) {
                    renderPass.bindShader(this.shaderLayer);
                    renderPass.setFloatUniform("OutSize", framebuffer.textureWidth, framebuffer.textureHeight);
                    renderPass.setVertexBuffer(0, gpuBuffer);
                    renderPass.setIndexBuffer(shapeIndexBuffer.method_68274(6), shapeIndexBuffer.getIndexType());

                    for (PostEffectPass.Sampler samplerx : this.samplers) {
                        samplerx.bind(renderPass, handles);
                    }

                    if (consumer != null) {
                        consumer.accept(renderPass);
                    }

                    for (PostEffectPipeline.Uniform uniform : this.uniforms) {
                        uniform.method_68482(renderPass);
                    }

                    renderPass.drawObjects(0, 6);
                }

                RenderSystem.restoreProjectionMatrix();

                for (PostEffectPass.Sampler sampler2 : this.samplers) {
                    sampler2.postRender(handles);
                }
            }
        );
    }

    @Environment(EnvType.CLIENT)
    public interface Sampler {
        void preRender(FramePass pass, Map<Identifier, Handle<Framebuffer>> internalTargets);

        void bind(RenderPass program, Map<Identifier, Handle<Framebuffer>> internalTargets);

        default void postRender(Map<Identifier, Handle<Framebuffer>> internalTargets) {
        }
    }

    @Environment(EnvType.CLIENT)
    public record TargetSampler(String samplerName, Identifier targetId, boolean depthBuffer, boolean bilinear) implements PostEffectPass.Sampler {
        private Handle<Framebuffer> getTarget(Map<Identifier, Handle<Framebuffer>> internalTargets) {
            Handle<Framebuffer> handle = internalTargets.get(this.targetId);
            if (handle == null) {
                throw new IllegalStateException("Missing handle for target " + this.targetId);
            } else {
                return handle;
            }
        }

        @Override
        public void preRender(FramePass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            pass.dependsOn(this.getTarget(internalTargets));
        }

        @Override
        public void bind(RenderPass program, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            Handle<Framebuffer> handle = this.getTarget(internalTargets);
            Framebuffer framebuffer = handle.get();
            framebuffer.setTexFilter(this.bilinear ? FilteredTexture.LINEAR : FilteredTexture.NEAREST);
            DrawableTexture drawableTexture = this.depthBuffer ? framebuffer.getDepthAttachment() : framebuffer.getColorAttachment();
            if (drawableTexture == null) {
                throw new IllegalStateException("Missing " + (this.depthBuffer ? "depth" : "color") + "texture for target " + this.targetId);
            }

            program.setSamplerUniform(this.samplerName + "Sampler", drawableTexture);
            program.setFloatUniform(this.samplerName + "Size", framebuffer.textureWidth, framebuffer.textureHeight);
        }

        @Override
        public void postRender(Map<Identifier, Handle<Framebuffer>> internalTargets) {
            if (this.bilinear) {
                this.getTarget(internalTargets).get().setTexFilter(FilteredTexture.NEAREST);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public record TextureSampler(String samplerName, AbstractTexture texture, int width, int height) implements PostEffectPass.Sampler {
        @Override
        public void preRender(FramePass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
        }

        @Override
        public void bind(RenderPass program, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            program.setSamplerUniform(this.samplerName + "Sampler", this.texture.getGlTexture());
            program.setFloatUniform(this.samplerName + "Size", this.width, this.height);
        }
    }
}

