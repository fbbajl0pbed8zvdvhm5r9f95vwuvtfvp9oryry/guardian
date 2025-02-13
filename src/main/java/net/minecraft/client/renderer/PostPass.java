package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostPass {
    private final String name;
    private final RenderPipeline pipeline;
    private final CompiledShaderProgram shader;
    private final ResourceLocation outputTargetId;
    private final List<PostChainConfig.Uniform> uniforms;
    private final List<PostPass.Input> inputs = new ArrayList<>();

    public PostPass(
        RenderPipeline renderPipeline, CompiledShaderProgram compiledShaderProgram, ResourceLocation resourceLocation, List<PostChainConfig.Uniform> list
    ) {
        this.pipeline = renderPipeline;
        this.name = renderPipeline.getLocation().toString();
        this.shader = compiledShaderProgram;
        this.outputTargetId = resourceLocation;
        this.uniforms = list;
    }

    public void addInput(PostPass.Input input) {
        this.inputs.add(input);
    }

    public void addToFrame(FrameGraphBuilder frameGraphBuilder, Map<ResourceLocation, ResourceHandle<RenderTarget>> map, Matrix4f matrix4f) {
        FramePass framePass = frameGraphBuilder.addPass(this.name);

        for (PostPass.Input input : this.inputs) {
            input.addToPass(framePass, map);
        }

        ResourceHandle<RenderTarget> resourceHandle = map.computeIfPresent(
            this.outputTargetId, (resourceLocation, resourceHandlex) -> framePass.readsAndWrites((ResourceHandle<RenderTarget>)resourceHandlex)
        );
        if (resourceHandle == null) {
            throw new IllegalStateException("Missing handle for target " + this.outputTargetId);
        }

        framePass.executes(() -> {
            RenderTarget renderTarget = resourceHandle.get();
            RenderSystem.viewport(0, 0, renderTarget.width, renderTarget.height);
            renderTarget.bindWrite(false);
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.ORTHOGRAPHIC);
            VertexBuffer vertexBuffer = RenderSystem.getQuadVertices();
            vertexBuffer.drawWithRenderPipeline(this.pipeline, compiledShaderProgram -> {
                for (PostPass.Input inputxx : this.inputs) {
                    inputxx.bindTo(compiledShaderProgram, map);
                }

                compiledShaderProgram.safeGetUniform("OutSize").set((float)renderTarget.width, (float)renderTarget.height);

                for (PostChainConfig.Uniform uniform : this.uniforms) {
                    if (uniform.values().isPresent()) {
                        Uniform uniform2 = compiledShaderProgram.getUniform(uniform.name());
                        if (uniform2 != null) {
                            List<Float> list = uniform.values().get();
                            uniform2.setFromConfig(list, list.size());
                        }
                    }
                }
            });
            RenderSystem.restoreProjectionMatrix();
            renderTarget.unbindWrite();

            for (PostPass.Input inputx : this.inputs) {
                inputx.cleanup(map);
            }
        });
    }

    public CompiledShaderProgram getShader() {
        return this.shader;
    }

    @Environment(EnvType.CLIENT)
    public interface Input {
        void addToPass(FramePass framePass, Map<ResourceLocation, ResourceHandle<RenderTarget>> map);

        void bindTo(CompiledShaderProgram compiledShaderProgram, Map<ResourceLocation, ResourceHandle<RenderTarget>> map);

        default void cleanup(Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
        }
    }

    @Environment(EnvType.CLIENT)
    public record TargetInput(String samplerName, ResourceLocation targetId, boolean depthBuffer, boolean bilinear) implements PostPass.Input {
        private ResourceHandle<RenderTarget> getHandle(Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
            ResourceHandle<RenderTarget> resourceHandle = map.get(this.targetId);
            if (resourceHandle == null) {
                throw new IllegalStateException("Missing handle for target " + this.targetId);
            } else {
                return resourceHandle;
            }
        }

        @Override
        public void addToPass(FramePass framePass, Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
            framePass.reads(this.getHandle(map));
        }

        @Override
        public void bindTo(CompiledShaderProgram compiledShaderProgram, Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
            ResourceHandle<RenderTarget> resourceHandle = this.getHandle(map);
            RenderTarget renderTarget = resourceHandle.get();
            renderTarget.setFilterMode(this.bilinear ? FilterMode.LINEAR : FilterMode.NEAREST);
            compiledShaderProgram.bindSampler(this.samplerName + "Sampler", this.depthBuffer ? renderTarget.getDepthTexture() : renderTarget.getColorTexture());
            compiledShaderProgram.safeGetUniform(this.samplerName + "Size").set((float)renderTarget.width, (float)renderTarget.height);
        }

        @Override
        public void cleanup(Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
            if (this.bilinear) {
                this.getHandle(map).get().setFilterMode(FilterMode.NEAREST);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public record TextureInput(String samplerName, AbstractTexture texture, int width, int height) implements PostPass.Input {
        @Override
        public void addToPass(FramePass framePass, Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
        }

        @Override
        public void bindTo(CompiledShaderProgram compiledShaderProgram, Map<ResourceLocation, ResourceHandle<RenderTarget>> map) {
            compiledShaderProgram.bindSampler(this.samplerName + "Sampler", this.texture.getTexture());
            compiledShaderProgram.safeGetUniform(this.samplerName + "Size").set((float)this.width, (float)this.height);
        }
    }
}

