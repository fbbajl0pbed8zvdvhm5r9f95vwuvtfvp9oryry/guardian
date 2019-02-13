package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.font.GlyphProvider;
import java.io.IOException;
import java.io.InputStream;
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
import net.minecraft.unmapped.C_93207446;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements AutoCloseable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, TextRenderer> fonts = Maps.newHashMap();
    private final Set<GlyphProvider> f_80627624 = Sets.newHashSet();
    private final TextureManager textureManager;
    private boolean forceUnicode;

    public FontManager(TextureManager textureManager, boolean bl) {
        this.textureManager = textureManager;
        this.forceUnicode = bl;
    }

    @Override
    public CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<Map<Identifier, List<GlyphProvider>>>supplyAsync(
                () -> {
                    c_74621486.start();
                    Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
                    Map<Identifier, List<GlyphProvider>> map = Maps.newHashMap();

                    for (Identifier identifier : resourceManager.listResources("font", stringx -> stringx.endsWith(".json"))) {
                        String string = identifier.getPath();
                        Identifier identifier2 = new Identifier(
                            identifier.getNamespace(), string.substring("font/".length(), string.length() - ".json".length())
                        );
                        List<GlyphProvider> list = map.computeIfAbsent(identifier2, identifierx -> Lists.newArrayList(new C_93207446()));
                        c_74621486.push(identifier2::toString);

                        try {
                            for (Resource resource : resourceManager.getResources(identifier)) {
                                c_74621486.push(resource::getSourceName);

                                try (InputStream inputStream = resource.asStream()) {
                                    c_74621486.push("reading");
                                    JsonArray jsonArray = JsonUtils.getJsonArray(
                                        JsonUtils.fromJson(gson, IOUtils.toString(inputStream, StandardCharsets.UTF_8), JsonObject.class), "providers"
                                    );
                                    c_74621486.swap("parsing");

                                    for (int i = jsonArray.size() - 1; i >= 0; i--) {
                                        JsonObject jsonObject = JsonUtils.asJsonObject(jsonArray.get(i), "providers[" + i + "]");

                                        try {
                                            String string2 = JsonUtils.getString(jsonObject, "type");
                                            C_75662594 c_75662594 = C_75662594.m_69215988(string2);
                                            if (!this.forceUnicode
                                                || c_75662594 == C_75662594.LEGACY_UNICODE
                                                || !identifier2.equals(Minecraft.DEFAULT_FONT_LOCATION)) {
                                                c_74621486.push(string2);
                                                list.add(c_75662594.m_10805899(jsonObject).m_11575379(resourceManager));
                                                c_74621486.pop();
                                            }
                                        } catch (RuntimeException runtimeException) {
                                            LOGGER.warn(
                                                "Unable to read definition '{}' in fonts.json in resourcepack: '{}': {}",
                                                identifier2,
                                                resource.getSourceName(),
                                                runtimeException.getMessage()
                                            );
                                        }
                                    }

                                    c_74621486.pop();
                                } catch (RuntimeException runtimeException2) {
                                    LOGGER.warn(
                                        "Unable to load font '{}' in fonts.json in resourcepack: '{}': {}",
                                        identifier2,
                                        resource.getSourceName(),
                                        runtimeException2.getMessage()
                                    );
                                }

                                c_74621486.pop();
                            }
                        } catch (IOException iOException) {
                            LOGGER.warn("Unable to load font '{}' in fonts.json: {}", identifier2, iOException.getMessage());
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
                },
                executor
            )
            .thenCompose(c_61012229::m_66684198)
            .thenAcceptAsync(
                map -> {
                    c_746214862.start();
                    c_746214862.push("reloading");
                    Stream.concat(this.fonts.keySet().stream(), map.keySet().stream())
                        .distinct()
                        .forEach(
                            identifier -> {
                                List<GlyphProvider> list = map.getOrDefault(identifier, Collections.emptyList());
                                Collections.reverse(list);
                                this.fonts
                                    .computeIfAbsent(
                                        identifier, identifierx -> new TextRenderer(this.textureManager, new FontSet(this.textureManager, identifierx))
                                    )
                                    .reload(list);
                            }
                        );
                    map.values().forEach(this.f_80627624::addAll);
                    c_746214862.pop();
                    c_746214862.stop();
                },
                executor2
            );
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
            this.m_24588393(c_61012229, resourceManager, C_45729948.f_29046737, C_45729948.f_29046737, executor, executor2);
        }
    }

    @Override
    public void close() {
        this.fonts.values().forEach(TextRenderer::close);
        this.f_80627624.forEach(GlyphProvider::close);
    }
}

