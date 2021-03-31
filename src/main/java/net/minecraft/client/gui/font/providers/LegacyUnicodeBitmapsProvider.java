package net.minecraft.client.gui.font.providers;

import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.RawGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LegacyUnicodeBitmapsProvider implements GlyphProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int UNICODE_SHEETS = 256;
    private static final int CHARS_PER_SHEET = 256;
    private static final int TEXTURE_SIZE = 256;
    private final ResourceManager resourceManager;
    private final byte[] sizes;
    private final String texturePattern;
    private final Map<ResourceLocation, NativeImage> textures = Maps.newHashMap();

    public LegacyUnicodeBitmapsProvider(ResourceManager resourceManager, byte[] bs, String string) {
        this.resourceManager = resourceManager;
        this.sizes = bs;
        this.texturePattern = string;

        label324:
        for(int i = 0; i < 256; ++i) {
            int j = i * 256;
            ResourceLocation resourceLocation = this.getSheetLocation(j);

            try {
                Resource resource = this.resourceManager.getResource(resourceLocation);
                Throwable var8 = null;

                try {
                    NativeImage nativeImage = NativeImage.read(NativeImage.Format.RGBA, resource.getInputStream());
                    Throwable var10 = null;

                    try {
                        if (nativeImage.getWidth() == 256 && nativeImage.getHeight() == 256) {
                            int k = 0;

                            while(true) {
                                if (k >= 256) {
                                    continue label324;
                                }

                                byte b = bs[j + k];
                                if (b != 0 && getLeft(b) > getRight(b)) {
                                    bs[j + k] = 0;
                                }

                                ++k;
                            }
                        }
                    } catch (Throwable var39) {
                        var10 = var39;
                        throw var39;
                    } finally {
                        if (nativeImage != null) {
                            if (var10 != null) {
                                try {
                                    nativeImage.close();
                                } catch (Throwable var38) {
                                    var10.addSuppressed(var38);
                                }
                            } else {
                                nativeImage.close();
                            }
                        }

                    }
                } catch (Throwable var41) {
                    var8 = var41;
                    throw var41;
                } finally {
                    if (resource != null) {
                        if (var8 != null) {
                            try {
                                resource.close();
                            } catch (Throwable var37) {
                                var8.addSuppressed(var37);
                            }
                        } else {
                            resource.close();
                        }
                    }

                }
            } catch (IOException var43) {
            }

            Arrays.fill(bs, j, j + 256, (byte)0);
        }

    }

    public void close() {
        this.textures.values().forEach(NativeImage::close);
    }

    private ResourceLocation getSheetLocation(int i) {
        ResourceLocation resourceLocation = new ResourceLocation(String.format(this.texturePattern, String.format("%02x", i / 256)));
        return new ResourceLocation(resourceLocation.getNamespace(), "textures/" + resourceLocation.getPath());
    }

    @Nullable
    public RawGlyph getGlyph(int i) {
        if (i >= 0 && i <= 65535) {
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

        for(int i = 0; i < 65535; ++i) {
            if (this.sizes[i] != 0) {
                intSet.add(i);
            }
        }

        return intSet;
    }

    @Nullable
    private NativeImage loadTexture(ResourceLocation resourceLocation) {
        try {
            Resource resource = this.resourceManager.getResource(resourceLocation);
            Throwable var3 = null;

            NativeImage var4;
            try {
                var4 = NativeImage.read(NativeImage.Format.RGBA, resource.getInputStream());
            } catch (Throwable var14) {
                var3 = var14;
                throw var14;
            } finally {
                if (resource != null) {
                    if (var3 != null) {
                        try {
                            resource.close();
                        } catch (Throwable var13) {
                            var3.addSuppressed(var13);
                        }
                    } else {
                        resource.close();
                    }
                }

            }

            return var4;
        } catch (IOException var16) {
            LOGGER.error((String)"Couldn't load texture {}", (Object)resourceLocation, (Object)var16);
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
    static class Glyph implements RawGlyph {
        private final int width;
        private final int height;
        private final int sourceX;
        private final int sourceY;
        private final NativeImage source;

        private Glyph(int i, int j, int k, int l, NativeImage nativeImage) {
            this.width = k;
            this.height = l;
            this.sourceX = i;
            this.sourceY = j;
            this.source = nativeImage;
        }

        public float getOversample() {
            return 2.0F;
        }

        public int getPixelWidth() {
            return this.width;
        }

        public int getPixelHeight() {
            return this.height;
        }

        public float getAdvance() {
            return (float)(this.width / 2 + 1);
        }

        public void upload(int i, int j) {
            this.source.upload(0, i, j, this.sourceX, this.sourceY, this.width, this.height, false, false);
        }

        public boolean isColored() {
            return this.source.format().components() > 1;
        }

        public float getShadowOffset() {
            return 0.5F;
        }

        public float getBoldOffset() {
            return 0.5F;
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
            return new Builder(new ResourceLocation(GsonHelper.getAsString(jsonObject, "sizes")), GsonHelper.getAsString(jsonObject, "template"));
        }

        @Nullable
        public GlyphProvider create(ResourceManager resourceManager) {
            try {
                Resource resource = Minecraft.getInstance().getResourceManager().getResource(this.metadata);
                Throwable var3 = null;

                LegacyUnicodeBitmapsProvider var5;
                try {
                    byte[] bs = new byte[65536];
                    resource.getInputStream().read(bs);
                    var5 = new LegacyUnicodeBitmapsProvider(resourceManager, bs, this.texturePattern);
                } catch (Throwable var15) {
                    var3 = var15;
                    throw var15;
                } finally {
                    if (resource != null) {
                        if (var3 != null) {
                            try {
                                resource.close();
                            } catch (Throwable var14) {
                                var3.addSuppressed(var14);
                            }
                        } else {
                            resource.close();
                        }
                    }

                }

                return var5;
            } catch (IOException var17) {
                LegacyUnicodeBitmapsProvider.LOGGER.error((String)"Cannot load {}, unicode glyphs will not render correctly", (Object)this.metadata);
                return null;
            }
        }
    }
}

