package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
import java.util.concurrent.CompletableFuture;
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
import net.minecraft.unmapped.C_0361706;
import net.minecraft.unmapped.C_5142493;
import net.minecraft.unmapped.C_5752173;
import net.minecraft.unmapped.C_9641655;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements ResourceReloadListener<Map<Identifier, List<GlyphProvider>>> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, TextRenderer> fonts = Maps.newHashMap();
    private final TextureManager textureManager;
    private boolean forceUnicode;

    public FontManager(TextureManager textureManager, boolean bl) {
        this.textureManager = textureManager;
        this.forceUnicode = bl;
    }

    @Override
    public CompletableFuture<Map<Identifier, List<GlyphProvider>>> m_4229852(ResourceManager resourceManager, C_5142493 c_5142493) {
        return CompletableFuture.supplyAsync(
            () -> {
                c_5142493.start();
                Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
                Map<Identifier, List<GlyphProvider>> map = Maps.newHashMap();

                for (Identifier identifier : resourceManager.listResources("font", stringx -> stringx.endsWith(".json"))) {
                    String string = identifier.getPath();
                    Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring("font/".length(), string.length() - ".json".length()));
                    List<GlyphProvider> list = map.computeIfAbsent(identifier2, identifierx -> Lists.newArrayList(new C_5752173()));
                    c_5142493.push(identifier2::toString);

                    try {
                        for (Resource resource : resourceManager.getResources(identifier)) {
                            c_5142493.push(resource::getSourceName);

                            try (InputStream inputStream = resource.asStream()) {
                                c_5142493.push("reading");
                                JsonArray jsonArray = JsonUtils.getJsonArray(
                                    JsonUtils.fromJson(gson, IOUtils.toString(inputStream, StandardCharsets.UTF_8), JsonObject.class), "providers"
                                );
                                c_5142493.swap("parsing");

                                for (int i = jsonArray.size() - 1; i >= 0; i--) {
                                    JsonObject jsonObject = JsonUtils.asJsonObject(jsonArray.get(i), "providers[" + i + "]");

                                    try {
                                        String string2 = JsonUtils.getString(jsonObject, "type");
                                        C_9641655 c_9641655 = C_9641655.m_0652664(string2);
                                        if (!this.forceUnicode || c_9641655 == C_9641655.f_4406676 || !identifier2.equals(Minecraft.DEFAULT_FONT_LOCATION)) {
                                            c_5142493.push(string2);
                                            list.add(c_9641655.m_6335352(jsonObject).m_9673130(resourceManager));
                                            c_5142493.pop();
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

                                c_5142493.pop();
                            } catch (RuntimeException runtimeException2) {
                                LOGGER.warn(
                                    "Unable to load font '{}' in fonts.json in resourcepack: '{}': {}",
                                    identifier2,
                                    resource.getSourceName(),
                                    runtimeException2.getMessage()
                                );
                            }

                            c_5142493.pop();
                        }
                    } catch (IOException iOException) {
                        LOGGER.warn("Unable to load font '{}' in fonts.json: {}", identifier2, iOException.getMessage());
                    }

                    c_5142493.push("caching");

                    for (char c = 0; c < '\uffff'; c++) {
                        if (c != ' ') {
                            for (GlyphProvider glyphProvider : Lists.reverse(list)) {
                                if (glyphProvider.getGlyph(c) != null) {
                                    break;
                                }
                            }
                        }
                    }

                    c_5142493.pop();
                    c_5142493.pop();
                }

                c_5142493.stop();
                return map;
            }
        );
    }

    public void m_1532676(ResourceManager resourceManager, Map<Identifier, List<GlyphProvider>> map, C_5142493 c_5142493) {
        c_5142493.start();
        c_5142493.push("reloading");
        Stream.concat(this.fonts.keySet().stream(), map.keySet().stream())
            .distinct()
            .forEach(
                identifier -> {
                    List<GlyphProvider> list = map.getOrDefault(identifier, Collections.emptyList());
                    Collections.reverse(list);
                    this.fonts
                        .computeIfAbsent(identifier, identifierx -> new TextRenderer(this.textureManager, new FontSet(this.textureManager, identifierx)))
                        .reload(list);
                }
            );
        c_5142493.pop();
        c_5142493.stop();
    }

    @Nullable
    public TextRenderer getFont(Identifier identifier) {
        return this.fonts.computeIfAbsent(identifier, identifierx -> {
            TextRenderer textRenderer = new TextRenderer(this.textureManager, new FontSet(this.textureManager, identifierx));
            textRenderer.reload(Lists.newArrayList(new C_5752173()));
            return textRenderer;
        });
    }

    public void setForceUnicode(boolean bl) {
        if (bl != this.forceUnicode) {
            this.forceUnicode = bl;
            ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
            this.m_1532676(resourceManager, this.m_4229852(resourceManager, C_0361706.f_8701212).join(), C_0361706.f_8701212);
        }
    }
}

