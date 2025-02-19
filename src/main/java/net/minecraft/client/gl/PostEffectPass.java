package net.minecraft.client.gl;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.RenderPass;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.FilteredTexture;
import net.minecraft.client.util.Handle;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostEffectPass {
    private final String id;
    private final ShaderPipeline shaderLayer;
    private final ShaderProgram program;
    private final Identifier outputTargetId;
    private final List<PostEffectPipeline.Uniform> uniforms;
    private final List<PostEffectPass.Sampler> samplers = new ArrayList<>();

    public PostEffectPass(ShaderPipeline shaderLayer, ShaderProgram program, Identifier outputTargetId, List<PostEffectPipeline.Uniform> uniforms) {
        this.shaderLayer = shaderLayer;
        this.id = shaderLayer.getId().toString();
        this.program = program;
        this.outputTargetId = outputTargetId;
        this.uniforms = uniforms;
    }

    public void addSampler(PostEffectPass.Sampler sampler) {
        this.samplers.add(sampler);
    }

    public void render(FrameGraphBuilder builder, Map<Identifier, Handle<Framebuffer>> handles, Matrix4f viewMatrix) {
        RenderPass renderPass = builder.createPass(this.id);

        for (PostEffectPass.Sampler sampler : this.samplers) {
            sampler.preRender(renderPass, handles);
        }

        Handle<Framebuffer> handle = handles.computeIfPresent(this.outputTargetId, (id, handlex) -> renderPass.transfer((Handle<Framebuffer>)handlex));
        if (handle == null) {
            throw new IllegalStateException("Missing handle for target " + this.outputTargetId);
        }

        renderPass.setRenderer(() -> {
            Framebuffer framebuffer = handle.get();
            RenderSystem.viewport(0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
            framebuffer.beginWrite(false);
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(viewMatrix, ProjectionType.ORTHOGRAPHIC);
            VertexBuffer vertexBuffer = RenderSystem.getQuadVertices();
            vertexBuffer.draw(this.shaderLayer, program -> {
                for (PostEffectPass.Sampler samplerxx : this.samplers) {
                    samplerxx.bind(program, handles);
                }

                program.getUniformOrDefault("OutSize").set((float)framebuffer.textureWidth, (float)framebuffer.textureHeight);

                for (PostEffectPipeline.Uniform uniform : this.uniforms) {
                    if (uniform.values().isPresent()) {
                        GlUniform glUniform = program.getUniform(uniform.name());
                        if (glUniform != null) {
                            List<Float> list = uniform.values().get();
                            glUniform.set(list, list.size());
                        }
                    }
                }
            });
            RenderSystem.restoreProjectionMatrix();
            framebuffer.endWrite();

            for (PostEffectPass.Sampler samplerx : this.samplers) {
                samplerx.postRender(handles);
            }
        });
    }

    public ShaderProgram getProgram() {
        return this.program;
    }

    @Environment(EnvType.CLIENT)
    public interface Sampler {
        void preRender(RenderPass pass, Map<Identifier, Handle<Framebuffer>> internalTargets);

        void bind(ShaderProgram program, Map<Identifier, Handle<Framebuffer>> internalTargets);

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
        public void preRender(RenderPass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            pass.dependsOn(this.getTarget(internalTargets));
        }

        @Override
        public void bind(ShaderProgram program, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            Handle<Framebuffer> handle = this.getTarget(internalTargets);
            Framebuffer framebuffer = handle.get();
            framebuffer.setTexFilter(this.bilinear ? FilteredTexture.LINEAR : FilteredTexture.NEAREST);
            program.addSamplerTexture(this.samplerName + "Sampler", this.depthBuffer ? framebuffer.getDepthAttachment() : framebuffer.getColorAttachment());
            program.getUniformOrDefault(this.samplerName + "Size").set((float)framebuffer.textureWidth, (float)framebuffer.textureHeight);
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
        public void preRender(RenderPass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
        }

        @Override
        public void bind(ShaderProgram program, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            program.addSamplerTexture(this.samplerName + "Sampler", this.texture.getGlTexture());
            program.getUniformOrDefault(this.samplerName + "Size").set((float)this.width, (float)this.height);
        }
    }
}

