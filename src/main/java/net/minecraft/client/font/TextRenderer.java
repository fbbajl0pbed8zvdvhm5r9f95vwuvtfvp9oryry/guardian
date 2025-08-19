package net.minecraft.client.font;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11767;
import net.minecraft.class_11768;
import net.minecraft.class_11769;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.text.CharacterVisitor;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.text.TextVisitFactory;
import net.minecraft.util.Language;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix4f;

/**
 * Manages the rendering of text.
 * 
 * <p>The current instance used by the client can be obtained by
 * {@code MinecraftClient.getInstance().textRenderer}.
 * 
 * @see net.minecraft.client.MinecraftClient#textRenderer
 */
@Environment(EnvType.CLIENT)
public class TextRenderer {
    private static final float Z_INDEX = 0.01F;
    private static final float field_60693 = 0.01F;
    private static final float field_60694 = -0.01F;
    public static final float FORWARD_SHIFT = 0.03F;
    public static final int field_55090 = 0;
    /**
     * The font height of the text that is rendered by the text renderer.
     */
    public final int fontHeight = 9;
    private final Random random = Random.create();
    final TextRenderer.GlyphsProvider fonts;
    private final TextHandler handler;

    public TextRenderer(TextRenderer.GlyphsProvider fonts) {
        this.fonts = fonts;
        this.handler = new TextHandler((codePoint, style) -> this.getGlyphs(style.getFont()).get(codePoint).method_73398().getAdvance(style.isBold()));
    }

    private GlyphProvider getGlyphs(StyleSpriteSource source) {
        return this.fonts.getGlyphs(source);
    }

    public String mirror(String text) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(text), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        } catch (ArabicShapingException var3) {
            return text;
        }
    }

    /**
     * @param color the text color in the 0xAARRGGBB format
     */
    public void draw(
        String string,
        float x,
        float y,
        int color,
        boolean shadow,
        Matrix4f matrix,
        VertexConsumerProvider vertexConsumers,
        TextRenderer.TextLayerType layerType,
        int backgroundColor,
        int light
    ) {
        TextRenderer.GlyphDrawable glyphDrawable = this.prepare(string, x, y, color, shadow, backgroundColor);
        glyphDrawable.draw(TextRenderer.GlyphDrawer.drawing(vertexConsumers, matrix, layerType, light));
    }

    /**
     * @param color the text color in the 0xAARRGGBB format
     */
    public void draw(
        Text text,
        float x,
        float y,
        int color,
        boolean shadow,
        Matrix4f matrix,
        VertexConsumerProvider vertexConsumers,
        TextRenderer.TextLayerType layerType,
        int backgroundColor,
        int light
    ) {
        TextRenderer.GlyphDrawable glyphDrawable = this.prepare(text.asOrderedText(), x, y, color, shadow, backgroundColor);
        glyphDrawable.draw(TextRenderer.GlyphDrawer.drawing(vertexConsumers, matrix, layerType, light));
    }

    /**
     * @param color the text color in the 0xAARRGGBB format
     */
    public void draw(
        OrderedText text,
        float x,
        float y,
        int color,
        boolean shadow,
        Matrix4f matrix,
        VertexConsumerProvider vertexConsumers,
        TextRenderer.TextLayerType layerType,
        int backgroundColor,
        int light
    ) {
        TextRenderer.GlyphDrawable glyphDrawable = this.prepare(text, x, y, color, shadow, backgroundColor);
        glyphDrawable.draw(TextRenderer.GlyphDrawer.drawing(vertexConsumers, matrix, layerType, light));
    }

    /**
     * @param color the text color in 0xAARRGGBB
     * @param outlineColor the outline color in 0xAARRGGBB
     */
    public void drawWithOutline(
        OrderedText text, float x, float y, int color, int outlineColor, Matrix4f matrix, VertexConsumerProvider vertexConsumers, int light
    ) {
        TextRenderer.Drawer drawer = new TextRenderer.Drawer(0.0F, 0.0F, outlineColor, false);

        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i != 0 || j != 0) {
                    float[] fs = new float[]{x};
                    int k = i;
                    int l = j;
                    text.accept((index, style, codePoint) -> {
                        boolean bl = style.isBold();
                        class_11768 lvt11 = this.getGlyph(codePoint, style);
                        drawer.x = fs[0] + k * lvt11.method_73398().getShadowOffset();
                        drawer.y = y + l * lvt11.method_73398().getShadowOffset();
                        fs[0] += lvt11.method_73398().getAdvance(bl);
                        return drawer.accept(index, style.withColor(outlineColor), lvt11);
                    });
                }
            }
        }

        TextRenderer.GlyphDrawer glyphDrawer = TextRenderer.GlyphDrawer.drawing(vertexConsumers, matrix, TextRenderer.TextLayerType.NORMAL, light);

        for (class_11767 lvt12 : drawer.drawnGlyphs) {
            glyphDrawer.drawGlyph(lvt12);
        }

        TextRenderer.Drawer drawer2 = new TextRenderer.Drawer(x, y, color, false);
        text.accept(drawer2);
        drawer2.draw(TextRenderer.GlyphDrawer.drawing(vertexConsumers, matrix, TextRenderer.TextLayerType.POLYGON_OFFSET, light));
    }

    class_11768 getGlyph(int codePoint, Style style) {
        GlyphProvider glyphProvider = this.getGlyphs(style.getFont());
        class_11768 lvt4 = glyphProvider.get(codePoint);
        if (style.isObfuscated() && codePoint != 32) {
            int i = MathHelper.ceil(lvt4.method_73398().getAdvance(false));
            lvt4 = glyphProvider.getObfuscated(this.random, i);
        }

        return lvt4;
    }

    public TextRenderer.GlyphDrawable prepare(String string, float x, float y, int color, boolean shadow, int backgroundColor) {
        if (this.isRightToLeft()) {
            string = this.mirror(string);
        }

        TextRenderer.Drawer drawer = new TextRenderer.Drawer(x, y, color, backgroundColor, shadow);
        TextVisitFactory.visitFormatted(string, Style.EMPTY, drawer);
        return drawer;
    }

    public TextRenderer.GlyphDrawable prepare(OrderedText text, float x, float y, int color, boolean shadow, int backgroundColor) {
        TextRenderer.Drawer drawer = new TextRenderer.Drawer(x, y, color, backgroundColor, shadow);
        text.accept(drawer);
        return drawer;
    }

    /**
     * Gets the width of some text when rendered.
     * 
     * @param text the text
     */
    public int getWidth(String text) {
        return MathHelper.ceil(this.handler.getWidth(text));
    }

    /**
     * Gets the width of some text when rendered.
     * 
     * @param text the text
     */
    public int getWidth(StringVisitable text) {
        return MathHelper.ceil(this.handler.getWidth(text));
    }

    /**
     * Gets the width of some text when rendered.
     */
    public int getWidth(OrderedText text) {
        return MathHelper.ceil(this.handler.getWidth(text));
    }

    /**
     * Trims a string to be at most {@code maxWidth} wide.
     * 
     * @return the trimmed string
     */
    public String trimToWidth(String text, int maxWidth, boolean backwards) {
        return backwards ? this.handler.trimToWidthBackwards(text, maxWidth, Style.EMPTY) : this.handler.trimToWidth(text, maxWidth, Style.EMPTY);
    }

    /**
     * Trims a string to be at most {@code maxWidth} wide.
     * 
     * @return the trimmed string
     * @see TextHandler#trimToWidth(String, int, Style)
     */
    public String trimToWidth(String text, int maxWidth) {
        return this.handler.trimToWidth(text, maxWidth, Style.EMPTY);
    }

    /**
     * Trims a string to be at most {@code maxWidth} wide.
     * 
     * @return the text
     * @see TextHandler#trimToWidth(StringVisitable, int, Style)
     */
    public StringVisitable trimToWidth(StringVisitable text, int width) {
        return this.handler.trimToWidth(text, width, Style.EMPTY);
    }

    /**
     * Gets the height of the text when it has been wrapped.
     * 
     * @return the height of the wrapped text
     * @see TextRenderer#wrapLines(StringVisitable, int)
     * @see #getWrappedLinesHeight(StringVisitable, int)
     */
    public int getWrappedLinesHeight(String text, int maxWidth) {
        return 9 * this.handler.wrapLines(text, maxWidth, Style.EMPTY).size();
    }

    /**
     * {@return the height of the text, after it has been wrapped, in pixels}
     * @see TextRenderer#wrapLines(StringVisitable, int)
     * @see #getWrappedLinesHeight(String, int)
     */
    public int getWrappedLinesHeight(StringVisitable text, int maxWidth) {
        return 9 * this.handler.wrapLines(text, maxWidth, Style.EMPTY).size();
    }

    /**
     * Wraps text when the rendered width of text exceeds the {@code width}.
     * 
     * @return a list of ordered text which has been wrapped
     */
    public List<OrderedText> wrapLines(StringVisitable text, int width) {
        return Language.getInstance().reorder(this.handler.wrapLines(text, width, Style.EMPTY));
    }

    public List<StringVisitable> wrapLinesWithoutLanguage(StringVisitable text, int width) {
        return this.handler.wrapLines(text, width, Style.EMPTY);
    }

    /**
     * Checks if the currently set language uses right to left writing.
     */
    public boolean isRightToLeft() {
        return Language.getInstance().isRightToLeft();
    }

    public TextHandler getTextHandler() {
        return this.handler;
    }

    @Environment(EnvType.CLIENT)
    class Drawer implements CharacterVisitor, TextRenderer.GlyphDrawable {
        private final boolean shadow;
        private final int color;
        private final int backgroundColor;
        float x;
        float y;
        private float minX = Float.MAX_VALUE;
        private float minY = Float.MAX_VALUE;
        private float maxX = -Float.MAX_VALUE;
        private float maxY = -Float.MAX_VALUE;
        private float minBackgroundX = Float.MAX_VALUE;
        private float minBackgroundY = Float.MAX_VALUE;
        private float maxBackgroundX = -Float.MAX_VALUE;
        private float maxBackgroundY = -Float.MAX_VALUE;
        final List<class_11767> drawnGlyphs = new ArrayList<>();
        @Nullable
        private List<class_11767> rectangles;

        public Drawer(final float x, final float y, final int color, final boolean shadow) {
            this(x, y, color, 0, shadow);
        }

        public Drawer(final float x, final float y, final int color, final int backgroundColor, final boolean shadow) {
            this.x = x;
            this.y = y;
            this.shadow = shadow;
            this.color = color;
            this.backgroundColor = backgroundColor;
            this.updateBackgroundBounds(x, y, 0.0F);
        }

        private void updateTextBounds(float minX, float minY, float maxX, float maxY) {
            this.minX = Math.min(this.minX, minX);
            this.minY = Math.min(this.minY, minY);
            this.maxX = Math.max(this.maxX, maxX);
            this.maxY = Math.max(this.maxY, maxY);
        }

        private void updateBackgroundBounds(float x, float y, float width) {
            if (ColorHelper.getAlpha(this.backgroundColor) != 0) {
                this.minBackgroundX = Math.min(this.minBackgroundX, x - 1.0F);
                this.minBackgroundY = Math.min(this.minBackgroundY, y - 1.0F);
                this.maxBackgroundX = Math.max(this.maxBackgroundX, x + width);
                this.maxBackgroundY = Math.max(this.maxBackgroundY, y + 9.0F);
                this.updateTextBounds(this.minBackgroundX, this.minBackgroundY, this.maxBackgroundX, this.maxBackgroundY);
            }
        }

        private void addGlyph(class_11767 glyph) {
            this.drawnGlyphs.add(glyph);
            this.updateTextBounds(glyph.getEffectiveMinX(), glyph.getEffectiveMinY(), glyph.getEffectiveMaxX(), glyph.getEffectiveMaxY());
        }

        private void addRectangle(class_11767 rectangle) {
            if (this.rectangles == null) {
                this.rectangles = new ArrayList<>();
            }

            this.rectangles.add(rectangle);
            this.updateTextBounds(rectangle.getEffectiveMinX(), rectangle.getEffectiveMinY(), rectangle.getEffectiveMaxX(), rectangle.getEffectiveMaxY());
        }

        @Override
        public boolean accept(int index, Style style, int codePoint) {
            class_11768 lvt4 = TextRenderer.this.getGlyph(codePoint, style);
            return this.accept(index, style, lvt4);
        }

        public boolean accept(int index, Style style, class_11768 glyph) {
            Glyph glyph2 = glyph.method_73398();
            boolean bl = style.isBold();
            TextColor textColor = style.getColor();
            int i = this.getRenderColor(textColor);
            int j = this.getShadowColor(style, i);
            float f = glyph2.getAdvance(bl);
            float g = index == 0 ? this.x - 1.0F : this.x;
            float h = glyph2.getShadowOffset();
            float k = bl ? glyph2.getBoldOffset() : 0.0F;
            class_11767 lvt13 = glyph.method_73399(this.x, this.y, i, j, style, k, h);
            if (lvt13 != null) {
                this.addGlyph(lvt13);
            }

            this.updateBackgroundBounds(this.x, this.y, f);
            if (style.isStrikethrough()) {
                this.addRectangle(TextRenderer.this.fonts.method_73366().method_73406(g, this.y + 4.5F - 1.0F, this.x + f, this.y + 4.5F, 0.01F, i, j, h));
            }

            if (style.isUnderlined()) {
                this.addRectangle(TextRenderer.this.fonts.method_73366().method_73406(g, this.y + 9.0F - 1.0F, this.x + f, this.y + 9.0F, 0.01F, i, j, h));
            }

            this.x += f;
            return true;
        }

        @Override
        public void draw(TextRenderer.GlyphDrawer glyphDrawer) {
            if (ColorHelper.getAlpha(this.backgroundColor) != 0) {
                glyphDrawer.drawRectangle(
                    TextRenderer.this.fonts
                        .method_73366()
                        .method_73406(this.minBackgroundX, this.minBackgroundY, this.maxBackgroundX, this.maxBackgroundY, -0.01F, this.backgroundColor, 0, 0.0F)
                );
            }

            for (class_11767 lvt3 : this.drawnGlyphs) {
                glyphDrawer.drawGlyph(lvt3);
            }

            if (this.rectangles != null) {
                for (class_11767 lvt3 : this.rectangles) {
                    glyphDrawer.drawRectangle(lvt3);
                }
            }
        }

        private int getRenderColor(@Nullable TextColor override) {
            if (override != null) {
                int i = ColorHelper.getAlpha(this.color);
                int j = override.getRgb();
                return ColorHelper.withAlpha(i, j);
            } else {
                return this.color;
            }
        }

        private int getShadowColor(Style style, int textColor) {
            Integer integer = style.getShadowColor();
            if (integer != null) {
                float f = ColorHelper.getAlphaFloat(textColor);
                float g = ColorHelper.getAlphaFloat(integer);
                return f != 1.0F ? ColorHelper.withAlpha(ColorHelper.channelFromFloat(f * g), integer) : integer;
            } else {
                return this.shadow ? ColorHelper.scaleRgb(textColor, 0.25F) : 0;
            }
        }

        @Nullable
        @Override
        public ScreenRect getScreenRect() {
            if (!(this.minX >= this.maxX) && !(this.minY >= this.maxY)) {
                int i = MathHelper.floor(this.minX);
                int j = MathHelper.floor(this.minY);
                int k = MathHelper.ceil(this.maxX);
                int l = MathHelper.ceil(this.maxY);
                return new ScreenRect(i, j, k - i, l - j);
            } else {
                return null;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface GlyphDrawable {
        void draw(TextRenderer.GlyphDrawer glyphDrawer);

        @Nullable
        ScreenRect getScreenRect();
    }

    @Environment(EnvType.CLIENT)
    public interface GlyphDrawer {
        static TextRenderer.GlyphDrawer drawing(
            final VertexConsumerProvider vertexConsumers, final Matrix4f matrix, final TextRenderer.TextLayerType layerType, final int light
        ) {
            return new TextRenderer.GlyphDrawer() {
                @Override
                public void drawGlyph(class_11767 glyph) {
                    this.method_73365(glyph);
                }

                @Override
                public void drawRectangle(class_11767 bakedGlyph) {
                    this.method_73365(bakedGlyph);
                }

                private void method_73365(class_11767 lvt1) {
                    VertexConsumer vertexConsumer = vertexConsumers.getBuffer(lvt1.method_73401(layerType));
                    lvt1.method_73403(matrix, vertexConsumer, light, false);
                }
            };
        }

        void drawGlyph(class_11767 glyph);

        void drawRectangle(class_11767 bakedGlyph);
    }

    @Environment(EnvType.CLIENT)
    public interface GlyphsProvider {
        GlyphProvider getGlyphs(StyleSpriteSource source);

        class_11769 method_73366();
    }

    @Environment(EnvType.CLIENT)
    public enum TextLayerType {
        NORMAL,
        SEE_THROUGH,
        POLYGON_OFFSET;
    }
}

