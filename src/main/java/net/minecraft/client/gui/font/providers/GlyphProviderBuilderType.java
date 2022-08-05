package net.minecraft.client.gui.font.providers;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.font.SpaceProvider;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;

@Environment(EnvType.CLIENT)
public enum GlyphProviderBuilderType {
    BITMAP("bitmap", BitmapProvider.Builder::fromJson),
    TTF("ttf", TrueTypeGlyphProviderBuilder::fromJson),
    SPACE("space", SpaceProvider::builderFromJson),
    LEGACY_UNICODE("legacy_unicode", LegacyUnicodeBitmapsProvider.Builder::fromJson);

    private static final Map<String, GlyphProviderBuilderType> BY_NAME = Util.make(Maps.newHashMap(), map -> {
        for (GlyphProviderBuilderType glyphProviderBuilderType : values()) {
            map.put(glyphProviderBuilderType.name, glyphProviderBuilderType);
        }
    });
    private final String name;
    private final Function<JsonObject, GlyphProviderBuilder> factory;

    GlyphProviderBuilderType(String name, Function<JsonObject, GlyphProviderBuilder> factory) {
        this.name = name;
        this.factory = factory;
    }

    public static GlyphProviderBuilderType byName(String type) {
        GlyphProviderBuilderType glyphProviderBuilderType = BY_NAME.get(type);
        if (glyphProviderBuilderType == null) {
            throw new IllegalArgumentException("Invalid type: " + type);
        } else {
            return glyphProviderBuilderType;
        }
    }

    public GlyphProviderBuilder create(JsonObject json) {
        return this.factory.apply(json);
    }
}

