package net.minecraft.client.gui.font;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.glyphs.BakeableGlyph;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.SpecialGlyphs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class FontSet implements AutoCloseable {
    private static final float LARGE_FORWARD_ADVANCE = 32.0F;
    final GlyphStitcher stitcher;
    private final ResourceLocation name;
    private List<GlyphProvider.Conditional> allProviders = List.of();
    private List<GlyphProvider> activeProviders = List.of();
    private final Int2ObjectMap<IntList> glyphsByWidth = new Int2ObjectOpenHashMap<>();
    private final CodepointMap<FontSet.SelectedGlyphs> glyphCache = new CodepointMap<>(FontSet.SelectedGlyphs[]::new, FontSet.SelectedGlyphs[][]::new);
    private final IntFunction<FontSet.SelectedGlyphs> glyphGetter = this::computeGlyphInfo;
    final FontSet.BakeableGlyphImpl missingGlyph;
    private final FontSet.SelectedGlyphs missingSelectedGlyphs;
    private final FontSet.BakeableGlyphImpl whiteGlyph;
    private final GlyphSource anyGlyphs = new FontSet.Source(false);
    private final GlyphSource nonFishyGlyphs = new FontSet.Source(true);

    public FontSet(GlyphStitcher glyphStitcher, ResourceLocation resourceLocation) {
        this.stitcher = glyphStitcher;
        this.name = resourceLocation;
        this.missingGlyph = new FontSet.BakeableGlyphImpl(SpecialGlyphs.MISSING);
        this.missingSelectedGlyphs = new FontSet.SelectedGlyphs(this.missingGlyph, this.missingGlyph);
        this.whiteGlyph = new FontSet.BakeableGlyphImpl(SpecialGlyphs.WHITE);
    }

    public void reload(List<GlyphProvider.Conditional> list, Set<FontOption> set) {
        this.allProviders = list;
        this.reload(set);
    }

    public void reload(Set<FontOption> set) {
        this.activeProviders = List.of();
        this.resetTextures();
        this.activeProviders = this.selectProviders(this.allProviders, set);
    }

    private void resetTextures() {
        this.stitcher.reset();
        this.glyphCache.clear();
        this.glyphsByWidth.clear();
        this.missingGlyph.forceBake();
        this.whiteGlyph.forceBake();
    }

    private List<GlyphProvider> selectProviders(List<GlyphProvider.Conditional> list, Set<FontOption> set) {
        IntSet intSet = new IntOpenHashSet();
        List<GlyphProvider> list2 = new ArrayList<>();

        for (GlyphProvider.Conditional conditional : list) {
            if (conditional.filter().apply(set)) {
                list2.add(conditional.provider());
                intSet.addAll(conditional.provider().getSupportedGlyphs());
            }
        }

        Set<GlyphProvider> set2 = Sets.newHashSet();
        intSet.forEach(i -> {
            for (GlyphProvider glyphProvider : list2) {
                GlyphInfo glyphInfo = glyphProvider.getGlyph(i);
                if (glyphInfo != null) {
                    set2.add(glyphProvider);
                    if (glyphInfo != SpecialGlyphs.MISSING) {
                        this.glyphsByWidth.computeIfAbsent(Mth.ceil(glyphInfo.getAdvance(false)), ix -> new IntArrayList()).add(i);
                    }
                    break;
                }
            }
        });
        return list2.stream().filter(set2::contains).toList();
    }

    @Override
    public void close() {
        this.stitcher.close();
    }

    private static boolean hasFishyAdvance(GlyphInfo glyphInfo) {
        float f = glyphInfo.getAdvance(false);
        if (!(f < 0.0F) && !(f > 32.0F)) {
            float g = glyphInfo.getAdvance(true);
            return g < 0.0F || g > 32.0F;
        } else {
            return true;
        }
    }

    private FontSet.SelectedGlyphs computeGlyphInfo(int i) {
        FontSet.BakeableGlyphImpl bakeableGlyphImpl = null;

        for (GlyphProvider glyphProvider : this.activeProviders) {
            GlyphInfo glyphInfo = glyphProvider.getGlyph(i);
            if (glyphInfo != null) {
                if (bakeableGlyphImpl == null) {
                    bakeableGlyphImpl = new FontSet.BakeableGlyphImpl(glyphInfo);
                }

                if (!hasFishyAdvance(glyphInfo)) {
                    if (bakeableGlyphImpl.info == glyphInfo) {
                        return new FontSet.SelectedGlyphs(bakeableGlyphImpl, bakeableGlyphImpl);
                    }

                    return new FontSet.SelectedGlyphs(bakeableGlyphImpl, new FontSet.BakeableGlyphImpl(glyphInfo));
                }
            }
        }

        return bakeableGlyphImpl != null ? new FontSet.SelectedGlyphs(bakeableGlyphImpl, this.missingGlyph) : this.missingSelectedGlyphs;
    }

    FontSet.SelectedGlyphs getGlyph(int i) {
        return this.glyphCache.computeIfAbsent(i, this.glyphGetter);
    }

    public BakeableGlyph getRandomGlyph(RandomSource randomSource, int i) {
        IntList intList = this.glyphsByWidth.get(i);
        return intList != null && !intList.isEmpty() ? this.getGlyph(intList.getInt(randomSource.nextInt(intList.size()))).nonFishy() : this.missingGlyph;
    }

    public ResourceLocation name() {
        return this.name;
    }

    public BakeableGlyph whiteGlyph() {
        return this.whiteGlyph;
    }

    public GlyphSource source(boolean bl) {
        return bl ? this.nonFishyGlyphs : this.anyGlyphs;
    }

    @Environment(EnvType.CLIENT)
    class BakeableGlyphImpl implements BakeableGlyph {
        final GlyphInfo info;
        @Nullable
        private BakedGlyph baked;

        BakeableGlyphImpl(final GlyphInfo glyphInfo) {
            this.info = glyphInfo;
        }

        @Override
        public GlyphInfo info() {
            return this.info;
        }

        private BakedGlyph bake() {
            BakedGlyph bakedGlyph = this.info.bake(FontSet.this.stitcher);
            return Objects.requireNonNullElse(bakedGlyph, FontSet.this.missingGlyph.baked);
        }

        @Override
        public BakedGlyph baked() {
            if (this.baked == null) {
                this.baked = this.bake();
            }

            return this.baked;
        }

        public void forceBake() {
            this.baked = this.bake();
        }
    }

    @Environment(EnvType.CLIENT)
    record SelectedGlyphs(FontSet.BakeableGlyphImpl any, FontSet.BakeableGlyphImpl nonFishy) {
        FontSet.BakeableGlyphImpl select(boolean bl) {
            return bl ? this.nonFishy : this.any;
        }
    }

    @Environment(EnvType.CLIENT)
    public class Source implements GlyphSource {
        private final boolean filterFishyGlyphs;

        public Source(final boolean bl) {
            this.filterFishyGlyphs = bl;
        }

        @Override
        public BakeableGlyph getGlyph(int i) {
            return FontSet.this.getGlyph(i).select(this.filterFishyGlyphs);
        }

        @Override
        public BakeableGlyph getRandomGlyph(RandomSource randomSource, int i) {
            return FontSet.this.getRandomGlyph(randomSource, i);
        }
    }
}

