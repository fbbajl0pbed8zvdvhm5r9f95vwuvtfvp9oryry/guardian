package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Transformation;
import com.mojang.math.Vector3f;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.Mth;
import net.minecraft.util.StringDecomposer;

@Environment(EnvType.CLIENT)
public class Font {
    private static final float EFFECT_DEPTH = 0.01F;
    private static final Vector3f SHADOW_OFFSET = new Vector3f(0.0F, 0.0F, 0.03F);
    public final int lineHeight = 9;
    public final Random random = new Random();
    private final Function<ResourceLocation, FontSet> fonts;
    private final StringSplitter splitter;

    public Font(Function<ResourceLocation, FontSet> function) {
        this.fonts = function;
        this.splitter = new StringSplitter((i, style) -> this.getFontSet(style.getFont()).getGlyphInfo(i).getAdvance(style.isBold()));
    }

    FontSet getFontSet(ResourceLocation fontLocation) {
        return this.fonts.apply(fontLocation);
    }

    public int drawShadow(PoseStack matrixStack, String text, float x, float y, int color) {
        return this.drawInternal(text, x, y, color, matrixStack.last().pose(), true, this.isBidirectional());
    }

    public int drawShadow(PoseStack matrixStack, String text, float x, float y, int color, boolean transparency) {
        return this.drawInternal(text, x, y, color, matrixStack.last().pose(), true, transparency);
    }

    public int draw(PoseStack matrixStack, String text, float x, float y, int color) {
        return this.drawInternal(text, x, y, color, matrixStack.last().pose(), false, this.isBidirectional());
    }

    public int drawShadow(PoseStack matrixStack, FormattedCharSequence text, float x, float y, int color) {
        return this.drawInternal(text, x, y, color, matrixStack.last().pose(), true);
    }

    public int drawShadow(PoseStack matrixStack, Component text, float x, float y, int color) {
        return this.drawInternal(text.getVisualOrderText(), x, y, color, matrixStack.last().pose(), true);
    }

    public int draw(PoseStack poseStack, FormattedCharSequence formattedCharSequence, float f, float g, int i) {
        return this.drawInternal(formattedCharSequence, f, g, i, poseStack.last().pose(), false);
    }

    public int draw(PoseStack matrixStack, Component text, float x, float y, int color) {
        return this.drawInternal(text.getVisualOrderText(), x, y, color, matrixStack.last().pose(), false);
    }

    /**
     * Apply Unicode Bidirectional Algorithm to string and return a new possibly reordered string for visual rendering.
     */
    public String bidirectionalShaping(String text) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(text), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        } catch (ArabicShapingException var3) {
            return text;
        }
    }

    private int drawInternal(String text, float x, float y, int color, Matrix4f matrix, boolean dropShadow, boolean transparency) {
        if (text == null) {
            return 0;
        }

        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        int i = this.drawInBatch(text, x, y, color, dropShadow, matrix, bufferSource, false, 0, 15728880, transparency);
        bufferSource.endBatch();
        return i;
    }

    private int drawInternal(FormattedCharSequence reorderingProcessor, float x, float y, int color, Matrix4f matrix, boolean drawShadow) {
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        int i = this.drawInBatch(reorderingProcessor, x, y, color, drawShadow, matrix, bufferSource, false, 0, 15728880);
        bufferSource.endBatch();
        return i;
    }

    public int drawInBatch(
        String text,
        float x,
        float y,
        int color,
        boolean dropShadow,
        Matrix4f matrix,
        MultiBufferSource buffer,
        boolean transparent,
        int colorBackground,
        int packedLight
    ) {
        return this.drawInBatch(text, x, y, color, dropShadow, matrix, buffer, transparent, colorBackground, packedLight, this.isBidirectional());
    }

    public int drawInBatch(
        String text,
        float x,
        float y,
        int color,
        boolean dropShadow,
        Matrix4f matrix,
        MultiBufferSource buffer,
        boolean transparency,
        int colorBackground,
        int packedLight,
        boolean bidiFlag
    ) {
        return this.drawInternal(text, x, y, color, dropShadow, matrix, buffer, transparency, colorBackground, packedLight, bidiFlag);
    }

    public int drawInBatch(
        Component component, float f, float g, int i, boolean bl, Matrix4f matrix4f, MultiBufferSource multiBufferSource, boolean bl2, int j, int k
    ) {
        return this.drawInBatch(component.getVisualOrderText(), f, g, i, bl, matrix4f, multiBufferSource, bl2, j, k);
    }

    public int drawInBatch(
        FormattedCharSequence processor,
        float x,
        float y,
        int color,
        boolean dropShadow,
        Matrix4f matrix,
        MultiBufferSource buffer,
        boolean transparent,
        int colorBackground,
        int packedLight
    ) {
        return this.drawInternal(processor, x, y, color, dropShadow, matrix, buffer, transparent, colorBackground, packedLight);
    }

    public void drawInBatch8xOutline(
        FormattedCharSequence formattedCharSequence, float f, float g, int i, int j, Matrix4f matrix4f, MultiBufferSource multiBufferSource, int k
    ) {
        int l = adjustColor(j);
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(multiBufferSource, 0.0F, 0.0F, l, false, matrix4f, Font.DisplayMode.NORMAL, k);

        for (int m = -1; m <= 1; m++) {
            for (int n = -1; n <= 1; n++) {
                if (m != 0 || n != 0) {
                    float[] fs = new float[]{f};
                    int o = m;
                    int p = n;
                    formattedCharSequence.accept((lx, style, mx) -> {
                        boolean bl = style.isBold();
                        FontSet fontSet = this.getFontSet(style.getFont());
                        GlyphInfo glyphInfo = fontSet.getGlyphInfo(mx);
                        stringRenderOutput.x = fs[0] + o * glyphInfo.getShadowOffset();
                        stringRenderOutput.y = g + p * glyphInfo.getShadowOffset();
                        fs[0] += glyphInfo.getAdvance(bl);
                        return stringRenderOutput.accept(lx, style.withColor(l), mx);
                    });
                }
            }
        }

        Font.StringRenderOutput stringRenderOutput2 = new Font.StringRenderOutput(
            multiBufferSource, f, g, adjustColor(i), false, matrix4f, Font.DisplayMode.POLYGON_OFFSET, k
        );
        formattedCharSequence.accept(stringRenderOutput2);
        stringRenderOutput2.finish(0, f);
    }

    private static int adjustColor(int color) {
        return (color & -67108864) == 0 ? color | 0xFF000000 : color;
    }

    private int drawInternal(
        String text,
        float x,
        float y,
        int color,
        boolean dropShadow,
        Matrix4f matrix,
        MultiBufferSource buffer,
        boolean transparent,
        int colorBackground,
        int packedLight,
        boolean bidiFlag
    ) {
        if (bidiFlag) {
            text = this.bidirectionalShaping(text);
        }

        color = adjustColor(color);
        Matrix4f matrix4f = matrix.copy();
        if (dropShadow) {
            this.renderText(text, x, y, color, true, matrix, buffer, transparent, colorBackground, packedLight);
            matrix4f.translate(SHADOW_OFFSET);
        }

        x = this.renderText(text, x, y, color, false, matrix4f, buffer, transparent, colorBackground, packedLight);
        return (int)x + (dropShadow ? 1 : 0);
    }

    private int drawInternal(
        FormattedCharSequence processor,
        float x,
        float y,
        int color,
        boolean drawShadow,
        Matrix4f matrix,
        MultiBufferSource buffer,
        boolean transparent,
        int colorBackground,
        int packedLight
    ) {
        color = adjustColor(color);
        Matrix4f matrix4f = matrix.copy();
        if (drawShadow) {
            this.renderText(processor, x, y, color, true, matrix, buffer, transparent, colorBackground, packedLight);
            matrix4f.translate(SHADOW_OFFSET);
        }

        x = this.renderText(processor, x, y, color, false, matrix4f, buffer, transparent, colorBackground, packedLight);
        return (int)x + (drawShadow ? 1 : 0);
    }

    private float renderText(
        String text,
        float x,
        float y,
        int color,
        boolean isShadow,
        Matrix4f matrix,
        MultiBufferSource buffer,
        boolean isTransparent,
        int colorBackground,
        int packedLight
    ) {
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(buffer, x, y, color, isShadow, matrix, isTransparent, packedLight);
        StringDecomposer.iterateFormatted(text, Style.EMPTY, stringRenderOutput);
        return stringRenderOutput.finish(colorBackground, x);
    }

    private float renderText(
        FormattedCharSequence formattedCharSequence,
        float f,
        float g,
        int i,
        boolean bl,
        Matrix4f matrix4f,
        MultiBufferSource multiBufferSource,
        boolean bl2,
        int j,
        int k
    ) {
        Font.StringRenderOutput stringRenderOutput = new Font.StringRenderOutput(multiBufferSource, f, g, i, bl, matrix4f, bl2, k);
        formattedCharSequence.accept(stringRenderOutput);
        return stringRenderOutput.finish(j, f);
    }

    void renderChar(
        BakedGlyph glyph,
        boolean bold,
        boolean italic,
        float boldOffset,
        float x,
        float y,
        Matrix4f matrix,
        VertexConsumer buffer,
        float red,
        float green,
        float blue,
        float alpha,
        int packedLight
    ) {
        glyph.render(italic, x, y, matrix, buffer, red, green, blue, alpha, packedLight);
        if (bold) {
            glyph.render(italic, x + boldOffset, y, matrix, buffer, red, green, blue, alpha, packedLight);
        }
    }

    /**
     * Returns the width of this string. Equivalent of FontMetrics.stringWidth(String s).
     */
    public int width(String text) {
        return Mth.ceil(this.splitter.stringWidth(text));
    }

    public int width(FormattedText properties) {
        return Mth.ceil(this.splitter.stringWidth(properties));
    }

    public int width(FormattedCharSequence formattedCharSequence) {
        return Mth.ceil(this.splitter.stringWidth(formattedCharSequence));
    }

    public String plainSubstrByWidth(String text, int maxLength, boolean bl) {
        return bl ? this.splitter.plainTailByWidth(text, maxLength, Style.EMPTY) : this.splitter.plainHeadByWidth(text, maxLength, Style.EMPTY);
    }

    public String plainSubstrByWidth(String text, int maxLength) {
        return this.splitter.plainHeadByWidth(text, maxLength, Style.EMPTY);
    }

    public FormattedText substrByWidth(FormattedText formattedText, int i) {
        return this.splitter.headByWidth(formattedText, i, Style.EMPTY);
    }

    public void drawWordWrap(FormattedText formattedText, int i, int j, int k, int l) {
        Matrix4f matrix4f = Transformation.identity().getMatrix();

        for (FormattedCharSequence formattedCharSequence : this.split(formattedText, k)) {
            this.drawInternal(formattedCharSequence, i, j, l, matrix4f, false);
            j += 9;
        }
    }

    /**
     * Returns the height (in pixels) of the given string if it is wordwrapped to the given max width.
     */
    public int wordWrapHeight(String str, int maxLength) {
        return 9 * this.splitter.splitLines(str, maxLength, Style.EMPTY).size();
    }

    public List<FormattedCharSequence> split(FormattedText formattedText, int i) {
        return Language.getInstance().getVisualOrder(this.splitter.splitLines(formattedText, i, Style.EMPTY));
    }

    /**
     * Get bidiFlag that controls if the Unicode Bidirectional Algorithm should be run before rendering any string
     */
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
        final MultiBufferSource bufferSource;
        private final boolean dropShadow;
        private final float dimFactor;
        private final float r;
        private final float g;
        private final float b;
        private final float a;
        private final Matrix4f pose;
        private final Font.DisplayMode mode;
        private final int packedLightCoords;
        float x;
        float y;
        @Nullable
        private List<BakedGlyph.Effect> effects;

        private void addEffect(BakedGlyph.Effect effect) {
            if (this.effects == null) {
                this.effects = Lists.newArrayList();
            }

            this.effects.add(effect);
        }

        public StringRenderOutput(MultiBufferSource multiBufferSource, float f, float g, int i, boolean bl, Matrix4f matrix4f, boolean bl2, int j) {
            this(multiBufferSource, f, g, i, bl, matrix4f, bl2 ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, j);
        }

        public StringRenderOutput(
            MultiBufferSource multiBufferSource, float f, float g, int i, boolean bl, Matrix4f matrix4f, Font.DisplayMode displayMode, int j
        ) {
            this.bufferSource = multiBufferSource;
            this.x = f;
            this.y = g;
            this.dropShadow = bl;
            this.dimFactor = bl ? 0.25F : 1.0F;
            this.r = (i >> 16 & 0xFF) / 255.0F * this.dimFactor;
            this.g = (i >> 8 & 0xFF) / 255.0F * this.dimFactor;
            this.b = (i & 0xFF) / 255.0F * this.dimFactor;
            this.a = (i >> 24 & 0xFF) / 255.0F;
            this.pose = matrix4f;
            this.mode = displayMode;
            this.packedLightCoords = j;
        }

        @Override
        public boolean accept(int i, Style style, int j) {
            FontSet fontSet = Font.this.getFontSet(style.getFont());
            GlyphInfo glyphInfo = fontSet.getGlyphInfo(j);
            BakedGlyph bakedGlyph = style.isObfuscated() && j != 32 ? fontSet.getRandomGlyph(glyphInfo) : fontSet.getGlyph(j);
            boolean bl = style.isBold();
            float f = this.a;
            TextColor textColor = style.getColor();
            float g;
            float h;
            float l;
            if (textColor != null) {
                int k = textColor.getValue();
                g = (k >> 16 & 0xFF) / 255.0F * this.dimFactor;
                h = (k >> 8 & 0xFF) / 255.0F * this.dimFactor;
                l = (k & 0xFF) / 255.0F * this.dimFactor;
            } else {
                g = this.r;
                h = this.g;
                l = this.b;
            }

            if (!(bakedGlyph instanceof EmptyGlyph)) {
                float p = bl ? glyphInfo.getBoldOffset() : 0.0F;
                float q = this.dropShadow ? glyphInfo.getShadowOffset() : 0.0F;
                VertexConsumer vertexConsumer = this.bufferSource.getBuffer(bakedGlyph.renderType(this.mode));
                Font.this.renderChar(bakedGlyph, bl, style.isItalic(), p, this.x + q, this.y + q, this.pose, vertexConsumer, g, h, l, f, this.packedLightCoords);
            }

            float r = glyphInfo.getAdvance(bl);
            float s = this.dropShadow ? 1.0F : 0.0F;
            if (style.isStrikethrough()) {
                this.addEffect(new BakedGlyph.Effect(this.x + s - 1.0F, this.y + s + 4.5F, this.x + s + r, this.y + s + 4.5F - 1.0F, 0.01F, g, h, l, f));
            }

            if (style.isUnderlined()) {
                this.addEffect(new BakedGlyph.Effect(this.x + s - 1.0F, this.y + s + 9.0F, this.x + s + r, this.y + s + 9.0F - 1.0F, 0.01F, g, h, l, f));
            }

            this.x += r;
            return true;
        }

        public float finish(int i, float f) {
            if (i != 0) {
                float g = (i >> 24 & 0xFF) / 255.0F;
                float h = (i >> 16 & 0xFF) / 255.0F;
                float j = (i >> 8 & 0xFF) / 255.0F;
                float k = (i & 0xFF) / 255.0F;
                this.addEffect(new BakedGlyph.Effect(f - 1.0F, this.y + 9.0F, this.x + 1.0F, this.y - 1.0F, 0.01F, h, j, k, g));
            }

            if (this.effects != null) {
                BakedGlyph bakedGlyph = Font.this.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
                VertexConsumer vertexConsumer = this.bufferSource.getBuffer(bakedGlyph.renderType(this.mode));

                for (BakedGlyph.Effect effect : this.effects) {
                    bakedGlyph.renderEffect(effect, this.pose, vertexConsumer, this.packedLightCoords);
                }
            }

            return this.x;
        }
    }
}

