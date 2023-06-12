package net.minecraft.client.gui.font;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.providers.GlyphProviderDefinition;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.DependencySorter;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements PreparableReloadListener, AutoCloseable {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final String FONTS_PATH = "fonts.json";
    public static final ResourceLocation MISSING_FONT = new ResourceLocation("minecraft", "missing");
    private static final FileToIdConverter FONT_DEFINITIONS = FileToIdConverter.json("font");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final FontSet missingFontSet;
    private final List<GlyphProvider> providersToClose = new ArrayList<>();
    private final Map<ResourceLocation, FontSet> fontSets = new HashMap<>();
    private final TextureManager textureManager;
    private Map<ResourceLocation, ResourceLocation> renames = ImmutableMap.of();

    public FontManager(TextureManager textureManager) {
        this.textureManager = textureManager;
        this.missingFontSet = Util.make(new FontSet(textureManager, MISSING_FONT), fontSet -> fontSet.reload(Lists.newArrayList(new AllMissingGlyphProvider())));
    }

    @Override
    public CompletableFuture<Void> reload(
        PreparableReloadListener.PreparationBarrier preparationBarrier,
        ResourceManager resourceManager,
        ProfilerFiller preparationsProfiler,
        ProfilerFiller reloadProfiler,
        Executor backgroundExecutor,
        Executor gameExecutor
    ) {
        preparationsProfiler.startTick();
        preparationsProfiler.endTick();
        return this.prepare(resourceManager, backgroundExecutor)
            .thenCompose(preparationBarrier::wait)
            .thenAcceptAsync(preparation -> this.apply(preparation, reloadProfiler), gameExecutor);
    }

    private CompletableFuture<FontManager.Preparation> prepare(ResourceManager resourceManager, Executor executor) {
        List<CompletableFuture<FontManager.UnresolvedBuilderBundle>> list = new ArrayList<>();

        for (Entry<ResourceLocation, List<Resource>> entry : FONT_DEFINITIONS.listMatchingResourceStacks(resourceManager).entrySet()) {
            ResourceLocation resourceLocation = FONT_DEFINITIONS.fileToId(entry.getKey());
            list.add(CompletableFuture.supplyAsync(() -> {
                List<Pair<FontManager.BuilderId, GlyphProviderDefinition>> listx = loadResourceStack(entry.getValue(), resourceLocation);
                FontManager.UnresolvedBuilderBundle unresolvedBuilderBundle = new FontManager.UnresolvedBuilderBundle(resourceLocation);

                for (Pair<FontManager.BuilderId, GlyphProviderDefinition> pair : listx) {
                    FontManager.BuilderId builderId = pair.getFirst();
                    pair.getSecond().unpack().ifLeft(loader -> {
                        CompletableFuture<Optional<GlyphProvider>> completableFuture = this.safeLoad(builderId, loader, resourceManager, executor);
                        unresolvedBuilderBundle.add(builderId, completableFuture);
                    }).ifRight(reference -> unresolvedBuilderBundle.add(builderId, reference));
                }

                return unresolvedBuilderBundle;
            }, executor));
        }

        return Util.sequence(list)
            .thenCompose(
                listx -> {
                    List<CompletableFuture<Optional<GlyphProvider>>> list2 = listx.stream()
                        .flatMap(FontManager.UnresolvedBuilderBundle::listBuilders)
                        .collect(Collectors.toCollection(ArrayList::new));
                    GlyphProvider glyphProvider = new AllMissingGlyphProvider();
                    list2.add(CompletableFuture.completedFuture(Optional.of(glyphProvider)));
                    return Util.sequence(list2)
                        .thenCompose(
                            list2x -> {
                                Map<ResourceLocation, List<GlyphProvider>> map = this.resolveProviders(listx);
                                CompletableFuture<?>[] completableFutures = map.values()
                                    .stream()
                                    .map(listxxx -> CompletableFuture.runAsync(() -> this.finalizeProviderLoading(listxxx, glyphProvider), executor))
                                    .toArray(CompletableFuture[]::new);
                                return CompletableFuture.allOf(completableFutures).thenApply(void_ -> {
                                    List<GlyphProvider> list2xx = list2x.stream().flatMap(Optional::stream).toList();
                                    return new FontManager.Preparation(map, list2xx);
                                });
                            }
                        );
                }
            );
    }

    private CompletableFuture<Optional<GlyphProvider>> safeLoad(
        FontManager.BuilderId builderId, GlyphProviderDefinition.Loader loader, ResourceManager resourceManager, Executor executor
    ) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return Optional.of(loader.load(resourceManager));
            } catch (Exception exception) {
                LOGGER.warn("Failed to load builder {}, rejecting", builderId, exception);
                return Optional.empty();
            }
        }, executor);
    }

    private Map<ResourceLocation, List<GlyphProvider>> resolveProviders(List<FontManager.UnresolvedBuilderBundle> unresolvedBuilderBundles) {
        Map<ResourceLocation, List<GlyphProvider>> map = new HashMap<>();
        DependencySorter<ResourceLocation, FontManager.UnresolvedBuilderBundle> dependencySorter = new DependencySorter<>();
        unresolvedBuilderBundles.forEach(unresolvedBuilderBundle -> dependencySorter.addEntry(unresolvedBuilderBundle.fontId, unresolvedBuilderBundle));
        dependencySorter.orderByDependencies(
            (resourceLocation, unresolvedBuilderBundle) -> unresolvedBuilderBundle.resolve(map::get)
                .ifPresent(list -> map.put(resourceLocation, (List<GlyphProvider>)list))
        );
        return map;
    }

    private void finalizeProviderLoading(List<GlyphProvider> providers, GlyphProvider missingProvider) {
        providers.add(0, missingProvider);
        IntSet intSet = new IntOpenHashSet();

        for (GlyphProvider glyphProvider : providers) {
            intSet.addAll(glyphProvider.getSupportedGlyphs());
        }

        intSet.forEach(i -> {
            if (i != 32) {
                for (GlyphProvider glyphProviderx : Lists.reverse(providers)) {
                    if (glyphProviderx.getGlyph(i) != null) {
                        break;
                    }
                }
            }
        });
    }

    private void apply(FontManager.Preparation preperation, ProfilerFiller profiler) {
        profiler.startTick();
        profiler.push("closing");
        this.fontSets.values().forEach(FontSet::close);
        this.fontSets.clear();
        this.providersToClose.forEach(GlyphProvider::close);
        this.providersToClose.clear();
        profiler.popPush("reloading");
        preperation.providers().forEach((resourceLocation, list) -> {
            FontSet fontSet = new FontSet(this.textureManager, resourceLocation);
            fontSet.reload(Lists.reverse((List<GlyphProvider>)list));
            this.fontSets.put(resourceLocation, fontSet);
        });
        this.providersToClose.addAll(preperation.allProviders);
        profiler.pop();
        profiler.endTick();
        if (!this.fontSets.containsKey(this.getActualId(Minecraft.DEFAULT_FONT))) {
            throw new IllegalStateException("Default font failed to load");
        }
    }

    private static List<Pair<FontManager.BuilderId, GlyphProviderDefinition>> loadResourceStack(List<Resource> resources, ResourceLocation fontId) {
        List<Pair<FontManager.BuilderId, GlyphProviderDefinition>> list = new ArrayList<>();

        for (Resource resource : resources) {
            try (Reader reader = resource.openAsReader()) {
                JsonElement jsonElement = GSON.fromJson(reader, JsonElement.class);
                FontManager.FontDefinitionFile fontDefinitionFile = Util.getOrThrow(
                    FontManager.FontDefinitionFile.CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new
                );
                List<GlyphProviderDefinition> list2 = fontDefinitionFile.providers;

                for (int i = list2.size() - 1; i >= 0; i--) {
                    FontManager.BuilderId builderId = new FontManager.BuilderId(fontId, resource.sourcePackId(), i);
                    list.add(Pair.of(builderId, list2.get(i)));
                }
            } catch (Exception exception) {
                LOGGER.warn("Unable to load font '{}' in {} in resourcepack: '{}'", fontId, "fonts.json", resource.sourcePackId(), exception);
            }
        }

        return list;
    }

    public void setRenames(Map<ResourceLocation, ResourceLocation> unicodeForcedMap) {
        this.renames = unicodeForcedMap;
    }

    private ResourceLocation getActualId(ResourceLocation id) {
        return this.renames.getOrDefault(id, id);
    }

    public Font createFont() {
        return new Font(resourceLocation -> this.fontSets.getOrDefault(this.getActualId(resourceLocation), this.missingFontSet), false);
    }

    public Font createFontFilterFishy() {
        return new Font(resourceLocation -> this.fontSets.getOrDefault(this.getActualId(resourceLocation), this.missingFontSet), true);
    }

    @Override
    public void close() {
        this.fontSets.values().forEach(FontSet::close);
        this.providersToClose.forEach(GlyphProvider::close);
        this.missingFontSet.close();
    }

    @Environment(EnvType.CLIENT)
    record BuilderId(ResourceLocation fontId, String pack, int index) {
        @Override
        public String toString() {
            return "(" + this.fontId + ": builder #" + this.index + " from pack " + this.pack + ")";
        }
    }

    @Environment(EnvType.CLIENT)
    record BuilderResult(FontManager.BuilderId id, Either<CompletableFuture<Optional<GlyphProvider>>, ResourceLocation> result) {
        public Optional<List<GlyphProvider>> resolve(Function<ResourceLocation, List<GlyphProvider>> providerResolver) {
            return this.result
                .map(
                    completableFuture -> completableFuture.join().map(List::of),
                    resourceLocation -> {
                        List<GlyphProvider> list = providerResolver.apply(resourceLocation);
                        if (list == null) {
                            FontManager.LOGGER
                                .warn(
                                    "Can't find font {} referenced by builder {}, either because it's missing, failed to load or is part of loading cycle",
                                    resourceLocation,
                                    this.id
                                );
                            return Optional.empty();
                        } else {
                            return Optional.of(list);
                        }
                    }
                );
        }
    }

    @Environment(EnvType.CLIENT)
    record FontDefinitionFile(List<GlyphProviderDefinition> providers) {
        public static final Codec<FontManager.FontDefinitionFile> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(GlyphProviderDefinition.CODEC.listOf().fieldOf("providers").forGetter(FontManager.FontDefinitionFile::providers))
                .apply(instance, FontManager.FontDefinitionFile::new)
        );
    }

    @Environment(EnvType.CLIENT)
    record Preparation(Map<ResourceLocation, List<GlyphProvider>> providers, List<GlyphProvider> allProviders) {
    }

    @Environment(EnvType.CLIENT)
    record UnresolvedBuilderBundle(ResourceLocation fontId, List<FontManager.BuilderResult> builders, Set<ResourceLocation> dependencies)
        implements DependencySorter.Entry<ResourceLocation> {
        public UnresolvedBuilderBundle(ResourceLocation fontId) {
            this(fontId, new ArrayList<>(), new HashSet<>());
        }

        public void add(FontManager.BuilderId builderId, GlyphProviderDefinition.Reference reference) {
            this.builders.add(new FontManager.BuilderResult(builderId, Either.right(reference.id())));
            this.dependencies.add(reference.id());
        }

        public void add(FontManager.BuilderId id, CompletableFuture<Optional<GlyphProvider>> providerFuture) {
            this.builders.add(new FontManager.BuilderResult(id, Either.left(providerFuture)));
        }

        private Stream<CompletableFuture<Optional<GlyphProvider>>> listBuilders() {
            return this.builders.stream().flatMap(builderResult -> builderResult.result.left().stream());
        }

        public Optional<List<GlyphProvider>> resolve(Function<ResourceLocation, List<GlyphProvider>> providerResolver) {
            List<GlyphProvider> list = new ArrayList<>();

            for (FontManager.BuilderResult builderResult : this.builders) {
                Optional<List<GlyphProvider>> optional = builderResult.resolve(providerResolver);
                if (!optional.isPresent()) {
                    return Optional.empty();
                }

                list.addAll(optional.get());
            }

            return Optional.of(list);
        }

        @Override
        public void visitRequiredDependencies(Consumer<ResourceLocation> visitor) {
            this.dependencies.forEach(visitor);
        }

        @Override
        public void visitOptionalDependencies(Consumer<ResourceLocation> visitor) {
        }
    }
}

