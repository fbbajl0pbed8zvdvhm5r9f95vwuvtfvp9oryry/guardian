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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        protected Map<ResourceLocation, List<GlyphProvider>> prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
            profilerFiller.startTick();
            Gson gson = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
            Map<ResourceLocation, List<GlyphProvider>> map = Maps.newHashMap();
            Iterator var5 = resourceManager.listResources("font", (stringx) -> {
                return stringx.endsWith(".json");
            }).iterator();

            while(var5.hasNext()) {
                ResourceLocation resourceLocation = (ResourceLocation)var5.next();
                String string = resourceLocation.getPath();
                ResourceLocation resourceLocation2 = new ResourceLocation(resourceLocation.getNamespace(), string.substring("font/".length(), string.length() - ".json".length()));
                List<GlyphProvider> list = (List)map.computeIfAbsent(resourceLocation2, (resourceLocationx) -> {
                    return Lists.newArrayList((Object[])(new AllMissingGlyphProvider()));
                });
                Objects.requireNonNull(resourceLocation2);
                profilerFiller.push(resourceLocation2::toString);

                try {
                    for(Iterator var10 = resourceManager.getResources(resourceLocation).iterator(); var10.hasNext(); profilerFiller.pop()) {
                        Resource resource = (Resource)var10.next();
                        Objects.requireNonNull(resource);
                        profilerFiller.push(resource::getSourceName);

                        try {
                            InputStream inputStream = resource.getInputStream();

                            try {
                                Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

                                try {
                                    profilerFiller.push("reading");
                                    JsonArray jsonArray = GsonHelper.getAsJsonArray((JsonObject)GsonHelper.fromJson(gson, (Reader)reader, (Class)JsonObject.class), "providers");
                                    profilerFiller.popPush("parsing");

                                    for(int i = jsonArray.size() - 1; i >= 0; --i) {
                                        JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonArray.get(i), "providers[" + i + "]");

                                        try {
                                            String string2 = GsonHelper.getAsString(jsonObject, "type");
                                            GlyphProviderBuilderType glyphProviderBuilderType = GlyphProviderBuilderType.byName(string2);
                                            profilerFiller.push(string2);
                                            GlyphProvider glyphProvider = glyphProviderBuilderType.create(jsonObject).create(resourceManager);
                                            if (glyphProvider != null) {
                                                list.add(glyphProvider);
                                            }

                                            profilerFiller.pop();
                                        } catch (RuntimeException var22) {
                                            FontManager.LOGGER.warn((String)"Unable to read definition '{}' in {} in resourcepack: '{}': {}", (Object)resourceLocation2, "fonts.json", resource.getSourceName(), var22.getMessage());
                                        }
                                    }

                                    profilerFiller.pop();
                                } catch (Throwable var23) {
                                    try {
                                        reader.close();
                                    } catch (Throwable var21) {
                                        var23.addSuppressed(var21);
                                    }

                                    throw var23;
                                }

                                reader.close();
                            } catch (Throwable var24) {
                                if (inputStream != null) {
                                    try {
                                        inputStream.close();
                                    } catch (Throwable var20) {
                                        var24.addSuppressed(var20);
                                    }
                                }

                                throw var24;
                            }

                            if (inputStream != null) {
                                inputStream.close();
                            }
                        } catch (RuntimeException var25) {
                            FontManager.LOGGER.warn((String)"Unable to load font '{}' in {} in resourcepack: '{}': {}", (Object)resourceLocation2, "fonts.json", resource.getSourceName(), var25.getMessage());
                        }
                    }
                } catch (IOException var26) {
                    FontManager.LOGGER.warn((String)"Unable to load font '{}' in {}: {}", (Object)resourceLocation2, "fonts.json", var26.getMessage());
                }

                profilerFiller.push("caching");
                IntSet intSet = new IntOpenHashSet();
                Iterator var28 = list.iterator();

                while(var28.hasNext()) {
                    GlyphProvider glyphProvider2 = (GlyphProvider)var28.next();
                    intSet.addAll(glyphProvider2.getSupportedGlyphs());
                }

                intSet.forEach((ix) -> {
                    if (ix != 32) {
                        Iterator var2 = Lists.reverse(list).iterator();

                        while(var2.hasNext()) {
                            GlyphProvider glyphProvider = (GlyphProvider)var2.next();
                            if (glyphProvider.getGlyph(ix) != null) {
                                break;
                            }
                        }

                    }
                });
                profilerFiller.pop();
                profilerFiller.pop();
            }

            profilerFiller.endTick();
            return map;
        }

        protected void apply(Map<ResourceLocation, List<GlyphProvider>> map, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
            profilerFiller.startTick();
            profilerFiller.push("closing");
            FontManager.this.fontSets.values().forEach(FontSet::close);
            FontManager.this.fontSets.clear();
            profilerFiller.popPush("reloading");
            map.forEach((resourceLocation, list) -> {
                FontSet fontSet = new FontSet(FontManager.this.textureManager, resourceLocation);
                fontSet.reload(Lists.reverse(list));
                FontManager.this.fontSets.put(resourceLocation, fontSet);
            });
            profilerFiller.pop();
            profilerFiller.endTick();
        }

        public String getName() {
            return "FontManager";
        }
    };

    public FontManager(TextureManager textureManager) {
        this.textureManager = textureManager;
        this.missingFontSet = (FontSet)Util.make(new FontSet(textureManager, MISSING_FONT), (fontSet) -> {
            fontSet.reload(Lists.newArrayList((Object[])(new AllMissingGlyphProvider())));
        });
    }

    public void setRenames(Map<ResourceLocation, ResourceLocation> map) {
        this.renames = map;
    }

    public Font createFont() {
        return new Font((resourceLocation) -> {
            return (FontSet)this.fontSets.getOrDefault(this.renames.getOrDefault(resourceLocation, resourceLocation), this.missingFontSet);
        });
    }

    public PreparableReloadListener getReloadListener() {
        return this.reloadListener;
    }

    public void close() {
        this.fontSets.values().forEach(FontSet::close);
        this.missingFontSet.close();
    }
}

