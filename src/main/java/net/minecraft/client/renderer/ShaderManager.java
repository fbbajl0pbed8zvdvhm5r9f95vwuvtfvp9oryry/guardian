package net.minecraft.client.renderer;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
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
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ShaderManager extends SimplePreparableReloadListener<ShaderManager.Configs> implements AutoCloseable {
    static final Logger LOGGER = LogUtils.getLogger();
    public static final String SHADER_PATH = "shaders";
    public static final String SHADER_INCLUDE_PATH = "shaders/include/";
    private static final FileToIdConverter PROGRAM_ID_CONVERTER = FileToIdConverter.json("shaders");
    private static final FileToIdConverter POST_CHAIN_ID_CONVERTER = FileToIdConverter.json("post_effect");
    public static final int MAX_LOG_LENGTH = 32768;
    final TextureManager textureManager;
    private final Consumer<Exception> recoveryHandler;
    private ShaderManager.CompilationCache compilationCache = new ShaderManager.CompilationCache(ShaderManager.Configs.EMPTY);

    public ShaderManager(TextureManager textureManager, Consumer<Exception> consumer) {
        this.textureManager = textureManager;
        this.recoveryHandler = consumer;
    }

    protected ShaderManager.Configs prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Builder<ResourceLocation, ShaderProgramConfig> builder = ImmutableMap.builder();
        Builder<ShaderManager.ShaderSourceKey, String> builder2 = ImmutableMap.builder();
        Map<ResourceLocation, Resource> map = resourceManager.listResources(
            "shaders", resourceLocation -> isProgram(resourceLocation) || isShader(resourceLocation)
        );

        for (Entry<ResourceLocation, Resource> entry : map.entrySet()) {
            ResourceLocation resourceLocation = entry.getKey();
            CompiledShader.Type type = CompiledShader.Type.byLocation(resourceLocation);
            if (type != null) {
                loadShader(resourceLocation, entry.getValue(), type, map, builder2);
            } else if (isProgram(resourceLocation)) {
                loadProgram(resourceLocation, entry.getValue(), builder);
            }
        }

        Builder<ResourceLocation, PostChainConfig> builder3 = ImmutableMap.builder();

        for (Entry<ResourceLocation, Resource> entry2 : POST_CHAIN_ID_CONVERTER.listMatchingResources(resourceManager).entrySet()) {
            loadPostChain(entry2.getKey(), entry2.getValue(), builder3);
        }

        return new ShaderManager.Configs(builder.build(), builder2.build(), builder3.build());
    }

    private static void loadShader(
        ResourceLocation resourceLocation,
        Resource resource,
        CompiledShader.Type type,
        Map<ResourceLocation, Resource> map,
        Builder<ShaderManager.ShaderSourceKey, String> builder
    ) {
        ResourceLocation resourceLocation2 = type.idConverter().fileToId(resourceLocation);
        GlslPreprocessor glslPreprocessor = createPreprocessor(map, resourceLocation);

        try (Reader reader = resource.openAsReader()) {
            String string = IOUtils.toString(reader);
            builder.put(new ShaderManager.ShaderSourceKey(resourceLocation2, type), String.join("", glslPreprocessor.process(string)));
        } catch (IOException iOException) {
            LOGGER.error("Failed to load shader source at {}", resourceLocation, iOException);
        }
    }

    private static GlslPreprocessor createPreprocessor(final Map<ResourceLocation, Resource> map, ResourceLocation resourceLocation) {
        final ResourceLocation resourceLocation2 = resourceLocation.withPath(FileUtil::getFullResourcePath);
        return new GlslPreprocessor() {
            private final Set<ResourceLocation> importedLocations = new ObjectArraySet<>();

            @Override
            public String applyImport(boolean bl, String string) {
                ResourceLocation resourceLocationx;
                try {
                    if (bl) {
                        resourceLocationx = resourceLocation2.withPath(string2 -> FileUtil.normalizeResourcePath(string2 + string));
                    } else {
                        resourceLocationx = ResourceLocation.parse(string).withPrefix("shaders/include/");
                    }
                } catch (ResourceLocationException resourceLocationException) {
                    ShaderManager.LOGGER.error("Malformed GLSL import {}: {}", string, resourceLocationException.getMessage());
                    return "#error " + resourceLocationException.getMessage();
                }

                if (!this.importedLocations.add(resourceLocationx)) {
                    return null;
                }

                try (Reader reader = map.get(resourceLocationx).openAsReader()) {
                    return IOUtils.toString(reader);
                } catch (IOException iOException) {
                    ShaderManager.LOGGER.error("Could not open GLSL import {}: {}", resourceLocationx, iOException.getMessage());
                    return "#error " + iOException.getMessage();
                }
            }
        };
    }

    private static void loadProgram(ResourceLocation resourceLocation, Resource resource, Builder<ResourceLocation, ShaderProgramConfig> builder) {
        ResourceLocation resourceLocation2 = PROGRAM_ID_CONVERTER.fileToId(resourceLocation);

        try (Reader reader = resource.openAsReader()) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            ShaderProgramConfig shaderProgramConfig = ShaderProgramConfig.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonSyntaxException::new);
            builder.put(resourceLocation2, shaderProgramConfig);
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Failed to parse shader config at {}", resourceLocation, exception);
        }
    }

    private static void loadPostChain(ResourceLocation resourceLocation, Resource resource, Builder<ResourceLocation, PostChainConfig> builder) {
        ResourceLocation resourceLocation2 = POST_CHAIN_ID_CONVERTER.fileToId(resourceLocation);

        try (Reader reader = resource.openAsReader()) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            builder.put(resourceLocation2, PostChainConfig.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonSyntaxException::new));
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Failed to parse post chain at {}", resourceLocation, exception);
        }
    }

    private static boolean isProgram(ResourceLocation resourceLocation) {
        return resourceLocation.getPath().endsWith(".json");
    }

    private static boolean isShader(ResourceLocation resourceLocation) {
        return CompiledShader.Type.byLocation(resourceLocation) != null || resourceLocation.getPath().endsWith(".glsl");
    }

    protected void apply(ShaderManager.Configs configs, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        ShaderManager.CompilationCache compilationCache = new ShaderManager.CompilationCache(configs);
        Map<ShaderProgram, ShaderManager.CompilationException> map = new HashMap<>();
        List<ShaderProgram> list = new ArrayList<>(CoreShaders.getProgramsToPreload());

        for (PostChainConfig postChainConfig : configs.postChains.values()) {
            for (PostChainConfig.Pass pass : postChainConfig.passes()) {
                list.add(pass.program());
            }
        }

        for (ShaderProgram shaderProgram : list) {
            try {
                compilationCache.programs.put(shaderProgram, Optional.of(compilationCache.compileProgram(shaderProgram)));
            } catch (ShaderManager.CompilationException compilationException) {
                map.put(shaderProgram, compilationException);
            }
        }

        if (!map.isEmpty()) {
            compilationCache.close();
            throw new RuntimeException(
                "Failed to load required shader programs:\n"
                    + map.entrySet().stream().map(entry -> " - " + entry.getKey() + ": " + entry.getValue().getMessage()).collect(Collectors.joining("\n"))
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

    public void preloadForStartup(ResourceProvider resourceProvider, ShaderProgram... shaderPrograms) throws IOException, ShaderManager.CompilationException {
        for (ShaderProgram shaderProgram : shaderPrograms) {
            Resource resource = resourceProvider.getResourceOrThrow(PROGRAM_ID_CONVERTER.idToFile(shaderProgram.configId()));

            try (Reader reader = resource.openAsReader()) {
                JsonElement jsonElement = JsonParser.parseReader(reader);
                ShaderProgramConfig shaderProgramConfig = ShaderProgramConfig.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonSyntaxException::new);
                ShaderDefines shaderDefines = shaderProgramConfig.defines().withOverrides(shaderProgram.defines());
                CompiledShader compiledShader = this.preloadShader(resourceProvider, shaderProgramConfig.vertex(), CompiledShader.Type.VERTEX, shaderDefines);
                CompiledShader compiledShader2 = this.preloadShader(
                    resourceProvider, shaderProgramConfig.fragment(), CompiledShader.Type.FRAGMENT, shaderDefines
                );
                CompiledShaderProgram compiledShaderProgram = linkProgram(shaderProgram, shaderProgramConfig, compiledShader, compiledShader2);
                this.compilationCache.programs.put(shaderProgram, Optional.of(compiledShaderProgram));
            }
        }
    }

    private CompiledShader preloadShader(
        ResourceProvider resourceProvider, ResourceLocation resourceLocation, CompiledShader.Type type, ShaderDefines shaderDefines
    ) throws IOException, ShaderManager.CompilationException {
        ResourceLocation resourceLocation2 = type.idConverter().idToFile(resourceLocation);

        CompiledShader var10;
        try (Reader reader = resourceProvider.getResourceOrThrow(resourceLocation2).openAsReader()) {
            String string = IOUtils.toString(reader);
            String string2 = GlslPreprocessor.injectDefines(string, shaderDefines);
            CompiledShader compiledShader = CompiledShader.compile(resourceLocation, type, string2);
            this.compilationCache.shaders.put(new ShaderManager.ShaderCompilationKey(resourceLocation, type, shaderDefines), compiledShader);
            var10 = compiledShader;
        }

        return var10;
    }

    @Nullable
    public CompiledShaderProgram getProgram(ShaderProgram shaderProgram) {
        try {
            return this.compilationCache.getOrCompileProgram(shaderProgram);
        } catch (ShaderManager.CompilationException compilationException) {
            LOGGER.error("Failed to load shader program: {}", shaderProgram, compilationException);
            this.compilationCache.programs.put(shaderProgram, Optional.empty());
            this.tryTriggerRecovery(compilationException);
            return null;
        }
    }

    public CompiledShaderProgram getProgramForLoading(ShaderProgram shaderProgram) throws ShaderManager.CompilationException {
        CompiledShaderProgram compiledShaderProgram = this.compilationCache.getOrCompileProgram(shaderProgram);
        if (compiledShaderProgram == null) {
            throw new ShaderManager.CompilationException("Shader '" + shaderProgram + "' could not be found");
        } else {
            return compiledShaderProgram;
        }
    }

    static CompiledShaderProgram linkProgram(
        ShaderProgram shaderProgram, ShaderProgramConfig shaderProgramConfig, CompiledShader compiledShader, CompiledShader compiledShader2
    ) throws ShaderManager.CompilationException {
        CompiledShaderProgram compiledShaderProgram = CompiledShaderProgram.link(compiledShader, compiledShader2, shaderProgram.vertexFormat());
        compiledShaderProgram.setupUniforms(shaderProgramConfig.uniforms(), shaderProgramConfig.samplers());
        return compiledShaderProgram;
    }

    @Nullable
    public PostChain getPostChain(ResourceLocation resourceLocation, Set<ResourceLocation> set) {
        try {
            return this.compilationCache.getOrLoadPostChain(resourceLocation, set);
        } catch (ShaderManager.CompilationException compilationException) {
            LOGGER.error("Failed to load post chain: {}", resourceLocation, compilationException);
            this.compilationCache.postChains.put(resourceLocation, Optional.empty());
            this.tryTriggerRecovery(compilationException);
            return null;
        }
    }

    @Override
    public void close() {
        this.compilationCache.close();
    }

    @Environment(EnvType.CLIENT)
    class CompilationCache implements AutoCloseable {
        private final ShaderManager.Configs configs;
        final Map<ShaderProgram, Optional<CompiledShaderProgram>> programs = new HashMap<>();
        final Map<ShaderManager.ShaderCompilationKey, CompiledShader> shaders = new HashMap<>();
        final Map<ResourceLocation, Optional<PostChain>> postChains = new HashMap<>();
        boolean triggeredRecovery;

        CompilationCache(final ShaderManager.Configs configs) {
            this.configs = configs;
        }

        @Nullable
        public CompiledShaderProgram getOrCompileProgram(ShaderProgram shaderProgram) throws ShaderManager.CompilationException {
            Optional<CompiledShaderProgram> optional = this.programs.get(shaderProgram);
            if (optional != null) {
                return optional.orElse(null);
            }

            CompiledShaderProgram compiledShaderProgram = this.compileProgram(shaderProgram);
            this.programs.put(shaderProgram, Optional.of(compiledShaderProgram));
            return compiledShaderProgram;
        }

        CompiledShaderProgram compileProgram(ShaderProgram shaderProgram) throws ShaderManager.CompilationException {
            ShaderProgramConfig shaderProgramConfig = this.configs.programs.get(shaderProgram.configId());
            if (shaderProgramConfig == null) {
                throw new ShaderManager.CompilationException("Could not find program with id: " + shaderProgram.configId());
            }

            ShaderDefines shaderDefines = shaderProgramConfig.defines().withOverrides(shaderProgram.defines());
            CompiledShader compiledShader = this.getOrCompileShader(shaderProgramConfig.vertex(), CompiledShader.Type.VERTEX, shaderDefines);
            CompiledShader compiledShader2 = this.getOrCompileShader(shaderProgramConfig.fragment(), CompiledShader.Type.FRAGMENT, shaderDefines);
            return ShaderManager.linkProgram(shaderProgram, shaderProgramConfig, compiledShader, compiledShader2);
        }

        private CompiledShader getOrCompileShader(ResourceLocation resourceLocation, CompiledShader.Type type, ShaderDefines shaderDefines) throws ShaderManager.CompilationException {
            ShaderManager.ShaderCompilationKey shaderCompilationKey = new ShaderManager.ShaderCompilationKey(resourceLocation, type, shaderDefines);
            CompiledShader compiledShader = this.shaders.get(shaderCompilationKey);
            if (compiledShader == null) {
                compiledShader = this.compileShader(shaderCompilationKey);
                this.shaders.put(shaderCompilationKey, compiledShader);
            }

            return compiledShader;
        }

        private CompiledShader compileShader(ShaderManager.ShaderCompilationKey shaderCompilationKey) throws ShaderManager.CompilationException {
            String string = this.configs.shaderSources.get(new ShaderManager.ShaderSourceKey(shaderCompilationKey.id, shaderCompilationKey.type));
            if (string == null) {
                throw new ShaderManager.CompilationException("Could not find shader: " + shaderCompilationKey);
            }

            String string2 = GlslPreprocessor.injectDefines(string, shaderCompilationKey.defines);
            return CompiledShader.compile(shaderCompilationKey.id, shaderCompilationKey.type, string2);
        }

        @Nullable
        public PostChain getOrLoadPostChain(ResourceLocation resourceLocation, Set<ResourceLocation> set) throws ShaderManager.CompilationException {
            Optional<PostChain> optional = this.postChains.get(resourceLocation);
            if (optional != null) {
                return optional.orElse(null);
            }

            PostChain postChain = this.loadPostChain(resourceLocation, set);
            this.postChains.put(resourceLocation, Optional.of(postChain));
            return postChain;
        }

        private PostChain loadPostChain(ResourceLocation resourceLocation, Set<ResourceLocation> set) throws ShaderManager.CompilationException {
            PostChainConfig postChainConfig = this.configs.postChains.get(resourceLocation);
            if (postChainConfig == null) {
                throw new ShaderManager.CompilationException("Could not find post chain with id: " + resourceLocation);
            } else {
                return PostChain.load(postChainConfig, ShaderManager.this.textureManager, ShaderManager.this, set);
            }
        }

        @Override
        public void close() {
            RenderSystem.assertOnRenderThread();
            this.programs.values().forEach(optional -> optional.ifPresent(CompiledShaderProgram::close));
            this.shaders.values().forEach(CompiledShader::close);
            this.programs.clear();
            this.shaders.clear();
            this.postChains.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class CompilationException extends Exception {
        public CompilationException(String string) {
            super(string);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Configs(
        Map<ResourceLocation, ShaderProgramConfig> programs,
        Map<ShaderManager.ShaderSourceKey, String> shaderSources,
        Map<ResourceLocation, PostChainConfig> postChains
    ) {
        public static final ShaderManager.Configs EMPTY = new ShaderManager.Configs(Map.of(), Map.of(), Map.of());
    }

    @Environment(EnvType.CLIENT)
    record ShaderCompilationKey(ResourceLocation id, CompiledShader.Type type, ShaderDefines defines) {
        @Override
        public String toString() {
            String string = this.id + " (" + this.type + ")";
            return !this.defines.isEmpty() ? string + " with " + this.defines : string;
        }
    }

    @Environment(EnvType.CLIENT)
    record ShaderSourceKey(ResourceLocation id, CompiledShader.Type type) {
        @Override
        public String toString() {
            return this.id + " (" + this.type + ")";
        }
    }
}

