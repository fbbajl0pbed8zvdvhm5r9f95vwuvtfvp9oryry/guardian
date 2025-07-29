package net.minecraft.client.font;

import com.google.common.collect.Sets;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class FontStorage implements AutoCloseable {
    private static final float MAX_ADVANCE = 32.0F;
    final GlyphBaker glyphBaker;
    private final Identifier id;
    private List<Font.FontFilterPair> allFonts = List.of();
    private List<Font> availableFonts = List.of();
    private final Int2ObjectMap<IntList> charactersByWidth = new Int2ObjectOpenHashMap<>();
    private final GlyphContainer<FontStorage.GlyphPair> bakedGlyphCache = new GlyphContainer<>(FontStorage.GlyphPair[]::new, FontStorage.GlyphPair[][]::new);
    private final IntFunction<FontStorage.GlyphPair> findGlyph = this::findGlyph;
    final FontStorage.CachedGlyph blankBakedGlyph;
    private final FontStorage.GlyphPair blankBakedGlyphPair;
    private final FontStorage.CachedGlyph whiteRectangleBakedGlyph;
    private final GlyphProvider anyGlyphs = new FontStorage.Glyphs(false);
    private final GlyphProvider advanceValidatingGlyphs = new FontStorage.Glyphs(true);

    public FontStorage(GlyphBaker baker, Identifier id) {
        this.glyphBaker = baker;
        this.id = id;
        this.blankBakedGlyph = new FontStorage.CachedGlyph(BuiltinEmptyGlyph.MISSING);
        this.blankBakedGlyphPair = new FontStorage.GlyphPair(this.blankBakedGlyph, this.blankBakedGlyph);
        this.whiteRectangleBakedGlyph = new FontStorage.CachedGlyph(BuiltinEmptyGlyph.WHITE);
    }

    public void setFonts(List<Font.FontFilterPair> allFonts, Set<FontFilterType> activeFilters) {
        this.allFonts = allFonts;
        this.setActiveFilters(activeFilters);
    }

    public void setActiveFilters(Set<FontFilterType> activeFilters) {
        this.availableFonts = List.of();
        this.clear();
        this.availableFonts = this.applyFilters(this.allFonts, activeFilters);
    }

    private void clear() {
        this.glyphBaker.clear();
        this.bakedGlyphCache.clear();
        this.charactersByWidth.clear();
        this.blankBakedGlyph.rebake();
        this.whiteRectangleBakedGlyph.rebake();
    }

    private List<Font> applyFilters(List<Font.FontFilterPair> allFonts, Set<FontFilterType> activeFilters) {
        IntSet intSet = new IntOpenHashSet();
        List<Font> list = new ArrayList<>();

        for (Font.FontFilterPair fontFilterPair : allFonts) {
            if (fontFilterPair.filter().isAllowed(activeFilters)) {
                list.add(fontFilterPair.provider());
                intSet.addAll(fontFilterPair.provider().getProvidedGlyphs());
            }
        }

        Set<Font> set = Sets.newHashSet();
        intSet.forEach(codePoint -> {
            for (Font font : list) {
                Glyph glyph = font.getGlyph(codePoint);
                if (glyph != null) {
                    set.add(font);
                    if (glyph != BuiltinEmptyGlyph.MISSING) {
                        this.charactersByWidth.computeIfAbsent(MathHelper.ceil(glyph.getAdvance(false)), i -> new IntArrayList()).add(codePoint);
                    }
                    break;
                }
            }
        });
        return list.stream().filter(set::contains).toList();
    }

    @Override
    public void close() {
        this.glyphBaker.close();
    }

    private static boolean isAdvanceInvalid(Glyph glyph) {
        float f = glyph.getAdvance(false);
        if (!(f < 0.0F) && !(f > 32.0F)) {
            float g = glyph.getAdvance(true);
            return g < 0.0F || g > 32.0F;
        } else {
            return true;
        }
    }

    /**
     * {@return the glyph of {@code codePoint}}
     * 
     * @apiNote Call {@link #getGlyph} instead, as that method provides caching.
     */
    private FontStorage.GlyphPair findGlyph(int codePoint) {
        FontStorage.CachedGlyph cachedGlyph = null;

        for (Font font : this.availableFonts) {
            Glyph glyph = font.getGlyph(codePoint);
            if (glyph != null) {
                if (cachedGlyph == null) {
                    cachedGlyph = new FontStorage.CachedGlyph(glyph);
                }

                if (!isAdvanceInvalid(glyph)) {
                    if (cachedGlyph.glyph == glyph) {
                        return new FontStorage.GlyphPair(cachedGlyph, cachedGlyph);
                    }

                    return new FontStorage.GlyphPair(cachedGlyph, new FontStorage.CachedGlyph(glyph));
                }
            }
        }

        return cachedGlyph != null ? new FontStorage.GlyphPair(cachedGlyph, this.blankBakedGlyph) : this.blankBakedGlyphPair;
    }

    FontStorage.GlyphPair getBaked(int codePoint) {
        return this.bakedGlyphCache.computeIfAbsent(codePoint, this.findGlyph);
    }

    public OnceBakedGlyph getObfuscatedBakedGlyph(Random random, int width) {
        IntList intList = this.charactersByWidth.get(width);
        return intList != null && !intList.isEmpty() ? this.getBaked(intList.getInt(random.nextInt(intList.size()))).advanceValidating() : this.blankBakedGlyph;
    }

    public Identifier getId() {
        return this.id;
    }

    public OnceBakedGlyph getRectangleBakedGlyph() {
        return this.whiteRectangleBakedGlyph;
    }

    public GlyphProvider getGlyphs(boolean advanceValidating) {
        return advanceValidating ? this.advanceValidatingGlyphs : this.anyGlyphs;
    }

    @Environment(EnvType.CLIENT)
    class CachedGlyph implements OnceBakedGlyph {
        final Glyph glyph;
        @Nullable
        private BakedGlyph bakedGlyph;

        CachedGlyph(final Glyph glyph) {
            this.glyph = glyph;
        }

        @Override
        public Glyph glyph() {
            return this.glyph;
        }

        private BakedGlyph bake() {
            BakedGlyph bakedGlyph = this.glyph.bake(FontStorage.this.glyphBaker);
            return Objects.requireNonNullElse(bakedGlyph, FontStorage.this.blankBakedGlyph.bakedGlyph);
        }

        @Override
        public BakedGlyph bakedGlyph() {
            if (this.bakedGlyph == null) {
                this.bakedGlyph = this.bake();
            }

            return this.bakedGlyph;
        }

        public void rebake() {
            this.bakedGlyph = this.bake();
        }
    }

    @Environment(EnvType.CLIENT)
    record GlyphPair(FontStorage.CachedGlyph any, FontStorage.CachedGlyph advanceValidating) {
        FontStorage.CachedGlyph get(boolean advanceValidating) {
            return advanceValidating ? this.advanceValidating : this.any;
        }
    }

    @Environment(EnvType.CLIENT)
    public class Glyphs implements GlyphProvider {
        private final boolean advanceValidating;

        public Glyphs(final boolean advanceValidating) {
            this.advanceValidating = advanceValidating;
        }

        @Override
        public OnceBakedGlyph get(int codePoint) {
            return FontStorage.this.getBaked(codePoint).get(this.advanceValidating);
        }

        @Override
        public OnceBakedGlyph getObfuscated(Random random, int width) {
            return FontStorage.this.getObfuscatedBakedGlyph(random, width);
        }
    }
}

