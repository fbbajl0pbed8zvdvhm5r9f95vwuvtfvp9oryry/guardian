package com.mojang.blaze3d.font;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import it.unimi.dsi.fastutil.ints.Int2FloatMap;
import it.unimi.dsi.fastutil.ints.Int2FloatMaps;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.gui.font.providers.GlyphProviderBuilder;
import net.minecraft.util.GsonHelper;

@Environment(EnvType.CLIENT)
public class SpaceProvider implements GlyphProvider {
    static final EmptyGlyph SPACE_GLYPH = new EmptyGlyph();
    private final Int2ObjectMap<SpaceGlyphInfo> glyphs;

    public SpaceProvider(Int2FloatMap int2FloatMap) {
        this.glyphs = new Int2ObjectOpenHashMap(int2FloatMap.size());
        Int2FloatMaps.fastForEach(int2FloatMap, (entry) -> {
            float f = entry.getFloatValue();
            this.glyphs.put(entry.getIntKey(), () -> {
                return f;
            });
        });
    }

    @Nullable
    public GlyphInfo getGlyph(int i) {
        return (GlyphInfo)this.glyphs.get(i);
    }

    public IntSet getSupportedGlyphs() {
        return IntSets.unmodifiable(this.glyphs.keySet());
    }

    public static GlyphProviderBuilder builderFromJson(JsonObject jsonObject) {
        Int2FloatMap int2FloatMap = new Int2FloatOpenHashMap();
        JsonObject jsonObject2 = GsonHelper.getAsJsonObject(jsonObject, "advances");
        Iterator var3 = jsonObject2.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<String, JsonElement> entry = (Map.Entry)var3.next();
            int[] is = ((String)entry.getKey()).codePoints().toArray();
            if (is.length != 1) {
                throw new JsonParseException("Expected single codepoint, got " + Arrays.toString(is));
            }

            float f = GsonHelper.convertToFloat((JsonElement)entry.getValue(), "advance");
            int2FloatMap.put(is[0], f);
        }

        return (resourceManager) -> {
            return new SpaceProvider(int2FloatMap);
        };
    }

    @Environment(EnvType.CLIENT)
    private interface SpaceGlyphInfo extends GlyphInfo {
        default BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return SpaceProvider.SPACE_GLYPH;
        }
    }
}

