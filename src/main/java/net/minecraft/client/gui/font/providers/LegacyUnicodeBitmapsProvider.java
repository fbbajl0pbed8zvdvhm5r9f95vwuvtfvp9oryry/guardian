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

    public LegacyUnicodeBitmapsProvider(ResourceManager resourceManager, byte[] bs, String string) {
        this.resourceManager = resourceManager;
        this.sizes = bs;
        this.texturePattern = string;

        for(int i = 0; i < 256; ++i) {
            int j = i * 256;
            ResourceLocation resourceLocation = this.getSheetLocation(j);

            try {
                InputStream inputStream = this.resourceManager.open(resourceLocation);

                label92: {
                    try {
                        label105: {
                            NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, inputStream);

                            label106: {
                                try {
                                    if (nativeImage.getWidth() != 256 || nativeImage.getHeight() != 256) {
                                        break label106;
                                    }

                                    for(int k = 0; k < 256; ++k) {
                                        byte b = bs[j + k];
                                        if (b != 0 && getLeft(b) > getRight(b)) {
                                            bs[j + k] = 0;
                                        }
                                    }
                                } catch (Throwable var13) {
                                    if (nativeImage != null) {
                                        try {
                                            nativeImage.close();
                                        } catch (Throwable var12) {
                                            var13.addSuppressed(var12);
                                        }
                                    }

                                    throw var13;
                                }

                                if (nativeImage != null) {
                                    nativeImage.close();
                                }
                                break label105;
                            }

                            if (nativeImage != null) {
                                nativeImage.close();
                            }
                            break label92;
                        }
                    } catch (Throwable var14) {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable var11) {
                                var14.addSuppressed(var11);
                            }
                        }

                        throw var14;
                    }

                    if (inputStream != null) {
                        inputStream.close();
                    }
                    continue;
                }

                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException var15) {
            }

            Arrays.fill(bs, j, j + 256, (byte)0);
        }

    }

    public void close() {
        this.textures.values().forEach(NativeImage::close);
    }

    private ResourceLocation getSheetLocation(int i) {
        ResourceLocation resourceLocation = new ResourceLocation(String.format(Locale.ROOT, this.texturePattern, String.format(Locale.ROOT, "%02x", i / 256)));
        return new ResourceLocation(resourceLocation.getNamespace(), "textures/" + resourceLocation.getPath());
    }

    @Nullable
    public GlyphInfo getGlyph(int i) {
        if (i >= 0 && i < this.sizes.length) {
            byte b = this.sizes[i];
            if (b != 0) {
                NativeImage nativeImage = (NativeImage)this.textures.computeIfAbsent(this.getSheetLocation(i), this::loadTexture);
                if (nativeImage != null) {
                    int j = getLeft(b);
                    return new Glyph(i % 16 * 16 + j, (i & 255) / 16 * 16, getRight(b) - j, 16, nativeImage);
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public IntSet getSupportedGlyphs() {
        IntSet intSet = new IntOpenHashSet();

        for(int i = 0; i < this.sizes.length; ++i) {
            if (this.sizes[i] != 0) {
                intSet.add(i);
            }
        }

        return intSet;
    }

    @Nullable
    private NativeImage loadTexture(ResourceLocation resourceLocation) {
        try {
            InputStream inputStream = this.resourceManager.open(resourceLocation);

            NativeImage var3;
            try {
                var3 = NativeImage.read(NativeImage.Format.RGBA, inputStream);
            } catch (Throwable var6) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                    }
                }

                throw var6;
            }

            if (inputStream != null) {
                inputStream.close();
            }

            return var3;
        } catch (IOException var7) {
            LOGGER.error((String)"Couldn't load texture {}", (Object)resourceLocation, (Object)var7);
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
    static record Glyph(int sourceX, int sourceY, int width, int height, NativeImage source) implements GlyphInfo {
        Glyph(int i, int j, int k, int l, NativeImage nativeImage) {
            this.sourceX = i;
            this.sourceY = j;
            this.width = k;
            this.height = l;
            this.source = nativeImage;
        }

        public float getAdvance() {
            return (float)(this.width / 2 + 1);
        }

        public float getShadowOffset() {
            return 0.5F;
        }

        public float getBoldOffset() {
            return 0.5F;
        }

        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> function) {
            return (BakedGlyph)function.apply(new SheetGlyphInfo() {
                public float getOversample() {
                    return 2.0F;
                }

                public int getPixelWidth() {
                    return Glyph.this.width;
                }

                public int getPixelHeight() {
                    return Glyph.this.height;
                }

                public void upload(int i, int j) {
                    Glyph.this.source.upload(0, i, j, Glyph.this.sourceX, Glyph.this.sourceY, Glyph.this.width, Glyph.this.height, false, false);
                }

                public boolean isColored() {
                    return Glyph.this.source.format().components() > 1;
                }
            });
        }

        public int sourceX() {
            return this.sourceX;
        }

        public int sourceY() {
            return this.sourceY;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }

        public NativeImage source() {
            return this.source;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Builder implements GlyphProviderBuilder {
        private final ResourceLocation metadata;
        private final String texturePattern;

        public Builder(ResourceLocation resourceLocation, String string) {
            this.metadata = resourceLocation;
            this.texturePattern = string;
        }

        public static GlyphProviderBuilder fromJson(JsonObject jsonObject) {
            return new Builder(new ResourceLocation(GsonHelper.getAsString(jsonObject, "sizes")), getTemplate(jsonObject));
        }

        private static String getTemplate(JsonObject jsonObject) {
            String string = GsonHelper.getAsString(jsonObject, "template");

            try {
                String.format(Locale.ROOT, string, "");
                return string;
            } catch (IllegalFormatException var3) {
                throw new JsonParseException("Invalid legacy unicode template supplied, expected single '%s': " + string);
            }
        }

        @Nullable
        public GlyphProvider create(ResourceManager resourceManager) {
            try {
                InputStream inputStream = Minecraft.getInstance().getResourceManager().open(this.metadata);

                LegacyUnicodeBitmapsProvider var4;
                try {
                    byte[] bs = inputStream.readNBytes(65536);
                    var4 = new LegacyUnicodeBitmapsProvider(resourceManager, bs, this.texturePattern);
                } catch (Throwable var6) {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var5) {
                            var6.addSuppressed(var5);
                        }
                    }

                    throw var6;
                }

                if (inputStream != null) {
                    inputStream.close();
                }

                return var4;
            } catch (IOException var7) {
                LegacyUnicodeBitmapsProvider.LOGGER.error((String)"Cannot load {}, unicode glyphs will not render correctly", (Object)this.metadata);
                return null;
            }
        }
    }
}

