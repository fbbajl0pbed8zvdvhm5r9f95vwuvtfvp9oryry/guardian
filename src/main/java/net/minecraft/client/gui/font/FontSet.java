package net.minecraft.client.gui.font;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.RawGlyph;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.gui.font.glyphs.MissingGlyph;
import net.minecraft.client.gui.font.glyphs.WhiteGlyph;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class FontSet implements AutoCloseable {
    private static final EmptyGlyph SPACE_GLYPH = new EmptyGlyph();
    private static final GlyphInfo SPACE_INFO = () -> 4.0F;
    private static final GlyphInfo ZERO_WIDTH_NO_JOIN_INFO = () -> 0.0F;
    private static final int ZERO_WIDTH_NO_JOIN_CODEPOINT = 8204;
    private static final Random RANDOM = new Random();
    private final TextureManager textureManager;
    private final ResourceLocation name;
    private BakedGlyph missingGlyph;
    private BakedGlyph whiteGlyph;
    private final List<GlyphProvider> providers = Lists.newArrayList();
    private final Int2ObjectMap<BakedGlyph> glyphs = new Int2ObjectOpenHashMap<>();
    private final Int2ObjectMap<GlyphInfo> glyphInfos = new Int2ObjectOpenHashMap<>();
    private final Int2ObjectMap<IntList> glyphsByWidth = new Int2ObjectOpenHashMap<>();
    private final List<FontTexture> textures = Lists.newArrayList();

    public FontSet(TextureManager textureManager, ResourceLocation name) {
        this.textureManager = textureManager;
        this.name = name;
    }

    public void reload(List<GlyphProvider> glyphProviders) {
        this.closeProviders();
        this.closeTextures();
        this.glyphs.clear();
        this.glyphInfos.clear();
        this.glyphsByWidth.clear();
        this.missingGlyph = this.stitch(MissingGlyph.INSTANCE);
        this.whiteGlyph = this.stitch(WhiteGlyph.INSTANCE);
        IntSet intSet = new IntOpenHashSet();

        for (GlyphProvider glyphProvider : glyphProviders) {
            intSet.addAll(glyphProvider.getSupportedGlyphs());
        }

        Set<GlyphProvider> set = Sets.newHashSet();
        intSet.forEach(character -> {
            for (GlyphProvider glyphProviderx : glyphProviders) {
                GlyphInfo glyphInfo = this.getGlyphInfoForSpace(character);
                if (glyphInfo == null) {
                    glyphInfo = glyphProviderx.getGlyph(character);
                }

                if (glyphInfo != null) {
                    set.add(glyphProviderx);
                    if (glyphInfo != MissingGlyph.INSTANCE) {
                        this.glyphsByWidth.computeIfAbsent(Mth.ceil(glyphInfo.getAdvance(false)), entry -> new IntArrayList()).add(character);
                    }
                    break;
                }
            }
        });
        glyphProviders.stream().filter(set::contains).forEach(this.providers::add);
    }

    @Override
    public void close() {
        this.closeProviders();
        this.closeTextures();
    }

    private void closeProviders() {
        for (GlyphProvider glyphProvider : this.providers) {
            glyphProvider.close();
        }

        this.providers.clear();
    }

    private void closeTextures() {
        for (FontTexture fontTexture : this.textures) {
            fontTexture.close();
        }

        this.textures.clear();
    }

    @Nullable
    private GlyphInfo getGlyphInfoForSpace(int space) {
        return switch (space) {
            case 32 -> SPACE_INFO;
            case 8204 -> ZERO_WIDTH_NO_JOIN_INFO;
            default -> null;
        };
    }

    public GlyphInfo getGlyphInfo(int character) {
        return this.glyphInfos.computeIfAbsent(character, charz -> {
            GlyphInfo glyphInfo = this.getGlyphInfoForSpace(charz);
            return glyphInfo == null ? this.getRaw(charz) : glyphInfo;
        });
    }

    private RawGlyph getRaw(int character) {
        for (GlyphProvider glyphProvider : this.providers) {
            RawGlyph rawGlyph = glyphProvider.getGlyph(character);
            if (rawGlyph != null) {
                return rawGlyph;
            }
        }

        return MissingGlyph.INSTANCE;
    }

    public BakedGlyph getGlyph(int character) {
        return this.glyphs.computeIfAbsent(character, charz -> {
            return switch (charz) {
                case 32, 8204 -> SPACE_GLYPH;
                default -> this.stitch(this.getRaw(charz));
            };
        });
    }

    private BakedGlyph stitch(RawGlyph glyphInfo) {
        for (FontTexture fontTexture : this.textures) {
            BakedGlyph bakedGlyph = fontTexture.add(glyphInfo);
            if (bakedGlyph != null) {
                return bakedGlyph;
            }
        }

        FontTexture fontTexture2 = new FontTexture(
            new ResourceLocation(this.name.getNamespace(), this.name.getPath() + "/" + this.textures.size()), glyphInfo.isColored()
        );
        this.textures.add(fontTexture2);
        this.textureManager.register(fontTexture2.getName(), fontTexture2);
        BakedGlyph bakedGlyph2 = fontTexture2.add(glyphInfo);
        return bakedGlyph2 == null ? this.missingGlyph : bakedGlyph2;
    }

    public BakedGlyph getRandomGlyph(GlyphInfo glyph) {
        IntList intList = this.glyphsByWidth.get(Mth.ceil(glyph.getAdvance(false)));
        return intList != null && !intList.isEmpty() ? this.getGlyph(intList.getInt(RANDOM.nextInt(intList.size()))) : this.missingGlyph;
    }

    public BakedGlyph whiteGlyph() {
        return this.whiteGlyph;
    }
}

