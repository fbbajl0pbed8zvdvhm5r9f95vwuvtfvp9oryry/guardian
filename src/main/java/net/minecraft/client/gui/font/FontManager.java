package net.minecraft.client.gui.font;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.font.GlyphProvider;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.providers.GlyphProviderBuilderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements AutoCloseable {
    static final Logger LOGGER = LogManager.getLogger();
    private static final String FONTS_PATH = "fonts.json";
    public static final ResourceLocation MISSING_FONT = new ResourceLocation("minecraft", "missing");
    private final FontSet missingFontSet;
    final Map<ResourceLocation, FontSet> fontSets = Maps.newHashMap();
    final TextureManager textureManager;
    private Map<ResourceLocation, ResourceLocation> renames = ImmutableMap.of();
    private final PreparableReloadListener reloadListener = new SimplePreparableReloadListener<Map<ResourceLocation, List<GlyphProvider>>>() {
        /**
         * Performs any reloading that can be done off-thread, such as file IO
         */
        protected Map<ResourceLocation, List<GlyphProvider>> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
            profiler.startTick();
            Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
            Map<ResourceLocation, List<GlyphProvider>> map = Maps.newHashMap();

            for (ResourceLocation resourceLocation : resourceManager.listResources("font", stringx -> stringx.endsWith(".json"))) {
                String string = resourceLocation.getPath();
                ResourceLocation resourceLocation2 = new ResourceLocation(
                    resourceLocation.getNamespace(), string.substring("font/".length(), string.length() - ".json".length())
                );
                List<GlyphProvider> list = map.computeIfAbsent(resourceLocation2, resourceLocationx -> Lists.newArrayList(new AllMissingGlyphProvider()));
                profiler.push(resourceLocation2::toString);

                try {
                    for (Resource resource : resourceManager.getResources(resourceLocation)) {
                        profiler.push(resource::getSourceName);

                        try (
                            InputStream inputStream = resource.getInputStream();
                            Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                        ) {
                            profiler.push("reading");
                            JsonArray jsonArray = GsonHelper.getAsJsonArray(GsonHelper.fromJson(gson, reader, JsonObject.class), "providers");
                            profiler.popPush("parsing");

                            for (int i = jsonArray.size() - 1; i >= 0; i--) {
                                JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonArray.get(i), "providers[" + i + "]");

                                try {
                                    String string2 = GsonHelper.getAsString(jsonObject, "type");
                                    GlyphProviderBuilderType glyphProviderBuilderType = GlyphProviderBuilderType.byName(string2);
                                    profiler.push(string2);
                                    GlyphProvider glyphProvider = glyphProviderBuilderType.create(jsonObject).create(resourceManager);
                                    if (glyphProvider != null) {
                                        list.add(glyphProvider);
                                    }

                                    profiler.pop();
                                } catch (RuntimeException runtimeException) {
                                    FontManager.LOGGER
                                        .warn(
                                            "Unable to read definition '{}' in {} in resourcepack: '{}': {}",
                                            resourceLocation2,
                                            "fonts.json",
                                            resource.getSourceName(),
                                            runtimeException.getMessage()
                                        );
                                }
                            }

                            profiler.pop();
                        } catch (RuntimeException runtimeException2) {
                            FontManager.LOGGER
                                .warn(
                                    "Unable to load font '{}' in {} in resourcepack: '{}': {}",
                                    resourceLocation2,
                                    "fonts.json",
                                    resource.getSourceName(),
                                    runtimeException2.getMessage()
                                );
                        }

                        profiler.pop();
                    }
                } catch (IOException iOException) {
                    FontManager.LOGGER.warn("Unable to load font '{}' in {}: {}", resourceLocation2, "fonts.json", iOException.getMessage());
                }

                profiler.push("caching");
                IntSet intSet = new IntOpenHashSet();

                for (GlyphProvider glyphProvider2 : list) {
                    intSet.addAll(glyphProvider2.getSupportedGlyphs());
                }

                intSet.forEach(character -> {
                    if (character != 32) {
                        for (GlyphProvider glyphProviderx : Lists.reverse(list)) {
                            if (glyphProviderx.getGlyph(character) != null) {
                                break;
                            }
                        }
                    }
                });
                profiler.pop();
                profiler.pop();
            }

            profiler.endTick();
            return map;
        }

        protected void apply(Map<ResourceLocation, List<GlyphProvider>> object, ResourceManager resourceManager, ProfilerFiller profiler) {
            profiler.startTick();
            profiler.push("closing");
            FontManager.this.fontSets.values().forEach(FontSet::close);
            FontManager.this.fontSets.clear();
            profiler.popPush("reloading");
            object.forEach((resourceLocation, list) -> {
                FontSet fontSet = new FontSet(FontManager.this.textureManager, resourceLocation);
                fontSet.reload(Lists.reverse((List<GlyphProvider>)list));
                FontManager.this.fontSets.put(resourceLocation, fontSet);
            });
            profiler.pop();
            profiler.endTick();
        }

        @Override
        public String getName() {
            return "FontManager";
        }
    };

    public FontManager(TextureManager textureManager) {
        this.textureManager = textureManager;
        this.missingFontSet = Util.make(new FontSet(textureManager, MISSING_FONT), fontSet -> fontSet.reload(Lists.newArrayList(new AllMissingGlyphProvider())));
    }

    public void setRenames(Map<ResourceLocation, ResourceLocation> unicodeForcedMap) {
        this.renames = unicodeForcedMap;
    }

    public Font createFont() {
        return new Font(resourceLocation -> this.fontSets.getOrDefault(this.renames.getOrDefault(resourceLocation, resourceLocation), this.missingFontSet));
    }

    public PreparableReloadListener getReloadListener() {
        return this.reloadListener;
    }

    @Override
    public void close() {
        this.fontSets.values().forEach(FontSet::close);
        this.missingFontSet.close();
    }
}

