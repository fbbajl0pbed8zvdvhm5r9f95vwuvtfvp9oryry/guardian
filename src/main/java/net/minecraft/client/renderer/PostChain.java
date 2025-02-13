package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.shaders.Uniform;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostChain {
    public static final ResourceLocation MAIN_TARGET_ID = ResourceLocation.withDefaultNamespace("main");
    private final List<PostPass> passes;
    private final Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets;
    private final Set<ResourceLocation> externalTargets;

    private PostChain(List<PostPass> list, Map<ResourceLocation, PostChainConfig.InternalTarget> map, Set<ResourceLocation> set) {
        this.passes = list;
        this.internalTargets = map;
        this.externalTargets = set;
    }

    public static PostChain load(
        PostChainConfig postChainConfig,
        TextureManager textureManager,
        ShaderManager shaderManager,
        Set<ResourceLocation> set,
        ResourceLocation resourceLocation
    ) throws ShaderManager.CompilationException {
        Stream<ResourceLocation> stream = postChainConfig.passes().stream().flatMap(PostChainConfig.Pass::referencedTargets);
        Set<ResourceLocation> set2 = stream.filter(resourceLocationx -> !postChainConfig.internalTargets().containsKey(resourceLocationx))
            .collect(Collectors.toSet());
        Set<ResourceLocation> set3 = Sets.difference(set2, set);
        if (!set3.isEmpty()) {
            throw new ShaderManager.CompilationException("Referenced external targets are not available in this context: " + set3);
        }

        Builder<PostPass> builder = ImmutableList.builder();

        for (int i = 0; i < postChainConfig.passes().size(); i++) {
            PostChainConfig.Pass pass = postChainConfig.passes().get(i);
            builder.add(createPass(textureManager, shaderManager, pass, resourceLocation.withSuffix("/" + i)));
        }

        return new PostChain(builder.build(), postChainConfig.internalTargets(), set2);
    }

    private static PostPass createPass(TextureManager textureManager, ShaderManager shaderManager, PostChainConfig.Pass pass, ResourceLocation resourceLocation) throws ShaderManager.CompilationException {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
            .withFragmentShader(pass.fragmentShaderId())
            .withVertexShader(pass.vertexShaderId())
            .withLocation(resourceLocation);

        for (PostChainConfig.Input input : pass.inputs()) {
            builder.withSampler(input.samplerName() + "Sampler");
            builder.withUniform(input.samplerName() + "Size", Uniform.Type.VEC2);
        }

        for (PostChainConfig.Uniform uniform : pass.uniforms()) {
            builder.withUniform(uniform.name(), Objects.requireNonNull(Uniform.Type.CODEC.byName(uniform.type())));
        }

        RenderPipeline renderPipeline = builder.build();
        CompiledShaderProgram compiledShaderProgram = shaderManager.getProgramForLoading(renderPipeline);

        for (PostChainConfig.Uniform uniform2 : pass.uniforms()) {
            String string = uniform2.name();
            if (compiledShaderProgram.getUniform(string) == null) {
                throw new ShaderManager.CompilationException("Uniform '" + string + "' does not exist for " + resourceLocation);
            }
        }

        PostPass postPass = new PostPass(renderPipeline, compiledShaderProgram, pass.outputTarget(), pass.uniforms());

        for (PostChainConfig.Input input2 : pass.inputs()) {
            switch (input2) {
                case PostChainConfig.TextureInput(String string2, ResourceLocation resourceLocation2, int i, int j, boolean bl):
                    AbstractTexture abstractTexture = textureManager.getTexture(resourceLocation2.withPath(string -> "textures/effect/" + string + ".png"));
                    abstractTexture.setFilter(bl, false);
                    postPass.addInput(new PostPass.TextureInput(string2, abstractTexture, i, j));
                    break;
                case PostChainConfig.TargetInput(String string3, ResourceLocation resourceLocation3, boolean bl2, boolean bl3):
                    postPass.addInput(new PostPass.TargetInput(string3, resourceLocation3, bl2, bl3));
                    break;
                default:
                    throw new MatchException(null, null);
            }
        }

        return postPass;
    }

    public void addToFrame(FrameGraphBuilder frameGraphBuilder, int i, int j, PostChain.TargetBundle targetBundle) {
        Matrix4f matrix4f = new Matrix4f().setOrtho(0.0F, i, 0.0F, j, 0.1F, 1000.0F);
        Map<ResourceLocation, ResourceHandle<RenderTarget>> map = new HashMap<>(this.internalTargets.size() + this.externalTargets.size());

        for (ResourceLocation resourceLocation : this.externalTargets) {
            map.put(resourceLocation, targetBundle.getOrThrow(resourceLocation));
        }

        for (Entry<ResourceLocation, PostChainConfig.InternalTarget> entry : this.internalTargets.entrySet()) {
            ResourceLocation resourceLocation2 = entry.getKey();

            RenderTargetDescriptor renderTargetDescriptor = switch ((PostChainConfig.InternalTarget)entry.getValue()) {
                case PostChainConfig.FixedSizedTarget(int k, int l) -> new RenderTargetDescriptor(k, l, true, 0);
                case PostChainConfig.FullScreenTarget var16 -> new RenderTargetDescriptor(i, j, true, 0);
                default -> throw new MatchException(null, null);
            };
            map.put(resourceLocation2, frameGraphBuilder.createInternal(resourceLocation2.toString(), renderTargetDescriptor));
        }

        for (PostPass postPass : this.passes) {
            postPass.addToFrame(frameGraphBuilder, map, matrix4f);
        }

        for (ResourceLocation resourceLocation3 : this.externalTargets) {
            targetBundle.replace(resourceLocation3, map.get(resourceLocation3));
        }
    }

    @Deprecated
    public void process(RenderTarget renderTarget, GraphicsResourceAllocator graphicsResourceAllocator) {
        FrameGraphBuilder frameGraphBuilder = new FrameGraphBuilder();
        PostChain.TargetBundle targetBundle = PostChain.TargetBundle.of(MAIN_TARGET_ID, frameGraphBuilder.importExternal("main", renderTarget));
        this.addToFrame(frameGraphBuilder, renderTarget.width, renderTarget.height, targetBundle);
        frameGraphBuilder.execute(graphicsResourceAllocator);
    }

    public void setUniform(String string, float f) {
        for (PostPass postPass : this.passes) {
            postPass.getShader().safeGetUniform(string).set(f);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface TargetBundle {
        static PostChain.TargetBundle of(final ResourceLocation resourceLocation, final ResourceHandle<RenderTarget> resourceHandle) {
            return new PostChain.TargetBundle() {
                private ResourceHandle<RenderTarget> handle = resourceHandle;

                @Override
                public void replace(ResourceLocation resourceLocationx, ResourceHandle<RenderTarget> resourceHandlex) {
                    if (resourceLocation.equals(resourceLocation)) {
                        this.handle = resourceHandle;
                    } else {
                        throw new IllegalArgumentException("No target with id " + resourceLocation);
                    }
                }

                @Nullable
                @Override
                public ResourceHandle<RenderTarget> get(ResourceLocation resourceLocationx) {
                    return resourceLocation.equals(resourceLocation) ? this.handle : null;
                }
            };
        }

        void replace(ResourceLocation resourceLocation, ResourceHandle<RenderTarget> resourceHandle);

        @Nullable
        ResourceHandle<RenderTarget> get(ResourceLocation resourceLocation);

        default ResourceHandle<RenderTarget> getOrThrow(ResourceLocation resourceLocation) {
            ResourceHandle<RenderTarget> resourceHandle = this.get(resourceLocation);
            if (resourceHandle == null) {
                throw new IllegalArgumentException("Missing target with id " + resourceLocation);
            } else {
                return resourceHandle;
            }
        }
    }
}

