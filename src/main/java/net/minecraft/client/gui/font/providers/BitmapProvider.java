package net.minecraft.client.gui.font.providers;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class BitmapProvider implements GlyphProvider {
    static final Logger LOGGER = LogUtils.getLogger();
    private final NativeImage image;
    private final Int2ObjectMap<BitmapProvider.Glyph> glyphs;

    BitmapProvider(NativeImage image, Int2ObjectMap<BitmapProvider.Glyph> glyphs) {
        this.image = image;
        this.glyphs = glyphs;
    }

    @Override
    public void close() {
        this.image.close();
    }

    @Nullable
    @Override
    public GlyphInfo getGlyph(int character) {
        return this.glyphs.get(character);
    }

    @Override
    public IntSet getSupportedGlyphs() {
        return IntSets.unmodifiable(this.glyphs.keySet());
    }

    @Environment(EnvType.CLIENT)
    public static class Builder implements GlyphProviderBuilder {
        private final ResourceLocation texture;
        private final List<int[]> chars;
        private final int height;
        private final int ascent;

        public Builder(ResourceLocation texture, int height, int ascent, List<int[]> chars) {
            this.texture = new ResourceLocation(texture.getNamespace(), "textures/" + texture.getPath());
            this.chars = chars;
            this.height = height;
            this.ascent = ascent;
        }

        public static BitmapProvider.Builder fromJson(JsonObject json) {
            int i = GsonHelper.getAsInt(json, "height", 8);
            int j = GsonHelper.getAsInt(json, "ascent");
            if (j > i) {
                throw new JsonParseException("Ascent " + j + " higher than height " + i);
            }

            List<int[]> list = Lists.newArrayList();
            JsonArray jsonArray = GsonHelper.getAsJsonArray(json, "chars");

            for (int k = 0; k < jsonArray.size(); k++) {
                String string = GsonHelper.convertToString(jsonArray.get(k), "chars[" + k + "]");
                int[] is = string.codePoints().toArray();
                if (k > 0) {
                    int l = list.get(0).length;
                    if (is.length != l) {
                        throw new JsonParseException(
                            "Elements of chars have to be the same length (found: " + is.length + ", expected: " + l + "), pad with space or \\u0000"
                        );
                    }
                }

                list.add(is);
            }

            if (!list.isEmpty() && list.get(0).length != 0) {
                return new BitmapProvider.Builder(new ResourceLocation(GsonHelper.getAsString(json, "file")), i, j, list);
            } else {
                throw new JsonParseException("Expected to find data in chars, found none.");
            }
        }

        @Nullable
        @Override
        public GlyphProvider create(ResourceManager resourceManager) {
            try (InputStream inputStream = resourceManager.open(this.texture)) {
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, inputStream);
                int i = nativeImage.getWidth();
                int j = nativeImage.getHeight();
                int k = i / this.chars.get(0).length;
                int l = j / this.chars.size();
                float f = (float)this.height / l;
                Int2ObjectMap<BitmapProvider.Glyph> int2ObjectMap = new Int2ObjectOpenHashMap<>();

                for (int m = 0; m < this.chars.size(); m++) {
                    int n = 0;

                    for (int o : this.chars.get(m)) {
                        int p = n++;
                        if (o != 0) {
                            int q = this.getActualGlyphWidth(nativeImage, k, l, p, m);
                            BitmapProvider.Glyph glyph = int2ObjectMap.put(
                                o, new BitmapProvider.Glyph(f, nativeImage, p * k, m * l, k, l, (int)(0.5 + q * f) + 1, this.ascent)
                            );
                            if (glyph != null) {
                                BitmapProvider.LOGGER.warn("Codepoint '{}' declared multiple times in {}", Integer.toHexString(o), this.texture);
                            }
                        }
                    }
                }

                return new BitmapProvider(nativeImage, int2ObjectMap);
            } catch (IOException iOException) {
                throw new RuntimeException(iOException.getMessage());
            }
        }

        private int getActualGlyphWidth(NativeImage nativeImage, int charWidth, int charHeightInsp, int column, int row) {
            int i;
            for (i = charWidth - 1; i >= 0; i--) {
                int j = column * charWidth + i;

                for (int k = 0; k < charHeightInsp; k++) {
                    int l = row * charHeightInsp + k;
                    if (nativeImage.getLuminanceOrAlpha(j, l) != 0) {
                        return i + 1;
                    }
                }
            }

            return i + 1;
        }
    }

    @Environment(EnvType.CLIENT)
    record Glyph(float scale, NativeImage image, int offsetX, int offsetY, int width, int height, int advance, int ascent) implements GlyphInfo {
        @Override
        public float getAdvance() {
            return this.advance;
        }

        @Override
        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return function.apply(new SheetGlyphInfo() {
                @Override
                public float getOversample() {
                    return 1.0F / Glyph.this.scale;
                }

                @Override
                public int getPixelWidth() {
                    return Glyph.this.width;
                }

                @Override
                public int getPixelHeight() {
                    return Glyph.this.height;
                }

                @Override
                public float getBearingY() {
                    return SheetGlyphInfo.super.getBearingY() + 7.0F - Glyph.this.ascent;
                }

                @Override
                public void upload(int xOffset, int yOffset) {
                    Glyph.this.image.upload(0, xOffset, yOffset, Glyph.this.offsetX, Glyph.this.offsetY, Glyph.this.width, Glyph.this.height, false, false);
                }

                @Override
                public boolean isColored() {
                    return Glyph.this.image.format().components() > 1;
                }
            });
        }
    }
}

