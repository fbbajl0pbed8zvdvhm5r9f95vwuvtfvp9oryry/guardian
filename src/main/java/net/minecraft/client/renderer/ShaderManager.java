package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.FileUtil;
import net.minecraft.ResourceLocationException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ShaderManager extends SimplePreparableReloadListener<ShaderManager.Configs> implements AutoCloseable {
    static final Logger LOGGER = LogUtils.getLogger();
    public static final int MAX_LOG_LENGTH = 32768;
    public static final String SHADER_PATH = "shaders";
    private static final String SHADER_INCLUDE_PATH = "shaders/include/";
    private static final FileToIdConverter POST_CHAIN_ID_CONVERTER = FileToIdConverter.json("post_effect");
    final TextureManager textureManager;
    private final Consumer<Exception> recoveryHandler;
    private ShaderManager.CompilationCache compilationCache = new ShaderManager.CompilationCache(ShaderManager.Configs.EMPTY);
    final CachedOrthoProjectionMatrixBuffer postChainProjectionMatrixBuffer = new CachedOrthoProjectionMatrixBuffer("post", 0.1F, 1000.0F, false);

    public ShaderManager(TextureManager textureManager, Consumer<Exception> recoveryHandler) {
        this.textureManager = textureManager;
        this.recoveryHandler = recoveryHandler;
    }

    /**
     * Performs any reloading that can be done off-thread, such as file IO
     */
    protected ShaderManager.Configs prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        Builder<ShaderManager.ShaderSourceKey, String> builder = ImmutableMap.builder();
        Map<ResourceLocation, Resource> map = resourceManager.listResources("shaders", ShaderManager::isShader);

        for (Entry<ResourceLocation, Resource> entry : map.entrySet()) {
            ResourceLocation resourceLocation = entry.getKey();
            ShaderType shaderType = ShaderType.byLocation(resourceLocation);
            if (shaderType != null) {
                loadShader(resourceLocation, entry.getValue(), shaderType, map, builder);
            }
        }

        Builder<ResourceLocation, PostChainConfig> builder2 = ImmutableMap.builder();

        for (Entry<ResourceLocation, Resource> entry2 : POST_CHAIN_ID_CONVERTER.listMatchingResources(resourceManager).entrySet()) {
            loadPostChain(entry2.getKey(), entry2.getValue(), builder2);
        }

        return new ShaderManager.Configs(builder.build(), builder2.build());
    }

    private static void loadShader(
        ResourceLocation location,
        Resource shader,
        ShaderType type,
        Map<ResourceLocation, Resource> shaderResources,
        Builder<ShaderManager.ShaderSourceKey, String> output
    ) {
        ResourceLocation resourceLocation = type.idConverter().fileToId(location);
        GlslPreprocessor glslPreprocessor = createPreprocessor(shaderResources, location);

        try (Reader reader = shader.openAsReader()) {
            String string = IOUtils.toString(reader);
            output.put(new ShaderManager.ShaderSourceKey(resourceLocation, type), String.join("", glslPreprocessor.process(string)));
        } catch (IOException iOException) {
            LOGGER.error("Failed to load shader source at {}", location, iOException);
        }
    }

    private static GlslPreprocessor createPreprocessor(final Map<ResourceLocation, Resource> shaderResources, ResourceLocation shaderLocation) {
        final ResourceLocation resourceLocation = shaderLocation.withPath(FileUtil::getFullResourcePath);
        return new GlslPreprocessor() {
            private final Set<ResourceLocation> importedLocations = new ObjectArraySet<>();

            @Override
            public String applyImport(boolean useFullPath, String directory) {
                ResourceLocation resourceLocationx;
                try {
                    if (useFullPath) {
                        resourceLocationx = resourceLocation.withPath(string2 -> FileUtil.normalizeResourcePath(string2 + directory));
                    } else {
                        resourceLocationx = ResourceLocation.parse(directory).withPrefix("shaders/include/");
                    }
                } catch (ResourceLocationException resourceLocationException) {
                    ShaderManager.LOGGER.error("Malformed GLSL import {}: {}", directory, resourceLocationException.getMessage());
                    return "#error " + resourceLocationException.getMessage();
                }

                if (!this.importedLocations.add(resourceLocationx)) {
                    return null;
                }

                try (Reader reader = shaderResources.get(resourceLocationx).openAsReader()) {
                    return IOUtils.toString(reader);
                } catch (IOException iOException) {
                    ShaderManager.LOGGER.error("Could not open GLSL import {}: {}", resourceLocationx, iOException.getMessage());
                    return "#error " + iOException.getMessage();
                }
            }
        };
    }

    private static void loadPostChain(ResourceLocation location, Resource postChain, Builder<ResourceLocation, PostChainConfig> output) {
        ResourceLocation resourceLocation = POST_CHAIN_ID_CONVERTER.fileToId(location);

        try (Reader reader = postChain.openAsReader()) {
            JsonElement jsonElement = StrictJsonParser.parse(reader);
            output.put(resourceLocation, PostChainConfig.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonSyntaxException::new));
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Failed to parse post chain at {}", location, exception);
        }
    }

    private static boolean isShader(ResourceLocation location) {
        return ShaderType.byLocation(location) != null || location.getPath().endsWith(".glsl");
    }

    protected void apply(ShaderManager.Configs object, ResourceManager resourceManager, ProfilerFiller profiler) {
        ShaderManager.CompilationCache compilationCache = new ShaderManager.CompilationCache(object);
        Set<RenderPipeline> set = new HashSet<>(RenderPipelines.getStaticPipelines());
        List<ResourceLocation> list = new ArrayList<>();
        GpuDevice gpuDevice = RenderSystem.getDevice();
        gpuDevice.clearPipelineCache();

        for (RenderPipeline renderPipeline : set) {
            CompiledRenderPipeline compiledRenderPipeline = gpuDevice.precompilePipeline(renderPipeline, compilationCache::getShaderSource);
            if (!compiledRenderPipeline.isValid()) {
                list.add(renderPipeline.getLocation());
            }
        }

        if (!list.isEmpty()) {
            gpuDevice.clearPipelineCache();
            throw new RuntimeException(
                "Failed to load required shader programs:\n"
                    + list.stream().map(resourceLocation -> " - " + resourceLocation).collect(Collectors.joining("\n"))
            );
        }

        this.compilationCache.close();
        this.compilationCache = compilationCache;
    }

    @Override
    public String getName() {
        return "Shader Loader";
    }

    private void tryTriggerRecovery(Exception exception) {
        if (!this.compilationCache.triggeredRecovery) {
            this.recoveryHandler.accept(exception);
            this.compilationCache.triggeredRecovery = true;
        }
    }

    @Nullable
    public PostChain getPostChain(ResourceLocation id, Set<ResourceLocation> externalTargets) {
        try {
            return this.compilationCache.getOrLoadPostChain(id, externalTargets);
        } catch (ShaderManager.CompilationException compilationException) {
            LOGGER.error("Failed to load post chain: {}", id, compilationException);
            this.compilationCache.postChains.put(id, Optional.empty());
            this.tryTriggerRecovery(compilationException);
            return null;
        }
    }

    @Override
    public void close() {
        this.compilationCache.close();
        this.postChainProjectionMatrixBuffer.close();
    }

    public String getShader(ResourceLocation id, ShaderType type) {
        return this.compilationCache.getShaderSource(id, type);
    }

    @Environment(EnvType.CLIENT)
    class CompilationCache implements AutoCloseable {
        private final ShaderManager.Configs configs;
        final Map<ResourceLocation, Optional<PostChain>> postChains = new HashMap<>();
        boolean triggeredRecovery;

        CompilationCache(final ShaderManager.Configs configs) {
            this.configs = configs;
        }

        @Nullable
        public PostChain getOrLoadPostChain(ResourceLocation name, Set<ResourceLocation> externalTargets) throws ShaderManager.CompilationException {
            Optional<PostChain> optional = this.postChains.get(name);
            if (optional != null) {
                return optional.orElse(null);
            }

            PostChain postChain = this.loadPostChain(name, externalTargets);
            this.postChains.put(name, Optional.of(postChain));
            return postChain;
        }

        private PostChain loadPostChain(ResourceLocation name, Set<ResourceLocation> externalTargets) throws ShaderManager.CompilationException {
            PostChainConfig postChainConfig = this.configs.postChains.get(name);
            if (postChainConfig == null) {
                throw new ShaderManager.CompilationException("Could not find post chain with id: " + name);
            } else {
                return PostChain.load(
                    postChainConfig, ShaderManager.this.textureManager, externalTargets, name, ShaderManager.this.postChainProjectionMatrixBuffer
                );
            }
        }

        @Override
        public void close() {
            this.postChains.values().forEach(program -> program.ifPresent(PostChain::close));
            this.postChains.clear();
        }

        public String getShaderSource(ResourceLocation id, ShaderType type) {
            return this.configs.shaderSources.get(new ShaderManager.ShaderSourceKey(id, type));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class CompilationException extends Exception {
        public CompilationException(String message) {
            super(message);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Configs(Map<ShaderManager.ShaderSourceKey, String> shaderSources, Map<ResourceLocation, PostChainConfig> postChains) {
        public static final ShaderManager.Configs EMPTY = new ShaderManager.Configs(Map.of(), Map.of());
    }

    @Environment(EnvType.CLIENT)
    record ShaderSourceKey(ResourceLocation id, ShaderType type) {
        @Override
        public String toString() {
            return this.id + " (" + this.type + ")";
        }
    }
}

