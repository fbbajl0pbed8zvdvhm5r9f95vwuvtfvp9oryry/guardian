package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.Reader;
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
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.GsonHelper;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostChain implements AutoCloseable {
    public static final ResourceLocation MAIN_TARGET_ID = ResourceLocation.withDefaultNamespace("main");
    private final ResourceLocation id;
    private final List<PostPass> passes;
    private final Map<ResourceLocation, PostChainConfig.InternalTarget> internalTargets;
    private final Set<ResourceLocation> externalTargets;
    private float time;

    private PostChain(
        ResourceLocation resourceLocation, List<PostPass> list, Map<ResourceLocation, PostChainConfig.InternalTarget> map, Set<ResourceLocation> set
    ) {
        this.id = resourceLocation;
        this.passes = list;
        this.internalTargets = map;
        this.externalTargets = set;
    }

    public static PostChain load(ResourceProvider resourceProvider, TextureManager textureManager, ResourceLocation resourceLocation, Set<ResourceLocation> set) throws IOException, JsonSyntaxException {
        Resource resource = resourceProvider.getResourceOrThrow(resourceLocation);

        try (Reader reader = resource.openAsReader()) {
            JsonObject jsonObject = GsonHelper.parse(reader);
            PostChainConfig postChainConfig = PostChainConfig.CODEC.parse(JsonOps.INSTANCE, jsonObject).getOrThrow(JsonSyntaxException::new);
            Stream<ResourceLocation> stream = postChainConfig.passes()
                .stream()
                .flatMap(passx -> passx.inputs().stream())
                .flatMap(input -> input.referencedTargets().stream());
            Set<ResourceLocation> set2 = stream.filter(resourceLocationx -> !postChainConfig.internalTargets().containsKey(resourceLocationx))
                .collect(Collectors.toSet());
            Set<ResourceLocation> set3 = Sets.difference(set2, set);
            if (!set3.isEmpty()) {
                throw new ChainedJsonException("Referenced external targets are not available in this context: " + set3);
            }

            Builder<PostPass> builder = ImmutableList.builder();

            for (PostChainConfig.Pass pass : postChainConfig.passes()) {
                builder.add(createPass(resourceProvider, textureManager, pass));
            }

            return new PostChain(resourceLocation, builder.build(), postChainConfig.internalTargets(), set2);
        } catch (Exception exception) {
            ChainedJsonException chainedJsonException = ChainedJsonException.forException(exception);
            chainedJsonException.setFilenameAndFlush(resourceLocation.getPath() + " (" + resource.sourcePackId() + ")");
            throw chainedJsonException;
        }
    }

    private static PostPass createPass(ResourceProvider resourceProvider, TextureManager textureManager, PostChainConfig.Pass pass) throws IOException {
        PostPass postPass = new PostPass(resourceProvider, pass.name(), pass.outputTarget());

        for (PostChainConfig.Input input : pass.inputs()) {
            switch (input) {
                case PostChainConfig.TextureInput(String string, ResourceLocation resourceLocation, int i, int j, boolean bl):
                    ResourceLocation resourceLocation2 = resourceLocation.withPath(stringx -> "textures/effect/" + stringx + ".png");
                    resourceProvider.getResource(resourceLocation2)
                        .orElseThrow(() -> new ChainedJsonException("Texture '" + resourceLocation + "' does not exist"));
                    RenderSystem.setShaderTexture(0, resourceLocation2);
                    textureManager.bindForSetup(resourceLocation2);
                    AbstractTexture abstractTexture = textureManager.getTexture(resourceLocation2);
                    if (bl) {
                        RenderSystem.texParameter(3553, 10241, 9729);
                        RenderSystem.texParameter(3553, 10240, 9729);
                    } else {
                        RenderSystem.texParameter(3553, 10241, 9728);
                        RenderSystem.texParameter(3553, 10240, 9728);
                    }

                    postPass.addInput(new PostPass.TextureInput(string, abstractTexture, i, j));
                    break;
                case PostChainConfig.TargetInput(String string2, ResourceLocation resourceLocation3, boolean bl2, boolean bl3):
                    postPass.addInput(new PostPass.TargetInput(string2, resourceLocation3, bl2, bl3));
                    break;
                default:
                    throw new MatchException(null, null);
            }
        }

        for (PostChainConfig.Uniform uniform : pass.uniforms()) {
            String string3 = uniform.name();
            Uniform uniform2 = postPass.getEffect().getUniform(string3);
            if (uniform2 == null) {
                throw new ChainedJsonException("Uniform '" + string3 + "' does not exist");
            }

            storeUniform(uniform2, uniform.values());
        }

        return postPass;
    }

    private static void storeUniform(Uniform uniform, List<Float> list) {
        switch (list.size()) {
            case 0:
            default:
                break;
            case 1:
                uniform.set(list.getFirst());
                break;
            case 2:
                uniform.set(list.get(0), list.get(1));
                break;
            case 3:
                uniform.set(list.get(0), list.get(1), list.get(2));
                break;
            case 4:
                uniform.set(list.get(0), list.get(1), list.get(2), list.get(3));
        }
    }

    @Override
    public void close() {
        for (PostPass postPass : this.passes) {
            postPass.close();
        }
    }

    public void addToFrame(FrameGraphBuilder frameGraphBuilder, DeltaTracker deltaTracker, int i, int j, PostChain.TargetBundle targetBundle) {
        Matrix4f matrix4f = new Matrix4f().setOrtho(0.0F, i, 0.0F, j, 0.1F, 1000.0F);
        this.time = this.time + deltaTracker.getRealtimeDeltaTicks();

        while (this.time > 20.0F) {
            this.time -= 20.0F;
        }

        Map<ResourceLocation, ResourceHandle<RenderTarget>> map = new HashMap<>(this.internalTargets.size() + this.externalTargets.size());

        for (ResourceLocation resourceLocation : this.externalTargets) {
            map.put(resourceLocation, targetBundle.getOrThrow(resourceLocation));
        }

        for (Entry<ResourceLocation, PostChainConfig.InternalTarget> entry : this.internalTargets.entrySet()) {
            ResourceLocation resourceLocation2 = entry.getKey();

            RenderTargetDescriptor renderTargetDescriptor = switch ((PostChainConfig.InternalTarget)entry.getValue()) {
                case PostChainConfig.FixedSizedTarget(int k, int l) -> new RenderTargetDescriptor(k, l, true);
                case PostChainConfig.FullScreenTarget var17 -> new RenderTargetDescriptor(i, j, true);
                default -> throw new MatchException(null, null);
            };
            map.put(resourceLocation2, frameGraphBuilder.createInternal(resourceLocation2.toString(), renderTargetDescriptor));
        }

        for (PostPass postPass : this.passes) {
            postPass.addToFrame(frameGraphBuilder, map, matrix4f, this.time / 20.0F);
        }

        for (ResourceLocation resourceLocation3 : this.externalTargets) {
            targetBundle.replace(resourceLocation3, map.get(resourceLocation3));
        }
    }

    @Deprecated
    public void process(RenderTarget renderTarget, GraphicsResourceAllocator graphicsResourceAllocator, DeltaTracker deltaTracker) {
        FrameGraphBuilder frameGraphBuilder = new FrameGraphBuilder();
        PostChain.TargetBundle targetBundle = PostChain.TargetBundle.of(MAIN_TARGET_ID, frameGraphBuilder.importExternal("main", renderTarget));
        this.addToFrame(frameGraphBuilder, deltaTracker, renderTarget.width, renderTarget.height, targetBundle);
        frameGraphBuilder.execute(graphicsResourceAllocator);
    }

    public void setUniform(String string, float f) {
        for (PostPass postPass : this.passes) {
            postPass.getEffect().safeGetUniform(string).set(f);
        }
    }

    public final ResourceLocation getId() {
        return this.id;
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

