package net.minecraft.client.gui.font.providers;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class LegacyUnicodeBitmapsProvider implements GlyphProvider {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int UNICODE_SHEETS = 256;
    private static final int CODEPOINTS_PER_SHEET = 256;
    private static final int TEXTURE_SIZE = 256;
    private static final byte NO_GLYPH = 0;
    private static final int TOTAL_CODEPOINTS = 65536;
    private final byte[] sizes;
    private final LegacyUnicodeBitmapsProvider.Sheet[] sheets = new LegacyUnicodeBitmapsProvider.Sheet[256];

    public LegacyUnicodeBitmapsProvider(ResourceManager resourceManager, byte[] sizes, String texturePattern) {
        this.sizes = sizes;
        Set<ResourceLocation> set = new HashSet<>();

        for (int i = 0; i < 256; i++) {
            int j = i * 256;
            set.add(getSheetLocation(texturePattern, j));
        }

        String string = getCommonSearchPrefix(set);
        Map<ResourceLocation, CompletableFuture<NativeImage>> map = new HashMap<>();
        resourceManager.listResources(string, set::contains).forEach((location, resource) -> map.put(location, CompletableFuture.supplyAsync(() -> {
            try (InputStream inputStream = resource.open()) {
                return NativeImage.read(NativeImage.Format.RGBA, inputStream);
            } catch (IOException iOException) {
                LOGGER.error("Failed to read resource {} from pack {}", location, resource.sourcePackId());
                return null;
            }
        }, Util.backgroundExecutor())));
        List<CompletableFuture<?>> list = new ArrayList<>(256);

        for (int k = 0; k < 256; k++) {
            int l = k * 256;
            int m = k;
            ResourceLocation resourceLocation = getSheetLocation(texturePattern, l);
            CompletableFuture<NativeImage> completableFuture = map.get(resourceLocation);
            if (completableFuture != null) {
                list.add(completableFuture.thenAcceptAsync(nativeImage -> {
                    if (nativeImage != null) {
                        if (nativeImage.getWidth() == 256 && nativeImage.getHeight() == 256) {
                            for (int kx = 0; kx < 256; kx++) {
                                byte b = sizes[l + kx];
                                if (b != 0 && getLeft(b) > getRight(b)) {
                                    sizes[l + kx] = 0;
                                }
                            }

                            this.sheets[m] = new LegacyUnicodeBitmapsProvider.Sheet(sizes, nativeImage);
                        } else {
                            nativeImage.close();
                            Arrays.fill(sizes, l, l + 256, (byte)0);
                        }
                    }
                }, Util.backgroundExecutor()));
            }
        }

        CompletableFuture.allOf(list.toArray(CompletableFuture[]::new)).join();
    }

    private static String getCommonSearchPrefix(Set<ResourceLocation> set) {
        String string = StringUtils.getCommonPrefix(set.stream().map(ResourceLocation::getPath).toArray(String[]::new));
        int i = string.lastIndexOf("/");
        return i == -1 ? "" : string.substring(0, i);
    }

    @Override
    public void close() {
        for (LegacyUnicodeBitmapsProvider.Sheet sheet : this.sheets) {
            if (sheet != null) {
                sheet.close();
            }
        }
    }

    private static ResourceLocation getSheetLocation(String string, int i) {
        String string2 = String.format(Locale.ROOT, "%02x", i / 256);
        ResourceLocation resourceLocation = new ResourceLocation(String.format(Locale.ROOT, string, string2));
        return resourceLocation.withPrefix("textures/");
    }

    @Nullable
    @Override
    public GlyphInfo getGlyph(int character) {
        if (character >= 0 && character < this.sizes.length) {
            int i = character / 256;
            LegacyUnicodeBitmapsProvider.Sheet sheet = this.sheets[i];
            return sheet != null ? sheet.getGlyph(character) : null;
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

    static int getLeft(byte b) {
        return b >> 4 & 15;
    }

    static int getRight(byte b) {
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

    @Environment(EnvType.CLIENT)
    static class Sheet implements AutoCloseable {
        private final byte[] sizes;
        private final NativeImage source;

        Sheet(byte[] sizes, NativeImage source) {
            this.sizes = sizes;
            this.source = source;
        }

        @Override
        public void close() {
            this.source.close();
        }

        @Nullable
        public GlyphInfo getGlyph(int index) {
            byte b = this.sizes[index];
            if (b != 0) {
                int i = LegacyUnicodeBitmapsProvider.getLeft(b);
                return new LegacyUnicodeBitmapsProvider.Glyph(
                    index % 16 * 16 + i, (index & 0xFF) / 16 * 16, LegacyUnicodeBitmapsProvider.getRight(b) - i, 16, this.source
                );
            } else {
                return null;
            }
        }
    }
}

