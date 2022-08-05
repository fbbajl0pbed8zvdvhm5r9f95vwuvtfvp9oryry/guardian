package net.minecraft.client.gui.font.providers;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class LegacyUnicodeBitmapsProvider implements GlyphProvider {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int UNICODE_SHEETS = 256;
    private static final int CODEPOINTS_PER_SHEET = 256;
    private static final int TEXTURE_SIZE = 256;
    private static final byte NO_GLYPH = 0;
    private final ResourceManager resourceManager;
    private final byte[] sizes;
    private final String texturePattern;
    private final Map<ResourceLocation, NativeImage> textures = Maps.newHashMap();

    public LegacyUnicodeBitmapsProvider(ResourceManager resourceManager, byte[] sizes, String texturePattern) {
        this.resourceManager = resourceManager;
        this.sizes = sizes;
        this.texturePattern = texturePattern;

        for (int i = 0; i < 256; i++) {
            int j = i * 256;
            ResourceLocation resourceLocation = this.getSheetLocation(j);

            try (
                InputStream inputStream = this.resourceManager.open(resourceLocation);
                NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, inputStream);
            ) {
                if (nativeImage.getWidth() == 256 && nativeImage.getHeight() == 256) {
                    for (int k = 0; k < 256; k++) {
                        byte b = sizes[j + k];
                        if (b != 0 && getLeft(b) > getRight(b)) {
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
        this.textures.values().forEach(NativeImage::close);
    }

    private ResourceLocation getSheetLocation(int i) {
        ResourceLocation resourceLocation = new ResourceLocation(String.format(Locale.ROOT, this.texturePattern, String.format(Locale.ROOT, "%02x", i / 256)));
        return new ResourceLocation(resourceLocation.getNamespace(), "textures/" + resourceLocation.getPath());
    }

    @Nullable
    @Override
    public GlyphInfo getGlyph(int character) {
        if (character >= 0 && character < this.sizes.length) {
            byte b = this.sizes[character];
            if (b != 0) {
                NativeImage nativeImage = this.textures.computeIfAbsent(this.getSheetLocation(character), this::loadTexture);
                if (nativeImage != null) {
                    int i = getLeft(b);
                    return new LegacyUnicodeBitmapsProvider.Glyph(character % 16 * 16 + i, (character & 0xFF) / 16 * 16, getRight(b) - i, 16, nativeImage);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    @Override
    public IntSet getSupportedGlyphs() {
        IntSet intSet = new IntOpenHashSet();

        for (int i = 0; i < this.sizes.length; i++) {
            if (this.sizes[i] != 0) {
                intSet.add(i);
            }
        }

        return intSet;
    }

    @Nullable
    private NativeImage loadTexture(ResourceLocation location) {
        try (InputStream inputStream = this.resourceManager.open(location)) {
            return NativeImage.read(NativeImage.Format.RGBA, inputStream);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load texture {}", location, iOException);
            return null;
        }
    }

    private static int getLeft(byte b) {
        return b >> 4 & 15;
    }

    private static int getRight(byte b) {
        return (b & 15) + 1;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder implements GlyphProviderBuilder {
        private final ResourceLocation metadata;
        private final String texturePattern;

        public Builder(ResourceLocation metadata, String texturePattern) {
            this.metadata = metadata;
            this.texturePattern = texturePattern;
        }

        public static GlyphProviderBuilder fromJson(JsonObject json) {
            return new LegacyUnicodeBitmapsProvider.Builder(new ResourceLocation(GsonHelper.getAsString(json, "sizes")), getTemplate(json));
        }

        private static String getTemplate(JsonObject json) {
            String string = GsonHelper.getAsString(json, "template");

            try {
                String.format(Locale.ROOT, string, "");
                return string;
            } catch (IllegalFormatException illegalFormatException) {
                throw new JsonParseException("Invalid legacy unicode template supplied, expected single '%s': " + string);
            }
        }

        @Nullable
        @Override
        public GlyphProvider create(ResourceManager resourceManager) {
            try (InputStream inputStream = Minecraft.getInstance().getResourceManager().open(this.metadata)) {
                byte[] bs = inputStream.readNBytes(65536);
                return new LegacyUnicodeBitmapsProvider(resourceManager, bs, this.texturePattern);
            } catch (IOException iOException) {
                LegacyUnicodeBitmapsProvider.LOGGER.error("Cannot load {}, unicode glyphs will not render correctly", this.metadata);
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    record Glyph(int sourceX, int sourceY, int width, int height, NativeImage source) implements GlyphInfo {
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
        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return function.apply(new SheetGlyphInfo() {
                @Override
                public float getOversample() {
                    return 2.0F;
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
                public void upload(int xOffset, int yOffset) {
                    Glyph.this.source.upload(0, xOffset, yOffset, Glyph.this.sourceX, Glyph.this.sourceY, Glyph.this.width, Glyph.this.height, false, false);
                }

                @Override
                public boolean isColored() {
                    return Glyph.this.source.format().components() > 1;
                }
            });
        }
    }
}

