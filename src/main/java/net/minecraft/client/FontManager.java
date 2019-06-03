package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.font.GlyphProvider;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.font.FontSet;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_45729948;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_75662594;
import net.minecraft.unmapped.C_90464606;
import net.minecraft.unmapped.C_93207446;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, TextRenderer> fonts = Maps.newHashMap();
    private final Set<GlyphProvider> f_80627624 = Sets.newHashSet();
    private final TextureManager textureManager;
    private boolean forceUnicode;
    private final ResourceReloadListener f_99553588 = new C_90464606<Map<Identifier, List<GlyphProvider>>>() {
        protected Map<Identifier, List<GlyphProvider>> m_94608622(ResourceManager resourceManager, C_74621486 c_74621486) {
            c_74621486.start();
            Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
            Map<Identifier, List<GlyphProvider>> map = Maps.newHashMap();

            for (Identifier identifier : resourceManager.listResources("font", stringx -> stringx.endsWith(".json"))) {
                String string = identifier.getPath();
                Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring("font/".length(), string.length() - ".json".length()));
                List<GlyphProvider> list = map.computeIfAbsent(identifier2, identifierx -> Lists.newArrayList(new C_93207446()));
                c_74621486.push(identifier2::toString);

                try {
                    for (Resource resource : resourceManager.getResources(identifier)) {
                        c_74621486.push(resource::getSourceName);

                        try (
                            InputStream inputStream = resource.asStream();
                            Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                        ) {
                            c_74621486.push("reading");
                            JsonArray jsonArray = JsonUtils.getJsonArray(JsonUtils.fromJson(gson, reader, JsonObject.class), "providers");
                            c_74621486.swap("parsing");

                            for (int i = jsonArray.size() - 1; i >= 0; i--) {
                                JsonObject jsonObject = JsonUtils.asJsonObject(jsonArray.get(i), "providers[" + i + "]");

                                try {
                                    String string2 = JsonUtils.getString(jsonObject, "type");
                                    C_75662594 c_75662594 = C_75662594.m_69215988(string2);
                                    if (!FontManager.this.forceUnicode
                                        || c_75662594 == C_75662594.LEGACY_UNICODE
                                        || !identifier2.equals(Minecraft.DEFAULT_FONT_LOCATION)) {
                                        c_74621486.push(string2);
                                        list.add(c_75662594.m_10805899(jsonObject).m_11575379(resourceManager));
                                        c_74621486.pop();
                                    }
                                } catch (RuntimeException runtimeException) {
                                    FontManager.LOGGER
                                        .warn(
                                            "Unable to read definition '{}' in fonts.json in resourcepack: '{}': {}",
                                            identifier2,
                                            resource.getSourceName(),
                                            runtimeException.getMessage()
                                        );
                                }
                            }

                            c_74621486.pop();
                        } catch (RuntimeException runtimeException2) {
                            FontManager.LOGGER
                                .warn(
                                    "Unable to load font '{}' in fonts.json in resourcepack: '{}': {}",
                                    identifier2,
                                    resource.getSourceName(),
                                    runtimeException2.getMessage()
                                );
                        }

                        c_74621486.pop();
                    }
                } catch (IOException iOException) {
                    FontManager.LOGGER.warn("Unable to load font '{}' in fonts.json: {}", identifier2, iOException.getMessage());
                }

                c_74621486.push("caching");

                for (char c = 0; c < '\uffff'; c++) {
                    if (c != ' ') {
                        for (GlyphProvider glyphProvider : Lists.reverse(list)) {
                            if (glyphProvider.getGlyph(c) != null) {
                                break;
                            }
                        }
                    }
                }

                c_74621486.pop();
                c_74621486.pop();
            }

            c_74621486.stop();
            return map;
        }

        protected void m_22565632(Map<Identifier, List<GlyphProvider>> map, ResourceManager resourceManager, C_74621486 c_74621486) {
            c_74621486.start();
            c_74621486.push("reloading");
            Stream.concat(FontManager.this.fonts.keySet().stream(), map.keySet().stream())
                .distinct()
                .forEach(
                    identifier -> {
                        List<GlyphProvider> list = map.getOrDefault(identifier, Collections.emptyList());
                        Collections.reverse(list);
                        FontManager.this.fonts
                            .computeIfAbsent(
                                identifier,
                                identifierx -> new TextRenderer(FontManager.this.textureManager, new FontSet(FontManager.this.textureManager, identifierx))
                            )
                            .reload(list);
                    }
                );
            map.values().forEach(FontManager.this.f_80627624::addAll);
            c_74621486.pop();
            c_74621486.stop();
        }
    };

    public FontManager(TextureManager textureManager, boolean bl) {
        this.textureManager = textureManager;
        this.forceUnicode = bl;
    }

    @Nullable
    public TextRenderer getFont(Identifier identifier) {
        return this.fonts.computeIfAbsent(identifier, identifierx -> {
            TextRenderer textRenderer = new TextRenderer(this.textureManager, new FontSet(this.textureManager, identifierx));
            textRenderer.reload(Lists.newArrayList(new C_93207446()));
            return textRenderer;
        });
    }

    public void setForceUnicode(boolean bl, Executor executor, Executor executor2) {
        if (bl != this.forceUnicode) {
            this.forceUnicode = bl;
            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            ResourceReloadListener.C_61012229 c_61012229 = new ResourceReloadListener.C_61012229() {
                @Override
                public <T> CompletableFuture<T> m_66684198(T object) {
                    return CompletableFuture.completedFuture(object);
                }
            };
            this.f_99553588.m_24588393(c_61012229, resourceManager, C_45729948.f_29046737, C_45729948.f_29046737, executor, executor2);
        }
    }

    public ResourceReloadListener m_81272309() {
        return this.f_99553588;
    }

    @Override
    public void close() {
        this.fonts.values().forEach(TextRenderer::close);
        this.f_80627624.forEach(GlyphProvider::close);
    }
}

