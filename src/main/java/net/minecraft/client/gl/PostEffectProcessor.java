package net.minecraft.client.gl;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.platform.GlConst;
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
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.Handle;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidHierarchicalFileException;
import net.minecraft.util.JsonHelper;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostEffectProcessor implements AutoCloseable {
    public static final Identifier MAIN = Identifier.ofVanilla("main");
    private final Identifier id;
    private final List<PostEffectPass> passes;
    private final Map<Identifier, PostEffectPipeline.Targets> internalTargets;
    private final Set<Identifier> externalTargets;
    private float time;

    private PostEffectProcessor(
        Identifier id, List<PostEffectPass> passes, Map<Identifier, PostEffectPipeline.Targets> internalTargets, Set<Identifier> externalTargets
    ) {
        this.id = id;
        this.passes = passes;
        this.internalTargets = internalTargets;
        this.externalTargets = externalTargets;
    }

    public static PostEffectProcessor parseEffect(
        ResourceFactory resourceFactory, TextureManager textureManager, Identifier id, Set<Identifier> availableExternalTargets
    ) throws IOException, JsonSyntaxException {
        Resource resource = resourceFactory.getResourceOrThrow(id);

        try (Reader reader = resource.getReader()) {
            JsonObject jsonObject = JsonHelper.deserialize(reader);
            PostEffectPipeline postEffectPipeline = PostEffectPipeline.CODEC.parse(JsonOps.INSTANCE, jsonObject).getOrThrow(JsonSyntaxException::new);
            Stream<Identifier> stream = postEffectPipeline.passes()
                .stream()
                .flatMap(passx -> passx.inputs().stream())
                .flatMap(input -> input.getTargetId().stream());
            Set<Identifier> set = stream.filter(identifier -> !postEffectPipeline.internalTargets().containsKey(identifier)).collect(Collectors.toSet());
            Set<Identifier> set2 = Sets.difference(set, availableExternalTargets);
            if (!set2.isEmpty()) {
                throw new InvalidHierarchicalFileException("Referenced external targets are not available in this context: " + set2);
            }

            Builder<PostEffectPass> builder = ImmutableList.builder();

            for (PostEffectPipeline.Pass pass : postEffectPipeline.passes()) {
                builder.add(parsePass(resourceFactory, textureManager, pass));
            }

            return new PostEffectProcessor(id, builder.build(), postEffectPipeline.internalTargets(), set);
        } catch (Exception exception) {
            InvalidHierarchicalFileException invalidHierarchicalFileException = InvalidHierarchicalFileException.wrap(exception);
            invalidHierarchicalFileException.addInvalidFile(id.getPath() + " (" + resource.getPackId() + ")");
            throw invalidHierarchicalFileException;
        }
    }

    private static PostEffectPass parsePass(ResourceFactory resourceFactory, TextureManager textureManager, PostEffectPipeline.Pass pass) throws IOException {
        PostEffectPass postEffectPass = new PostEffectPass(resourceFactory, pass.name(), pass.outputTarget());

        for (PostEffectPipeline.Input input : pass.inputs()) {
            switch (input) {
                case PostEffectPipeline.TextureSampler(String string, Identifier identifier, int i, int j, boolean bl):
                    Identifier identifier2 = identifier.withPath(name -> "textures/effect/" + name + ".png");
                    resourceFactory.getResource(identifier2)
                        .orElseThrow(() -> new InvalidHierarchicalFileException("Texture '" + identifier + "' does not exist"));
                    RenderSystem.setShaderTexture(0, identifier2);
                    textureManager.bindTexture(identifier2);
                    AbstractTexture abstractTexture = textureManager.getTexture(identifier2);
                    if (bl) {
                        RenderSystem.texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, GlConst.GL_LINEAR);
                        RenderSystem.texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_LINEAR);
                    } else {
                        RenderSystem.texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, GlConst.GL_NEAREST);
                        RenderSystem.texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_NEAREST);
                    }

                    postEffectPass.addSampler(new PostEffectPass.TextureSampler(string, abstractTexture, i, j));
                    break;
                case PostEffectPipeline.TargetSampler(String string2, Identifier identifier3, boolean bl2, boolean bl3):
                    postEffectPass.addSampler(new PostEffectPass.TargetSampler(string2, identifier3, bl2, bl3));
                    break;
                default:
                    throw new MatchException(null, null);
            }
        }

        for (PostEffectPipeline.Uniform uniform : pass.uniforms()) {
            String string3 = uniform.name();
            GlUniform glUniform = postEffectPass.getProgram().getUniformByName(string3);
            if (glUniform == null) {
                throw new InvalidHierarchicalFileException("Uniform '" + string3 + "' does not exist");
            }

            setUniform(glUniform, uniform.values());
        }

        return postEffectPass;
    }

    private static void setUniform(GlUniform uniform, List<Float> elements) {
        switch (elements.size()) {
            case 0:
            default:
                break;
            case 1:
                uniform.set(elements.getFirst());
                break;
            case 2:
                uniform.set(elements.get(0), elements.get(1));
                break;
            case 3:
                uniform.set(elements.get(0), elements.get(1), elements.get(2));
                break;
            case 4:
                uniform.setAndFlip(elements.get(0), elements.get(1), elements.get(2), elements.get(3));
        }
    }

    @Override
    public void close() {
        for (PostEffectPass postEffectPass : this.passes) {
            postEffectPass.close();
        }
    }

    public void method_62234(FrameGraphBuilder frameGraphBuilder, RenderTickCounter renderTickCounter, int i, int j, PostEffectProcessor.FramebufferSet set) {
        Matrix4f matrix4f = new Matrix4f().setOrtho(0.0F, i, 0.0F, j, 0.1F, 1000.0F);
        this.time = this.time + renderTickCounter.getLastDuration();

        while (this.time > 20.0F) {
            this.time -= 20.0F;
        }

        Map<Identifier, Handle<Framebuffer>> map = new HashMap<>(this.internalTargets.size() + this.externalTargets.size());

        for (Identifier identifier : this.externalTargets) {
            map.put(identifier, set.getOrThrow(identifier));
        }

        for (Entry<Identifier, PostEffectPipeline.Targets> entry : this.internalTargets.entrySet()) {
            Identifier identifier2 = entry.getKey();

            SimpleFramebufferFactory simpleFramebufferFactory = switch ((PostEffectPipeline.Targets)entry.getValue()) {
                case PostEffectPipeline.CustomSized(int k, int l) -> new SimpleFramebufferFactory(k, l, true);
                case PostEffectPipeline.ScreenSized var17 -> new SimpleFramebufferFactory(i, j, true);
                default -> throw new MatchException(null, null);
            };
            map.put(identifier2, frameGraphBuilder.method_61912(identifier2.toString(), simpleFramebufferFactory));
        }

        for (PostEffectPass postEffectPass : this.passes) {
            postEffectPass.method_62255(frameGraphBuilder, map, matrix4f, this.time / 20.0F);
        }

        for (Identifier identifier3 : this.externalTargets) {
            set.set(identifier3, map.get(identifier3));
        }
    }

    @Deprecated
    public void render(Framebuffer framebuffer, ObjectAllocator objectAllocator, RenderTickCounter renderTickCounter) {
        FrameGraphBuilder frameGraphBuilder = new FrameGraphBuilder();
        PostEffectProcessor.FramebufferSet framebufferSet = PostEffectProcessor.FramebufferSet.singleton(
            MAIN, frameGraphBuilder.createObjectNode("main", framebuffer)
        );
        this.method_62234(frameGraphBuilder, renderTickCounter, framebuffer.textureWidth, framebuffer.textureHeight, framebufferSet);
        frameGraphBuilder.method_61909(objectAllocator);
    }

    public void setUniforms(String name, float value) {
        for (PostEffectPass postEffectPass : this.passes) {
            postEffectPass.getProgram().getUniformByNameOrDummy(name).set(value);
        }
    }

    public final Identifier method_62231() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public interface FramebufferSet {
        static PostEffectProcessor.FramebufferSet singleton(final Identifier id, final Handle<Framebuffer> framebuffer) {
            return new PostEffectProcessor.FramebufferSet() {
                private Handle<Framebuffer> framebuffer = framebuffer;

                @Override
                public void set(Identifier idx, Handle<Framebuffer> framebufferx) {
                    if (id.equals(id)) {
                        this.framebuffer = framebuffer;
                    } else {
                        throw new IllegalArgumentException("No target with id " + id);
                    }
                }

                @Nullable
                @Override
                public Handle<Framebuffer> get(Identifier idx) {
                    return id.equals(id) ? this.framebuffer : null;
                }
            };
        }

        void set(Identifier id, Handle<Framebuffer> framebuffer);

        @Nullable
        Handle<Framebuffer> get(Identifier id);

        default Handle<Framebuffer> getOrThrow(Identifier id) {
            Handle<Framebuffer> handle = this.get(id);
            if (handle == null) {
                throw new IllegalArgumentException("Missing target with id " + id);
            } else {
                return handle;
            }
        }
    }
}

