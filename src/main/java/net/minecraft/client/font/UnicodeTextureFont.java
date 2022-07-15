package net.minecraft.client.font;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class UnicodeTextureFont implements Font {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int field_32232 = 256;
    private static final int field_32233 = 256;
    private static final int field_32234 = 256;
    private static final byte field_37905 = 0;
    private final ResourceManager resourceManager;
    private final byte[] sizes;
    private final String template;
    private final Map<Identifier, NativeImage> images = Maps.newHashMap();

    public UnicodeTextureFont(ResourceManager resourceManager, byte[] sizes, String template) {
        this.resourceManager = resourceManager;
        this.sizes = sizes;
        this.template = template;

        for (int i = 0; i < 256; i++) {
            int j = i * 256;
            Identifier identifier = this.getImageId(j);

            try (
                InputStream inputStream = this.resourceManager.open(identifier);
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, inputStream);
            ) {
                if (nativeImage.getWidth() == 256 && nativeImage.getHeight() == 256) {
                    for (int k = 0; k < 256; k++) {
                        byte b = sizes[j + k];
                        if (b != 0 && getStart(b) > getEnd(b)) {
                            sizes[j + k] = 0;
                        }
                    }
                    continue;
                }
            } catch (IOException var15) {
            }

            Arrays.fill(sizes, j, j + 256, (byte)0);
        }
    }

    @Override
    public void close() {
        this.images.values().forEach(NativeImage::close);
    }

    private Identifier getImageId(int codePoint) {
        Identifier identifier = new Identifier(String.format(Locale.ROOT, this.template, String.format(Locale.ROOT, "%02x", codePoint / 256)));
        return new Identifier(identifier.getNamespace(), "textures/" + identifier.getPath());
    }

    @Nullable
    @Override
    public Glyph getGlyph(int codePoint) {
        if (codePoint >= 0 && codePoint < this.sizes.length) {
            byte b = this.sizes[codePoint];
            if (b != 0) {
                NativeImage nativeImage = this.images.computeIfAbsent(this.getImageId(codePoint), this::getGlyphImage);
                if (nativeImage != null) {
                    int i = getStart(b);
                    return new UnicodeTextureFont.UnicodeTextureGlyph(codePoint % 16 * 16 + i, (codePoint & 0xFF) / 16 * 16, getEnd(b) - i, 16, nativeImage);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    @Override
    public IntSet getProvidedGlyphs() {
        IntSet intSet = new IntOpenHashSet();

        for (int i = 0; i < this.sizes.length; i++) {
            if (this.sizes[i] != 0) {
                intSet.add(i);
            }
        }

        return intSet;
    }

    @Nullable
    private NativeImage getGlyphImage(Identifier glyphId) {
        try (InputStream inputStream = this.resourceManager.open(glyphId)) {
            return NativeImage.read(NativeImage.Format.RGBA, inputStream);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load texture {}", glyphId, iOException);
            return null;
        }
    }

    private static int getStart(byte size) {
        return size >> 4 & 15;
    }

    private static int getEnd(byte size) {
        return (size & 15) + 1;
    }

    @Environment(EnvType.CLIENT)
    public static class Loader implements FontLoader {
        private final Identifier sizes;
        private final String template;

        public Loader(Identifier sizes, String template) {
            this.sizes = sizes;
            this.template = template;
        }

        public static FontLoader fromJson(JsonObject json) {
            return new UnicodeTextureFont.Loader(new Identifier(JsonHelper.getString(json, "sizes")), getLegacyUnicodeTemplate(json));
        }

        private static String getLegacyUnicodeTemplate(JsonObject json) {
            String string = JsonHelper.getString(json, "template");

            try {
                String.format(Locale.ROOT, string, "");
                return string;
            } catch (IllegalFormatException illegalFormatException) {
                throw new JsonParseException("Invalid legacy unicode template supplied, expected single '%s': " + string);
            }
        }

        @Nullable
        @Override
        public Font load(ResourceManager manager) {
            try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().open(this.sizes)) {
                byte[] bs = inputStream.readNBytes(65536);
                return new UnicodeTextureFont(manager, bs, this.template);
            } catch (IOException iOException) {
                UnicodeTextureFont.LOGGER.error("Cannot load {}, unicode glyphs will not render correctly", this.sizes);
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    record UnicodeTextureGlyph(int unpackSkipPixels, int unpackSkipRows, int width, int height, NativeImage image) implements Glyph {
        @Override
        public float getAdvance() {
            return this.width / 2 + 1;
        }

        @Override
        public float getShadowOffset() {
            return 0.5F;
        }

        @Override
        public float getBoldOffset() {
            return 0.5F;
        }

        @Override
        public GlyphRenderer bake(Function<RenderableGlyph, GlyphRenderer> glyphRendererGetter) {
            return glyphRendererGetter.apply(
                new RenderableGlyph() {
                    @Override
                    public float getOversample() {
                        return 2.0F;
                    }

                    @Override
                    public int getWidth() {
                        return UnicodeTextureGlyph.this.width;
                    }

                    @Override
                    public int getHeight() {
                        return UnicodeTextureGlyph.this.height;
                    }

                    @Override
                    public void upload(int x, int y) {
                        UnicodeTextureGlyph.this.image
                            .upload(
                                0,
                                x,
                                y,
                                UnicodeTextureGlyph.this.unpackSkipPixels,
                                UnicodeTextureGlyph.this.unpackSkipRows,
                                UnicodeTextureGlyph.this.width,
                                UnicodeTextureGlyph.this.height,
                                false,
                                false
                            );
                    }

                    @Override
                    public boolean hasColor() {
                        return UnicodeTextureGlyph.this.image.getFormat().getChannelCount() > 1;
                    }
                }
            );
        }
    }
}

