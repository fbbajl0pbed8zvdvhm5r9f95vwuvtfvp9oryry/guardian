package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.font.FontSet;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_75662594;
import net.minecraft.unmapped.C_93207446;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, TextRenderer> fonts = Maps.newHashMap();
    private final TextureManager textureManager;
    private boolean forceUnicode;

    public FontManager(TextureManager textureManager, boolean bl) {
        this.textureManager = textureManager;
        this.forceUnicode = bl;
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        Map<Identifier, List<GlyphProvider>> map = Maps.newHashMap();

        for (Identifier identifier : resourceManager.listResources("font", stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring("font/".length(), string.length() - ".json".length()));
            List<GlyphProvider> list = map.computeIfAbsent(identifier2, identifierx -> Lists.newArrayList(new C_93207446()));

            try {
                for (Resource resource : resourceManager.getResources(identifier)) {
                    try (InputStream inputStream = resource.asStream()) {
                        JsonArray jsonArray = JsonUtils.getJsonArray(
                            JsonUtils.fromJson(gson, IOUtils.toString(inputStream, StandardCharsets.UTF_8), JsonObject.class), "providers"
                        );

                        for (int i = jsonArray.size() - 1; i >= 0; i--) {
                            JsonObject jsonObject = JsonUtils.asJsonObject(jsonArray.get(i), "providers[" + i + "]");

                            try {
                                C_75662594 c_75662594 = C_75662594.m_69215988(JsonUtils.getString(jsonObject, "type"));
                                if (!this.forceUnicode || c_75662594 == C_75662594.LEGACY_UNICODE || !identifier2.equals(Minecraft.DEFAULT_FONT_LOCATION)) {
                                    GlyphProvider glyphProvider = c_75662594.m_10805899(jsonObject).m_11575379(resourceManager);
                                    if (glyphProvider != null) {
                                        list.add(glyphProvider);
                                    }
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
                    } catch (RuntimeException runtimeException2) {
                        LOGGER.warn(
                            "Unable to load font '{}' in fonts.json in resourcepack: '{}': {}",
                            identifier2,
                            resource.getSourceName(),
                            runtimeException2.getMessage()
                        );
                    }
                }
            } catch (IOException iOException) {
                LOGGER.warn("Unable to load font '{}' in fonts.json: {}", identifier2, iOException.getMessage());
            }
        }

        Stream.concat(this.fonts.keySet().stream(), map.keySet().stream())
            .distinct()
            .forEach(
                identifierx -> {
                    List<GlyphProvider> listx = map.getOrDefault(identifierx, Collections.emptyList());
                    Collections.reverse(listx);
                    this.fonts
                        .computeIfAbsent(identifierx, identifierxx -> new TextRenderer(this.textureManager, new FontSet(this.textureManager, identifierxx)))
                        .reload(listx);
                }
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

    public void setForceUnicode(boolean bl) {
        if (bl != this.forceUnicode) {
            this.forceUnicode = bl;
            this.reload(Minecraft.getInstance().getResourceManager());
        }
    }
}

