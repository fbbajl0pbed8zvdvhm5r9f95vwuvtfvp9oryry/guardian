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
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11759;
import net.minecraft.class_11767;
import net.minecraft.class_11768;
import net.minecraft.class_11769;
import net.minecraft.text.Style;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class FontStorage implements AutoCloseable {
    private static final float MAX_ADVANCE = 32.0F;
    private static final class_11768 field_62135 = new class_11768() {
        @Override
        public Glyph method_73398() {
            return BuiltinEmptyGlyph.MISSING;
        }

        @Nullable
        @Override
        public class_11767 method_73399(float f, float g, int i, int j, Style style, float h, float k) {
            return null;
        }
    };
    final GlyphBaker glyphBaker;
    final class_11759.class_11760 field_62136 = new class_11759.class_11760() {
        @Override
        public class_11768 method_73334(Glyph glyph, RenderableGlyph renderableGlyph) {
            return Objects.requireNonNullElse(FontStorage.this.glyphBaker.bake(glyph, renderableGlyph), FontStorage.this.blankBakedGlyph);
        }

        @Override
        public class_11768 method_73333() {
            return FontStorage.this.blankBakedGlyph;
        }
    };
    private List<Font.FontFilterPair> allFonts = List.of();
    private List<Font> availableFonts = List.of();
    private final Int2ObjectMap<IntList> charactersByWidth = new Int2ObjectOpenHashMap<>();
    private final GlyphContainer<FontStorage.GlyphPair> bakedGlyphCache = new GlyphContainer<>(FontStorage.GlyphPair[]::new, FontStorage.GlyphPair[][]::new);
    private final IntFunction<FontStorage.GlyphPair> findGlyph = this::findGlyph;
    class_11768 blankBakedGlyph = field_62135;
    private final Supplier<class_11768> field_62137 = () -> this.blankBakedGlyph;
    private final FontStorage.GlyphPair blankBakedGlyphPair = new FontStorage.GlyphPair(this.field_62137, this.field_62137);
    @Nullable
    private class_11769 whiteRectangleBakedGlyph;
    private final GlyphProvider anyGlyphs = new FontStorage.Glyphs(false);
    private final GlyphProvider advanceValidatingGlyphs = new FontStorage.Glyphs(true);

    public FontStorage(GlyphBaker baker) {
        this.glyphBaker = baker;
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
        this.blankBakedGlyph = Objects.requireNonNull(BuiltinEmptyGlyph.MISSING.method_73407(this.glyphBaker));
        this.whiteRectangleBakedGlyph = BuiltinEmptyGlyph.WHITE.method_73407(this.glyphBaker);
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
                class_11759 lvt6 = font.getGlyph(codePoint);
                if (lvt6 != null) {
                    set.add(font);
                    if (lvt6.method_73331() != BuiltinEmptyGlyph.MISSING) {
                        this.charactersByWidth.computeIfAbsent(MathHelper.ceil(lvt6.method_73331().getAdvance(false)), i -> new IntArrayList()).add(codePoint);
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
        FontStorage.class_11766 supplier = null;

        for (Font font : this.availableFonts) {
            class_11759 lvt5 = font.getGlyph(codePoint);
            if (lvt5 != null) {
                if (supplier == null) {
                    supplier = new FontStorage.class_11766(lvt5);
                }

                if (!isAdvanceInvalid(lvt5.method_73331())) {
                    if (supplier.field_62140 == lvt5) {
                        return new FontStorage.GlyphPair(supplier, supplier);
                    }

                    return new FontStorage.GlyphPair(supplier, new FontStorage.class_11766(lvt5));
                }
            }
        }

        return supplier != null ? new FontStorage.GlyphPair(supplier, this.field_62137) : this.blankBakedGlyphPair;
    }

    FontStorage.GlyphPair getBaked(int codePoint) {
        return this.bakedGlyphCache.computeIfAbsent(codePoint, this.findGlyph);
    }

    public class_11768 getObfuscatedBakedGlyph(Random random, int width) {
        IntList intList = this.charactersByWidth.get(width);
        return intList != null && !intList.isEmpty()
            ? this.getBaked(intList.getInt(random.nextInt(intList.size()))).advanceValidating().get()
            : this.blankBakedGlyph;
    }

    public class_11769 getRectangleBakedGlyph() {
        return Objects.requireNonNull(this.whiteRectangleBakedGlyph);
    }

    public GlyphProvider getGlyphs(boolean advanceValidating) {
        return advanceValidating ? this.advanceValidatingGlyphs : this.anyGlyphs;
    }

    @Environment(EnvType.CLIENT)
    record GlyphPair(Supplier<class_11768> any, Supplier<class_11768> advanceValidating) {
        Supplier<class_11768> get(boolean advanceValidating) {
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
        public class_11768 get(int codePoint) {
            return FontStorage.this.getBaked(codePoint).get(this.advanceValidating).get();
        }

        @Override
        public class_11768 getObfuscated(Random random, int width) {
            return FontStorage.this.getObfuscatedBakedGlyph(random, width);
        }
    }

    @Environment(EnvType.CLIENT)
    class class_11766 implements Supplier<class_11768> {
        final class_11759 field_62140;
        @Nullable
        private class_11768 field_62141;

        class_11766(final class_11759 lvt2) {
            this.field_62140 = lvt2;
        }

        public class_11768 get() {
            if (this.field_62141 == null) {
                this.field_62141 = this.field_62140.method_73332(FontStorage.this.field_62136);
            }

            return this.field_62141;
        }
    }
}

