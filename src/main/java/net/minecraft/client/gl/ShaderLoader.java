package net.minecraft.client.gl;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SinglePreparationResourceReloader;
import net.minecraft.util.Identifier;
import net.minecraft.util.InvalidIdentifierException;
import net.minecraft.util.path.PathUtil;
import net.minecraft.util.profiler.Profiler;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ShaderLoader extends SinglePreparationResourceReloader<ShaderLoader.Definitions> implements AutoCloseable {
    static final Logger LOGGER = LogUtils.getLogger();
    public static final int field_53936 = 32768;
    public static final String SHADERS_PATH = "shaders";
    private static final String INCLUDE_PATH = "shaders/include/";
    private static final ResourceFinder POST_EFFECT_FINDER = ResourceFinder.json("post_effect");
    final TextureManager textureManager;
    private final Consumer<Exception> onError;
    private ShaderLoader.Cache cache = new ShaderLoader.Cache(ShaderLoader.Definitions.EMPTY);

    public ShaderLoader(TextureManager textureManager, Consumer<Exception> onError) {
        this.textureManager = textureManager;
        this.onError = onError;
    }

    protected ShaderLoader.Definitions prepare(ResourceManager resourceManager, Profiler profiler) {
        Builder<ShaderLoader.ShaderSourceKey, String> builder = ImmutableMap.builder();
        Map<Identifier, Resource> map = resourceManager.findResources("shaders", ShaderLoader::isShaderSource);

        for (Entry<Identifier, Resource> entry : map.entrySet()) {
            Identifier identifier = entry.getKey();
            CompiledShader.Type type = CompiledShader.Type.fromId(identifier);
            if (type != null) {
                loadShaderSource(identifier, entry.getValue(), type, map, builder);
            }
        }

        Builder<Identifier, PostEffectPipeline> builder2 = ImmutableMap.builder();

        for (Entry<Identifier, Resource> entry2 : POST_EFFECT_FINDER.findResources(resourceManager).entrySet()) {
            loadPostEffect(entry2.getKey(), entry2.getValue(), builder2);
        }

        return new ShaderLoader.Definitions(builder.build(), builder2.build());
    }

    private static void loadShaderSource(
        Identifier id,
        Resource resource,
        CompiledShader.Type type,
        Map<Identifier, Resource> allResources,
        Builder<ShaderLoader.ShaderSourceKey, String> builder
    ) {
        Identifier identifier = type.createFinder().toResourceId(id);
        GlImportProcessor glImportProcessor = createImportProcessor(allResources, id);

        try (Reader reader = resource.getReader()) {
            String string = IOUtils.toString(reader);
            builder.put(new ShaderLoader.ShaderSourceKey(identifier, type), String.join("", glImportProcessor.readSource(string)));
        } catch (IOException iOException) {
            LOGGER.error("Failed to load shader source at {}", id, iOException);
        }
    }

    private static GlImportProcessor createImportProcessor(final Map<Identifier, Resource> allResources, Identifier id) {
        final Identifier identifier = id.withPath(PathUtil::getPosixFullPath);
        return new GlImportProcessor() {
            private final Set<Identifier> processed = new ObjectArraySet<>();

            @Override
            public String loadImport(boolean inline, String name) {
                Identifier identifierx;
                try {
                    if (inline) {
                        identifierx = identifier.withPath(path -> PathUtil.normalizeToPosix(path + name));
                    } else {
                        identifierx = Identifier.of(name).withPrefixedPath("shaders/include/");
                    }
                } catch (InvalidIdentifierException invalidIdentifierException) {
                    ShaderLoader.LOGGER.error("Malformed GLSL import {}: {}", name, invalidIdentifierException.getMessage());
                    return "#error " + invalidIdentifierException.getMessage();
                }

                if (!this.processed.add(identifierx)) {
                    return null;
                }

                try (Reader reader = allResources.get(identifierx).getReader()) {
                    return IOUtils.toString(reader);
                } catch (IOException iOException) {
                    ShaderLoader.LOGGER.error("Could not open GLSL import {}: {}", identifierx, iOException.getMessage());
                    return "#error " + iOException.getMessage();
                }
            }
        };
    }

    private static void loadPostEffect(Identifier id, Resource resource, Builder<Identifier, PostEffectPipeline> builder) {
        Identifier identifier = POST_EFFECT_FINDER.toResourceId(id);

        try (Reader reader = resource.getReader()) {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            builder.put(identifier, PostEffectPipeline.CODEC.parse(JsonOps.INSTANCE, jsonElement).getOrThrow(JsonSyntaxException::new));
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Failed to parse post chain at {}", id, exception);
        }
    }

    private static boolean isShaderSource(Identifier id) {
        return CompiledShader.Type.fromId(id) != null || id.getPath().endsWith(".glsl");
    }

    protected void apply(ShaderLoader.Definitions definitions, ResourceManager resourceManager, Profiler profiler) {
        ShaderLoader.Cache cache = new ShaderLoader.Cache(definitions);
        Set<ShaderProgramLayer> set = new HashSet<>(ShaderProgramLayers.getPrograms());
        Map<ShaderProgramLayer, ShaderLoader.LoadException> map = new HashMap<>();

        for (ShaderProgramLayer shaderProgramLayer : set) {
            try {
                cache.shaderPrograms.put(shaderProgramLayer.getId(), Optional.of(cache.loadProgram(shaderProgramLayer)));
            } catch (ShaderLoader.LoadException loadException) {
                map.put(shaderProgramLayer, loadException);
            }
        }

        if (!map.isEmpty()) {
            cache.close();
            throw new RuntimeException(
                "Failed to load required shader programs:\n"
                    + map.entrySet().stream().map(entry -> " - " + entry.getKey() + ": " + entry.getValue().getMessage()).collect(Collectors.joining("\n"))
            );
        }

        this.cache.close();
        this.cache = cache;
    }

    @Override
    public String getName() {
        return "Shader Loader";
    }

    private void handleError(Exception exception) {
        if (!this.cache.errorHandled) {
            this.onError.accept(exception);
            this.cache.errorHandled = true;
        }
    }

    public void preload(ResourceFactory factory, ShaderProgramLayer... keys) throws IOException, ShaderLoader.LoadException {
        for (ShaderProgramLayer shaderProgramLayer : keys) {
            Defines defines = shaderProgramLayer.getDefs();
            CompiledShader compiledShader = this.compileShader(factory, shaderProgramLayer.getVerticies(), CompiledShader.Type.VERTEX, defines);
            CompiledShader compiledShader2 = this.compileShader(factory, shaderProgramLayer.getPass(), CompiledShader.Type.FRAGMENT, defines);
            ShaderProgram shaderProgram = createProgram(shaderProgramLayer, compiledShader, compiledShader2);
            this.cache.shaderPrograms.put(shaderProgramLayer.getId(), Optional.of(shaderProgram));
        }
    }

    private CompiledShader compileShader(ResourceFactory factory, Identifier id, CompiledShader.Type type, Defines defines) throws IOException, ShaderLoader.LoadException {
        Identifier identifier = type.createFinder().toResourcePath(id);

        try (Reader reader = factory.getResourceOrThrow(identifier).getReader()) {
            String string = IOUtils.toString(reader);
            String string2 = GlImportProcessor.addDefines(string, defines);
            CompiledShader compiledShader = CompiledShader.compile(id, type, string2);
            this.cache.compiledShaders.put(new ShaderLoader.ShaderKey(id, type, defines), compiledShader);
            return compiledShader;
        }
    }

    @Nullable
    public ShaderProgram getOrCreateProgram(ShaderProgramLayer key) {
        try {
            return this.cache.getOrLoadProgram(key);
        } catch (ShaderLoader.LoadException loadException) {
            LOGGER.error("Failed to load shader program: {}", key, loadException);
            this.cache.shaderPrograms.put(key.getId(), Optional.empty());
            this.handleError(loadException);
            return null;
        }
    }

    public ShaderProgram getProgramToLoad(ShaderProgramLayer key) throws ShaderLoader.LoadException {
        ShaderProgram shaderProgram = this.cache.getOrLoadProgram(key);
        if (shaderProgram == null) {
            throw new ShaderLoader.LoadException("Shader for pipeline '" + key + "' could not be found");
        } else {
            return shaderProgram;
        }
    }

    static ShaderProgram createProgram(ShaderProgramLayer key, CompiledShader compiledShader, CompiledShader compiledShader2) throws ShaderLoader.LoadException {
        ShaderProgram shaderProgram = ShaderProgram.create(compiledShader, compiledShader2, key.getFormat(), key.toString());
        shaderProgram.set(key.getNames(), key.getSamples());
        return shaderProgram;
    }

    @Nullable
    public PostEffectProcessor loadPostEffect(Identifier id, Set<Identifier> availableExternalTargets) {
        try {
            return this.cache.getOrLoadProcessor(id, availableExternalTargets);
        } catch (ShaderLoader.LoadException loadException) {
            LOGGER.error("Failed to load post chain: {}", id, loadException);
            this.cache.postEffectProcessors.put(id, Optional.empty());
            this.handleError(loadException);
            return null;
        }
    }

    @Override
    public void close() {
        this.cache.close();
    }

    @Environment(EnvType.CLIENT)
    class Cache implements AutoCloseable {
        private final ShaderLoader.Definitions definitions;
        final Map<Identifier, Optional<ShaderProgram>> shaderPrograms = new HashMap<>();
        final Map<ShaderLoader.ShaderKey, CompiledShader> compiledShaders = new HashMap<>();
        final Map<Identifier, Optional<PostEffectProcessor>> postEffectProcessors = new HashMap<>();
        boolean errorHandled;

        Cache(final ShaderLoader.Definitions definitions) {
            this.definitions = definitions;
        }

        @Nullable
        public ShaderProgram getOrLoadProgram(ShaderProgramLayer key) throws ShaderLoader.LoadException {
            Optional<ShaderProgram> optional = this.shaderPrograms.get(key.getId());
            if (optional != null) {
                return optional.orElse(null);
            }

            ShaderProgram shaderProgram = this.loadProgram(key);
            this.shaderPrograms.put(key.getId(), Optional.of(shaderProgram));
            return shaderProgram;
        }

        ShaderProgram loadProgram(ShaderProgramLayer key) throws ShaderLoader.LoadException {
            Defines defines = key.getDefs();
            CompiledShader compiledShader = this.loadShader(key.getVerticies(), CompiledShader.Type.VERTEX, defines);
            CompiledShader compiledShader2 = this.loadShader(key.getPass(), CompiledShader.Type.FRAGMENT, defines);
            return ShaderLoader.createProgram(key, compiledShader, compiledShader2);
        }

        public CompiledShader loadShader(Identifier id, CompiledShader.Type type, Defines defines) throws ShaderLoader.LoadException {
            ShaderLoader.ShaderKey shaderKey = new ShaderLoader.ShaderKey(id, type, defines);
            CompiledShader compiledShader = this.compiledShaders.get(shaderKey);
            if (compiledShader == null) {
                compiledShader = this.compileShader(shaderKey);
                this.compiledShaders.put(shaderKey, compiledShader);
            }

            return compiledShader;
        }

        private CompiledShader compileShader(ShaderLoader.ShaderKey key) throws ShaderLoader.LoadException {
            String string = this.definitions.shaderSources.get(new ShaderLoader.ShaderSourceKey(key.id, key.type));
            if (string == null) {
                throw new ShaderLoader.LoadException("Could not find shader: " + key);
            }

            String string2 = GlImportProcessor.addDefines(string, key.defines);
            return CompiledShader.compile(key.id, key.type, string2);
        }

        @Nullable
        public PostEffectProcessor getOrLoadProcessor(Identifier id, Set<Identifier> availableExternalTargets) throws ShaderLoader.LoadException {
            Optional<PostEffectProcessor> optional = this.postEffectProcessors.get(id);
            if (optional != null) {
                return optional.orElse(null);
            }

            PostEffectProcessor postEffectProcessor = this.loadProcessor(id, availableExternalTargets);
            this.postEffectProcessors.put(id, Optional.of(postEffectProcessor));
            return postEffectProcessor;
        }

        private PostEffectProcessor loadProcessor(Identifier id, Set<Identifier> availableExternalTargets) throws ShaderLoader.LoadException {
            PostEffectPipeline postEffectPipeline = this.definitions.postChains.get(id);
            if (postEffectPipeline == null) {
                throw new ShaderLoader.LoadException("Could not find post chain with id: " + id);
            } else {
                return PostEffectProcessor.parseEffect(postEffectPipeline, ShaderLoader.this.textureManager, ShaderLoader.this, availableExternalTargets, id);
            }
        }

        @Override
        public void close() {
            RenderSystem.assertOnRenderThread();
            this.shaderPrograms.values().forEach(program -> program.ifPresent(ShaderProgram::close));
            this.compiledShaders.values().forEach(CompiledShader::close);
            this.shaderPrograms.clear();
            this.compiledShaders.clear();
            this.postEffectProcessors.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public record Definitions(Map<ShaderLoader.ShaderSourceKey, String> shaderSources, Map<Identifier, PostEffectPipeline> postChains) {
        public static final ShaderLoader.Definitions EMPTY = new ShaderLoader.Definitions(Map.of(), Map.of());
    }

    @Environment(EnvType.CLIENT)
    public static class LoadException extends Exception {
        public LoadException(String message) {
            super(message);
        }
    }

    @Environment(EnvType.CLIENT)
    record ShaderKey(Identifier id, CompiledShader.Type type, Defines defines) {
        @Override
        public String toString() {
            String string = this.id + " (" + this.type + ")";
            return !this.defines.isEmpty() ? string + " with " + this.defines : string;
        }
    }

    @Environment(EnvType.CLIENT)
    record ShaderSourceKey(Identifier id, CompiledShader.Type type) {
        @Override
        public String toString() {
            return this.id + " (" + this.type + ")";
        }
    }
}

