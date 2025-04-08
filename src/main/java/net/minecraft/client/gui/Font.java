package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.gui.render.state.TextRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringDecomposer;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class Font {
    private static final float EFFECT_DEPTH = 0.001F;
    public static final float SHADOW_DEPTH = 0.003F;
    public static final int NO_SHADOW = 0;
    public static final int ALPHA_CUTOFF = 8;
    public final int lineHeight = 9;
    public final RandomSource random = RandomSource.create();
    private final Function<ResourceLocation, FontSet> fonts;
    final boolean filterFishyGlyphs;
    private final StringSplitter splitter;

    public Font(Function<ResourceLocation, FontSet> function, boolean bl) {
        this.fonts = function;
        this.filterFishyGlyphs = bl;
        this.splitter = new StringSplitter((i, style) -> this.getFontSet(style.getFont()).getGlyphInfo(i, this.filterFishyGlyphs).getAdvance(style.isBold()));
    }

    FontSet getFontSet(ResourceLocation resourceLocation) {
        return this.fonts.apply(resourceLocation);
    }

    public String bidirectionalShaping(String string) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(string), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        } catch (ArabicShapingException var3) {
            return string;
        }
    }

    public void drawInBatch(
        String string, float f, float g, int i, boolean bl, Matrix4f matrix4f, MultiBufferSource multiBufferSource, Font.DisplayMode displayMode, int j, int k
    ) {
        if (this.isBidirectional()) {
            string = this.bidirectionalShaping(string);
        }

        this.drawInternal(string, f, g, i, bl, matrix4f, multiBufferSource, displayMode, j, k, true);
    }

    public TextRenderState extractTextRenderState(String string, float f, float g, int i, boolean bl, Font.DisplayMode displayMode, int j, int k) {
        if (this.isBidirectional()) {
            string = this.bidirectionalShaping(string);
        }

        return this.extractInternal(string, f, g, i, bl, displayMode, j, k, true);
    }

    public void drawInBatch(
        Component component,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k
    ) {
        this.drawInBatch(component, f, g, i, bl, matrix4f, multiBufferSource, displayMode, j, k, true);
    }

    public void drawInBatch(
        Component component,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k,
        boolean bl2
    ) {
        this.drawInternal(component.getVisualOrderText(), f, g, i, bl, matrix4f, multiBufferSource, displayMode, j, k, bl2);
    }

    public void drawInBatch(
        FormattedCharSequence formattedCharSequence,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k
    ) {
        this.drawInternal(formattedCharSequence, f, g, i, bl, matrix4f, multiBufferSource, displayMode, j, k, true);
    }

    public TextRenderState extractTextRenderState(
        FormattedCharSequence formattedCharSequence, float f, float g, int i, boolean bl, Font.DisplayMode displayMode, int j, int k
    ) {
        return this.extractInternal(formattedCharSequence, f, g, i, bl, displayMode, j, k, true);
    }

    public void drawInBatch8xOutline(
        FormattedCharSequence formattedCharSequence, float f, float g, int i, int j, Matrix4f matrix4f, MultiBufferSource multiBufferSource, int k
    ) {
        int l = adjustColor(j);
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(0.0F, 0.0F, l, false, Font.DisplayMode.NORMAL, k);

        for (int m = -1; m <= 1; m++) {
            for (int n = -1; n <= 1; n++) {
                if (m != 0 || n != 0) {
                    float[] fs = new float[]{f};
                    int o = m;
                    int p = n;
                    formattedCharSequence.accept((lx, style, mx) -> {
                        boolean bl = style.isBold();
                        FontSet fontSet = this.getFontSet(style.getFont());
                        GlyphInfo glyphInfo = fontSet.getGlyphInfo(mx, this.filterFishyGlyphs);
                        stringRenderOutput.x = fs[0] + o * glyphInfo.getShadowOffset();
                        stringRenderOutput.y = g + p * glyphInfo.getShadowOffset();
                        fs[0] += glyphInfo.getAdvance(bl);
                        return stringRenderOutput.accept(lx, style.withColor(l), mx);
                    });
                }
            }
        }

        stringRenderOutput.renderCharacters(multiBufferSource, matrix4f);
        Font.StringRenderOutput stringRenderOutput2 = new Font.StringRenderOutput(f, g, adjustColor(i), false, Font.DisplayMode.POLYGON_OFFSET, k);
        formattedCharSequence.accept(stringRenderOutput2);
        stringRenderOutput2.finish(f, multiBufferSource, matrix4f);
    }

    private static int adjustColor(int i) {
        return (i & -67108864) == 0 ? ARGB.opaque(i) : i;
    }

    private void drawInternal(
        String string,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k,
        boolean bl2
    ) {
        i = adjustColor(i);
        this.renderText(string, f, g, i, bl, matrix4f, multiBufferSource, displayMode, j, k, bl2);
    }

    private TextRenderState extractInternal(String string, float f, float g, int i, boolean bl, Font.DisplayMode displayMode, int j, int k, boolean bl2) {
        i = adjustColor(i);
        return this.extractText(string, f, g, i, bl, displayMode, j, k, bl2);
    }

    private void drawInternal(
        FormattedCharSequence formattedCharSequence,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k,
        boolean bl2
    ) {
        i = adjustColor(i);
        this.renderText(formattedCharSequence, f, g, i, bl, matrix4f, multiBufferSource, displayMode, j, k, bl2);
    }

    private TextRenderState extractInternal(
        FormattedCharSequence formattedCharSequence, float f, float g, int i, boolean bl, Font.DisplayMode displayMode, int j, int k, boolean bl2
    ) {
        i = adjustColor(i);
        return this.extractText(formattedCharSequence, f, g, i, bl, displayMode, j, k, bl2);
    }

    private void renderText(
        String string,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k,
        boolean bl2
    ) {
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(f, g, i, j, bl, displayMode, k, bl2);
        StringDecomposer.iterateFormatted(string, Style.EMPTY, stringRenderOutput);
        stringRenderOutput.finish(f, multiBufferSource, matrix4f);
    }

    private TextRenderState extractText(String string, float f, float g, int i, boolean bl, Font.DisplayMode displayMode, int j, int k, boolean bl2) {
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(f, g, i, j, bl, displayMode, k, bl2);
        StringDecomposer.iterateFormatted(string, Style.EMPTY, stringRenderOutput);
        return stringRenderOutput.extract();
    }

    private void renderText(
        FormattedCharSequence formattedCharSequence,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        Font.DisplayMode displayMode,
        int j,
        int k,
        boolean bl2
    ) {
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(f, g, i, j, bl, displayMode, k, bl2);
        formattedCharSequence.accept(stringRenderOutput);
        stringRenderOutput.finish(f, multiBufferSource, matrix4f);
    }

    private TextRenderState extractText(
        FormattedCharSequence formattedCharSequence, float f, float g, int i, boolean bl, Font.DisplayMode displayMode, int j, int k, boolean bl2
    ) {
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(f, g, i, j, bl, displayMode, k, bl2);
        formattedCharSequence.accept(stringRenderOutput);
        return stringRenderOutput.extract();
    }

    public int width(String string) {
        return Mth.ceil(this.splitter.stringWidth(string));
    }

    public int width(FormattedText formattedText) {
        return Mth.ceil(this.splitter.stringWidth(formattedText));
    }

    public int width(FormattedCharSequence formattedCharSequence) {
        return Mth.ceil(this.splitter.stringWidth(formattedCharSequence));
    }

    public String plainSubstrByWidth(String string, int i, boolean bl) {
        return bl ? this.splitter.plainTailByWidth(string, i, Style.EMPTY) : this.splitter.plainHeadByWidth(string, i, Style.EMPTY);
    }

    public String plainSubstrByWidth(String string, int i) {
        return this.splitter.plainHeadByWidth(string, i, Style.EMPTY);
    }

    public FormattedText substrByWidth(FormattedText formattedText, int i) {
        return this.splitter.headByWidth(formattedText, i, Style.EMPTY);
    }

    public int wordWrapHeight(String string, int i) {
        return 9 * this.splitter.splitLines(string, i, Style.EMPTY).size();
    }

    public int wordWrapHeight(FormattedText formattedText, int i) {
        return 9 * this.splitter.splitLines(formattedText, i, Style.EMPTY).size();
    }

    public List<FormattedCharSequence> split(FormattedText formattedText, int i) {
        return Language.getInstance().getVisualOrder(this.splitter.splitLines(formattedText, i, Style.EMPTY));
    }

    public boolean isBidirectional() {
        return Language.getInstance().isDefaultRightToLeft();
    }

    public StringSplitter getSplitter() {
        return this.splitter;
    }

    @Environment(EnvType.CLIENT)
    public enum DisplayMode {
        NORMAL,
        SEE_THROUGH,
        POLYGON_OFFSET;
    }

    @Environment(EnvType.CLIENT)
    class StringRenderOutput implements FormattedCharSink {
        private final boolean drawShadow;
        private final int color;
        private final int backgroundColor;
        private final Font.DisplayMode mode;
        private final int packedLightCoords;
        private final boolean inverseDepth;
        float x;
        float y;
        private final List<BakedGlyph.GlyphInstance> glyphInstances = new ArrayList<>();
        @Nullable
        private List<BakedGlyph.Effect> effects;

        private void addEffect(BakedGlyph.Effect effect) {
            if (this.effects == null) {
                this.effects = Lists.newArrayList();
            }

            this.effects.add(effect);
        }

        public StringRenderOutput(final float f, final float g, final int i, final boolean bl, final Font.DisplayMode displayMode, final int j) {
            this(f, g, i, 0, bl, displayMode, j, true);
        }

        public StringRenderOutput(
            final float f, final float g, final int i, final int j, final boolean bl, final Font.DisplayMode displayMode, final int k, final boolean bl2
        ) {
            this.x = f;
            this.y = g;
            this.drawShadow = bl;
            this.color = i;
            this.backgroundColor = j;
            this.mode = displayMode;
            this.packedLightCoords = k;
            this.inverseDepth = bl2;
        }

        @Override
        public boolean accept(int i, Style style, int j) {
            FontSet fontSet = Font.this.getFontSet(style.getFont());
            GlyphInfo glyphInfo = fontSet.getGlyphInfo(j, Font.this.filterFishyGlyphs);
            BakedGlyph bakedGlyph = style.isObfuscated() && j != 32 ? fontSet.getRandomGlyph(glyphInfo) : fontSet.getGlyph(j);
            boolean bl = style.isBold();
            TextColor textColor = style.getColor();
            int k = this.getTextColor(textColor);
            int l = this.getShadowColor(style, k);
            float f = glyphInfo.getAdvance(bl);
            float g = i == 0 ? this.x - 1.0F : this.x;
            float h = glyphInfo.getShadowOffset();
            if (!(bakedGlyph instanceof EmptyGlyph)) {
                float m = bl ? glyphInfo.getBoldOffset() : 0.0F;
                this.glyphInstances.add(new BakedGlyph.GlyphInstance(this.x, this.y, k, l, bakedGlyph, style, m, h));
            }

            if (style.isStrikethrough()) {
                this.addEffect(new BakedGlyph.Effect(g, this.y + 4.5F - 1.0F, this.x + f, this.y + 4.5F, this.getOverTextEffectDepth(), k, l, h));
            }

            if (style.isUnderlined()) {
                this.addEffect(new BakedGlyph.Effect(g, this.y + 9.0F - 1.0F, this.x + f, this.y + 9.0F, this.getOverTextEffectDepth(), k, l, h));
            }

            this.x += f;
            return true;
        }

        void finish(float f, MultiBufferSource multiBufferSource, Matrix4f matrix4f) {
            BakedGlyph bakedGlyph = null;
            if (this.backgroundColor != 0) {
                BakedGlyph.Effect effect = new BakedGlyph.Effect(
                    f - 1.0F, this.y - 1.0F, this.x, this.y + 9.0F, this.getUnderTextEffectDepth(), this.backgroundColor
                );
                bakedGlyph = Font.this.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
                VertexConsumer vertexConsumer = multiBufferSource.getBuffer(bakedGlyph.renderType(this.mode));
                bakedGlyph.renderEffect(effect, matrix4f, vertexConsumer, this.packedLightCoords);
            }

            this.renderCharacters(multiBufferSource, matrix4f);
            if (this.effects != null) {
                if (bakedGlyph == null) {
                    bakedGlyph = Font.this.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
                }

                VertexConsumer vertexConsumer2 = multiBufferSource.getBuffer(bakedGlyph.renderType(this.mode));

                for (BakedGlyph.Effect effect2 : this.effects) {
                    bakedGlyph.renderEffect(effect2, matrix4f, vertexConsumer2, this.packedLightCoords);
                }
            }
        }

        TextRenderState extract() {
            return new TextRenderState(
                this.drawShadow,
                this.color,
                this.backgroundColor,
                this.mode,
                this.packedLightCoords,
                this.glyphInstances,
                this.effects,
                9,
                Font.this.getFontSet(Style.DEFAULT_FONT).whiteGlyph(),
                this.x
            );
        }

        private int getTextColor(@Nullable TextColor textColor) {
            if (textColor != null) {
                int i = ARGB.alpha(this.color);
                int j = textColor.getValue();
                return ARGB.color(i, j);
            } else {
                return this.color;
            }
        }

        private int getShadowColor(Style style, int i) {
            Integer integer = style.getShadowColor();
            if (integer != null) {
                float f = ARGB.alphaFloat(i);
                float g = ARGB.alphaFloat(integer);
                return f != 1.0F ? ARGB.color(ARGB.as8BitChannel(f * g), integer) : integer;
            } else {
                return this.drawShadow ? ARGB.scaleRGB(i, 0.25F) : 0;
            }
        }

        void renderCharacters(MultiBufferSource multiBufferSource, Matrix4f matrix4f) {
            for (BakedGlyph.GlyphInstance glyphInstance : this.glyphInstances) {
                BakedGlyph bakedGlyph = glyphInstance.glyph();
                VertexConsumer vertexConsumer = multiBufferSource.getBuffer(bakedGlyph.renderType(this.mode));
                bakedGlyph.renderChar(glyphInstance, matrix4f, vertexConsumer, this.packedLightCoords);
            }
        }

        private float getOverTextEffectDepth() {
            return this.inverseDepth ? 0.001F : -0.001F;
        }

        private float getUnderTextEffectDepth() {
            return this.inverseDepth ? -0.001F : 0.001F;
        }
    }
}

