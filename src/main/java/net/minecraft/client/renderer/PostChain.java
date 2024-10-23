package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    private PostChain(List<PostPass> passes, Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets, Set<ResourceLocation> externalTargets) {
        this.passes = passes;
        this.internalTargets = internalTargets;
        this.externalTargets = externalTargets;
    }

    public static PostChain load(PostChainConfig config, TextureManager textureManager, ShaderManager shaderManager, Set<ResourceLocation> externalTargets) throws ShaderManager.CompilationException {
        Stream<ResourceLocation> stream = config.passes()
            .stream()
            .flatMap(passx -> passx.inputs().stream())
            .flatMap(input -> input.referencedTargets().stream());
        Set<ResourceLocation> set = stream.filter(resourceLocation -> !config.internalTargets().containsKey(resourceLocation)).collect(Collectors.toSet());
        Set<ResourceLocation> set2 = Sets.difference(set, externalTargets);
        if (!set2.isEmpty()) {
            throw new ShaderManager.CompilationException("Referenced external targets are not available in this context: " + set2);
        }

        Builder<PostPass> builder = ImmutableList.builder();

        for (PostChainConfig.Pass pass : config.passes()) {
            builder.add(createPass(textureManager, shaderManager, pass));
        }

        return new PostChain(builder.build(), config.internalTargets(), set);
    }

    private static PostPass createPass(TextureManager textureManager, ShaderManager shaderManager, PostChainConfig.Pass pass) throws ShaderManager.CompilationException {
        ResourceLocation resourceLocation = pass.program();
        CompiledShaderProgram compiledShaderProgram = shaderManager.getProgramForLoading(
            new ShaderProgram(resourceLocation, DefaultVertexFormat.POSITION, ShaderDefines.EMPTY)
        );

        for (PostChainConfig.Uniform uniform : pass.uniforms()) {
            String string = uniform.name();
            if (compiledShaderProgram.getUniform(string) == null) {
                throw new ShaderManager.CompilationException("Uniform '" + string + "' does not exist for " + resourceLocation);
            }
        }

        String string2 = resourceLocation.toString();
        PostPass postPass = new PostPass(string2, compiledShaderProgram, pass.outputTarget(), pass.uniforms());

        for (PostChainConfig.Input input : pass.inputs()) {
            switch (input) {
                case PostChainConfig.TextureInput(String string3, ResourceLocation resourceLocation2, int i, int j, boolean bl):
                    AbstractTexture abstractTexture = textureManager.getTexture(resourceLocation2.withPath(stringx -> "textures/effect/" + stringx + ".png"));
                    abstractTexture.setFilter(bl, false);
                    postPass.addInput(new PostPass.TextureInput(string3, abstractTexture, i, j));
                    break;
                case PostChainConfig.TargetInput(String string4, ResourceLocation resourceLocation3, boolean bl2, boolean bl3):
                    postPass.addInput(new PostPass.TargetInput(string4, resourceLocation3, bl2, bl3));
                    break;
                default:
                    throw new MatchException(null, null);
            }
        }

        return postPass;
    }

    public void addToFrame(FrameGraphBuilder frameGraphBuilder, int width, int height, PostChain.TargetBundle targetBundle) {
        Matrix4f matrix4f = new Matrix4f().setOrtho(0.0F, width, 0.0F, height, 0.1F, 1000.0F);
        Map<ResourceLocation, ResourceHandle<RenderTarget>> map = new HashMap<>(this.internalTargets.size() + this.externalTargets.size());

        for (ResourceLocation resourceLocation : this.externalTargets) {
            map.put(resourceLocation, targetBundle.getOrThrow(resourceLocation));
        }

        for (Entry<ResourceLocation, PostChainConfig.InternalTarget> entry : this.internalTargets.entrySet()) {
            ResourceLocation resourceLocation2 = entry.getKey();

            RenderTargetDescriptor renderTargetDescriptor = switch ((PostChainConfig.InternalTarget)entry.getValue()) {
                case PostChainConfig.FixedSizedTarget(int i, int j) -> new RenderTargetDescriptor(i, j, true);
                case PostChainConfig.FullScreenTarget var16 -> new RenderTargetDescriptor(width, height, true);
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
    public void process(RenderTarget target, GraphicsResourceAllocator graphicsResourceAllocator) {
        FrameGraphBuilder frameGraphBuilder = new FrameGraphBuilder();
        PostChain.TargetBundle targetBundle = PostChain.TargetBundle.of(MAIN_TARGET_ID, frameGraphBuilder.importExternal("main", target));
        this.addToFrame(frameGraphBuilder, target.width, target.height, targetBundle);
        frameGraphBuilder.execute(graphicsResourceAllocator);
    }

    public void setUniform(String name, float backgroundBlurriness) {
        for (PostPass postPass : this.passes) {
            postPass.getShader().safeGetUniform(name).set(backgroundBlurriness);
        }
    }

    @Environment(EnvType.CLIENT)
    public interface TargetBundle {
        static PostChain.TargetBundle of(final ResourceLocation id, final ResourceHandle<RenderTarget> handle) {
            return new PostChain.TargetBundle() {
                private ResourceHandle<RenderTarget> handle = handle;

                @Override
                public void replace(ResourceLocation idx, ResourceHandle<RenderTarget> handlex) {
                    if (id.equals(id)) {
                        this.handle = handle;
                    } else {
                        throw new IllegalArgumentException("No target with id " + id);
                    }
                }

                @Nullable
                @Override
                public ResourceHandle<RenderTarget> get(ResourceLocation idx) {
                    return id.equals(id) ? this.handle : null;
                }
            };
        }

        void replace(ResourceLocation id, ResourceHandle<RenderTarget> handle);

        @Nullable
        ResourceHandle<RenderTarget> get(ResourceLocation id);

        default ResourceHandle<RenderTarget> getOrThrow(ResourceLocation id) {
            ResourceHandle<RenderTarget> resourceHandle = this.get(id);
            if (resourceHandle == null) {
                throw new IllegalArgumentException("Missing target with id " + id);
            } else {
                return resourceHandle;
            }
        }
    }
}

