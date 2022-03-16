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
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class BitmapProvider implements GlyphProvider {
    static final Logger LOGGER = LogUtils.getLogger();
    private final NativeImage image;
    private final Int2ObjectMap<Glyph> glyphs;

    BitmapProvider(NativeImage nativeImage, Int2ObjectMap<Glyph> int2ObjectMap) {
        this.image = nativeImage;
        this.glyphs = int2ObjectMap;
    }

    public void close() {
        this.image.close();
    }

    @Nullable
    public GlyphInfo getGlyph(int i) {
        return (GlyphInfo)this.glyphs.get(i);
    }

    public IntSet getSupportedGlyphs() {
        return IntSets.unmodifiable(this.glyphs.keySet());
    }

    @Environment(EnvType.CLIENT)
    private static record Glyph(float scale, NativeImage image, int offsetX, int offsetY, int width, int height, int advance, int ascent) implements GlyphInfo {
        Glyph(float f, NativeImage nativeImage, int i, int j, int k, int l, int m, int n) {
            this.scale = f;
            this.image = nativeImage;
            this.offsetX = i;
            this.offsetY = j;
            this.width = k;
            this.height = l;
            this.advance = m;
            this.ascent = n;
        }

        public float getAdvance() {
            return (float)this.advance;
        }

        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return (BakedGlyph)function.apply(new SheetGlyphInfo() {
                public float getOversample() {
                    return 1.0F / Glyph.this.scale;
                }

                public int getPixelWidth() {
                    return Glyph.this.width;
                }

                public int getPixelHeight() {
                    return Glyph.this.height;
                }

                public float getBearingY() {
                    return SheetGlyphInfo.super.getBearingY() + 7.0F - (float)Glyph.this.ascent;
                }

                public void upload(int i, int j) {
                    Glyph.this.image.upload(0, i, j, Glyph.this.offsetX, Glyph.this.offsetY, Glyph.this.width, Glyph.this.height, false, false);
                }

                public boolean isColored() {
                    return Glyph.this.image.format().components() > 1;
                }
            });
        }

        public float scale() {
            return this.scale;
        }

        public NativeImage image() {
            return this.image;
        }

        public int offsetX() {
            return this.offsetX;
        }

        public int offsetY() {
            return this.offsetY;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }

        public int advance() {
            return this.advance;
        }

        public int ascent() {
            return this.ascent;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Builder implements GlyphProviderBuilder {
        private final ResourceLocation texture;
        private final List<int[]> chars;
        private final int height;
        private final int ascent;

        public Builder(ResourceLocation resourceLocation, int i, int j, List<int[]> list) {
            this.texture = new ResourceLocation(resourceLocation.getNamespace(), "textures/" + resourceLocation.getPath());
            this.chars = list;
            this.height = i;
            this.ascent = j;
        }

        public static Builder fromJson(JsonObject jsonObject) {
            int i = GsonHelper.getAsInt(jsonObject, "height", 8);
            int j = GsonHelper.getAsInt(jsonObject, "ascent");
            if (j > i) {
                throw new JsonParseException("Ascent " + j + " higher than height " + i);
            } else {
                List<int[]> list = Lists.newArrayList();
                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "chars");

                for(int k = 0; k < jsonArray.size(); ++k) {
                    String string = GsonHelper.convertToString(jsonArray.get(k), "chars[" + k + "]");
                    int[] is = string.codePoints().toArray();
                    if (k > 0) {
                        int l = ((int[])list.get(0)).length;
                        if (is.length != l) {
                            throw new JsonParseException("Elements of chars have to be the same length (found: " + is.length + ", expected: " + l + "), pad with space or \\u0000");
                        }
                    }

                    list.add(is);
                }

                if (!list.isEmpty() && ((int[])list.get(0)).length != 0) {
                    return new Builder(new ResourceLocation(GsonHelper.getAsString(jsonObject, "file")), i, j, list);
                } else {
                    throw new JsonParseException("Expected to find data in chars, found none.");
                }
            }
        }

        @Nullable
        public GlyphProvider create(ResourceManager resourceManager) {
            try {
                Resource resource = resourceManager.getResource(this.texture);

                BitmapProvider var22;
                try {
                    NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, resource.getInputStream());
                    int i = nativeImage.getWidth();
                    int j = nativeImage.getHeight();
                    int k = i / ((int[])this.chars.get(0)).length;
                    int l = j / this.chars.size();
                    float f = (float)this.height / (float)l;
                    Int2ObjectMap<Glyph> int2ObjectMap = new Int2ObjectOpenHashMap();
                    int m = 0;

                    while(true) {
                        if (m >= this.chars.size()) {
                            var22 = new BitmapProvider(nativeImage, int2ObjectMap);
                            break;
                        }

                        int n = 0;
                        int[] var12 = (int[])this.chars.get(m);
                        int var13 = var12.length;

                        for(int var14 = 0; var14 < var13; ++var14) {
                            int o = var12[var14];
                            int p = n++;
                            if (o != 0 && o != 32) {
                                int q = this.getActualGlyphWidth(nativeImage, k, l, p, m);
                                Glyph glyph = (Glyph)int2ObjectMap.put(o, new Glyph(f, nativeImage, p * k, m * l, k, l, (int)(0.5 + (double)((float)q * f)) + 1, this.ascent));
                                if (glyph != null) {
                                    BitmapProvider.LOGGER.warn((String)"Codepoint '{}' declared multiple times in {}", (Object)Integer.toHexString(o), (Object)this.texture);
                                }
                            }
                        }

                        ++m;
                    }
                } catch (Throwable var20) {
                    if (resource != null) {
                        try {
                            resource.close();
                        } catch (Throwable var19) {
                            var20.addSuppressed(var19);
                        }
                    }

                    throw var20;
                }

                if (resource != null) {
                    resource.close();
                }

                return var22;
            } catch (IOException var21) {
                throw new RuntimeException(var21.getMessage());
            }
        }

        private int getActualGlyphWidth(NativeImage nativeImage, int i, int j, int k, int l) {
            int m;
            for(m = i - 1; m >= 0; --m) {
                int n = k * i + m;

                for(int o = 0; o < j; ++o) {
                    int p = l * j + o;
                    if (nativeImage.getLuminanceOrAlpha(n, p) != 0) {
                        return m + 1;
                    }
                }
            }

            return m + 1;
        }
    }
}

