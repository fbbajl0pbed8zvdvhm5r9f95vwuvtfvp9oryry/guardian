package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.BakedGlyph;
import net.minecraft.client.render.font.FontSet;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TextRenderer implements AutoCloseable {
    public int fontHeight = 9;
    public Random random = new Random();
    private final TextureManager textureManager;
    private final FontSet fonts;
    private boolean bidirectional;

    public TextRenderer(TextureManager textureManager, FontSet fontSet) {
        this.textureManager = textureManager;
        this.fonts = fontSet;
    }

    public void reload(List<GlyphProvider> list) {
        this.fonts.reload(list);
    }

    @Override
    public void close() {
        this.fonts.close();
    }

    public int drawWithShadow(String string, float f, float g, int i) {
        GlStateManager.enableAlphaFunc();
        return this.draw(string, f, g, i, true);
    }

    public int draw(String string, float f, float g, int i) {
        GlStateManager.enableAlphaFunc();
        return this.draw(string, f, g, i, false);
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

    private int draw(String string, float f, float g, int i, boolean bl) {
        if (string == null) {
            return 0;
        }

        if (this.bidirectional) {
            string = this.bidirectionalShaping(string);
        }

        if ((i & -67108864) == 0) {
            i |= -16777216;
        }

        if (bl) {
            this.drawLayer(string, f, g, i, true);
        }

        f = this.drawLayer(string, f, g, i, false);
        return (int)f + (bl ? 1 : 0);
    }

    private float drawLayer(String string, float f, float g, int i, boolean bl) {
        float h = bl ? 0.25F : 1.0F;
        float j = (i >> 16 & 0xFF) / 255.0F * h;
        float k = (i >> 8 & 0xFF) / 255.0F * h;
        float l = (i & 0xFF) / 255.0F * h;
        float m = j;
        float n = k;
        float o = l;
        float p = (i >> 24 & 0xFF) / 255.0F;
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        Identifier identifier = null;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;
        boolean bl6 = false;
        List<TextRenderer.Effect> list = Lists.newArrayList();

        for (int q = 0; q < string.length(); q++) {
            char c = string.charAt(q);
            if (c == 167 && q + 1 < string.length()) {
                Formatting formatting = Formatting.byCode(string.charAt(q + 1));
                if (formatting != null) {
                    if (formatting.shouldReset()) {
                        bl2 = false;
                        bl3 = false;
                        bl6 = false;
                        bl5 = false;
                        bl4 = false;
                        m = j;
                        n = k;
                        o = l;
                    }

                    if (formatting.getColor() != null) {
                        int r = formatting.getColor();
                        m = (r >> 16 & 0xFF) / 255.0F * h;
                        n = (r >> 8 & 0xFF) / 255.0F * h;
                        o = (r & 0xFF) / 255.0F * h;
                    } else if (formatting == Formatting.OBFUSCATED) {
                        bl2 = true;
                    } else if (formatting == Formatting.BOLD) {
                        bl3 = true;
                    } else if (formatting == Formatting.STRIKETHROUGH) {
                        bl6 = true;
                    } else if (formatting == Formatting.UNDERLINE) {
                        bl5 = true;
                    } else if (formatting == Formatting.ITALIC) {
                        bl4 = true;
                    }
                }

                q++;
            } else {
                GlyphInfo glyphInfo = this.fonts.getGlyphInfo(c);
                BakedGlyph bakedGlyph = bl2 && c != ' ' ? this.fonts.getRandomGlyph(glyphInfo) : this.fonts.getGlyph(c);
                Identifier identifier2 = bakedGlyph.getTextureLocation();
                if (identifier2 != null) {
                    if (identifier != identifier2) {
                        tessellator.end();
                        this.textureManager.bind(identifier2);
                        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                        identifier = identifier2;
                    }

                    float s = bl3 ? glyphInfo.getBoldOffset() : 0.0F;
                    float t = bl ? glyphInfo.getShadowOffset() : 0.0F;
                    this.drawGlyph(bakedGlyph, bl3, bl4, s, f + t, g + t, bufferBuilder, m, n, o, p);
                }

                float u = glyphInfo.getWidth(bl3);
                float v = bl ? 1.0F : 0.0F;
                if (bl6) {
                    list.add(
                        new TextRenderer.Effect(f + v - 1.0F, g + v + this.fontHeight / 2.0F, f + v + u, g + v + this.fontHeight / 2.0F - 1.0F, m, n, o, p)
                    );
                }

                if (bl5) {
                    list.add(new TextRenderer.Effect(f + v - 1.0F, g + v + this.fontHeight, f + v + u, g + v + this.fontHeight - 1.0F, m, n, o, p));
                }

                f += u;
            }
        }

        tessellator.end();
        if (!list.isEmpty()) {
            GlStateManager.disableBoundTexture();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);

            for (TextRenderer.Effect effect : list) {
                effect.render(bufferBuilder);
            }

            tessellator.end();
            GlStateManager.enableBoundTexture();
        }

        return f;
    }

    private void drawGlyph(
        BakedGlyph bakedGlyph, boolean bl, boolean bl2, float f, float g, float h, BufferBuilder bufferBuilder, float i, float j, float k, float l
    ) {
        bakedGlyph.render(this.textureManager, bl2, g, h, bufferBuilder, i, j, k, l);
        if (bl) {
            bakedGlyph.render(this.textureManager, bl2, g + f, h, bufferBuilder, i, j, k, l);
        }
    }

    public int getWidth(String string) {
        if (string == null) {
            return 0;
        }

        float f = 0.0F;
        boolean bl = false;

        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (c == 167 && i < string.length() - 1) {
                Formatting formatting = Formatting.byCode(string.charAt(++i));
                if (formatting == Formatting.BOLD) {
                    bl = true;
                } else if (formatting != null && formatting.shouldReset()) {
                    bl = false;
                }
            } else {
                f += this.fonts.getGlyphInfo(c).getWidth(bl);
            }
        }

        return MathHelper.ceil(f);
    }

    public float getWidth(char c) {
        return c == 167 ? 0.0F : this.fonts.getGlyphInfo(c).getWidth(false);
    }

    public String trim(String string, int i) {
        return this.trim(string, i, false);
    }

    public String trim(String string, int i, boolean bl) {
        StringBuilder stringBuilder = new StringBuilder();
        float f = 0.0F;
        int j = bl ? string.length() - 1 : 0;
        int k = bl ? -1 : 1;
        boolean bl2 = false;
        boolean bl3 = false;

        for (int l = j; l >= 0 && l < string.length() && f < i; l += k) {
            char c = string.charAt(l);
            if (bl2) {
                bl2 = false;
                Formatting formatting = Formatting.byCode(c);
                if (formatting == Formatting.BOLD) {
                    bl3 = true;
                } else if (formatting != null && formatting.shouldReset()) {
                    bl3 = false;
                }
            } else if (c == 167) {
                bl2 = true;
            } else {
                f += this.getWidth(c);
                if (bl3) {
                    f++;
                }
            }

            if (f > i) {
                break;
            }

            if (bl) {
                stringBuilder.insert(0, c);
            } else {
                stringBuilder.append(c);
            }
        }

        return stringBuilder.toString();
    }

    private String removeTrailingLineBreaks(String string) {
        while (string != null && string.endsWith("\n")) {
            string = string.substring(0, string.length() - 1);
        }

        return string;
    }

    public void splitAndDraw(String string, int i, int j, int k, int l) {
        string = this.removeTrailingLineBreaks(string);
        this.splitAndDrawLayers(string, i, j, k, l);
    }

    private void splitAndDrawLayers(String string, int i, int j, int k, int l) {
        for (String string2 : this.split(string, k)) {
            float f = i;
            if (this.bidirectional) {
                int m = this.getWidth(this.bidirectionalShaping(string2));
                f += k - m;
            }

            this.draw(string2, f, j, l, false);
            j += this.fontHeight;
        }
    }

    public int splitAndGetHeight(String string, int i) {
        return this.fontHeight * this.split(string, i).size();
    }

    public void setBidirectional(boolean bl) {
        this.bidirectional = bl;
    }

    public List<String> split(String string, int i) {
        return Arrays.asList(this.insertLineBreaks(string, i).split("\n"));
    }

    public String insertLineBreaks(String string, int i) {
        String string2 = "";

        while (!string.isEmpty()) {
            int j = this.indexAtWidth(string, i);
            if (string.length() <= j) {
                return string2 + string;
            }

            String string3 = string.substring(0, j);
            char c = string.charAt(j);
            boolean bl = c == ' ' || c == '\n';
            string = Formatting.getLastColors(string3) + string.substring(j + (bl ? 1 : 0));
            string2 = string2 + string3 + "\n";
        }

        return string2;
    }

    public int indexAtWidth(String string, int i) {
        int j = Math.max(1, i);
        int k = string.length();
        float f = 0.0F;
        int l = 0;
        int m = -1;
        boolean bl = false;
        boolean bl2 = true;

        while (l < k) {
            char c = string.charAt(l);
            switch (c) {
                case '\n':
                    l--;
                    break;
                case ' ':
                    m = l;
                default:
                    if (f != 0.0F) {
                        bl2 = false;
                    }

                    f += this.getWidth(c);
                    if (bl) {
                        f++;
                    }
                    break;
                case '§':
                    if (l < k - 1) {
                        Formatting formatting = Formatting.byCode(string.charAt(++l));
                        if (formatting == Formatting.BOLD) {
                            bl = true;
                        } else if (formatting != null && formatting.shouldReset()) {
                            bl = false;
                        }
                    }
            }

            if (c == '\n') {
                m = ++l;
                break;
            }

            if (f > j) {
                if (bl2) {
                    l++;
                }
                break;
            }

            l++;
        }

        return l != k && m != -1 && m < l ? m : l;
    }

    public int m_54558083(String string, int i, int j, boolean bl) {
        int k = j;
        boolean bl2 = i < 0;
        int l = Math.abs(i);

        for (int m = 0; m < l; m++) {
            if (bl2) {
                while (bl && k > 0 && (string.charAt(k - 1) == ' ' || string.charAt(k - 1) == '\n')) {
                    k--;
                }

                while (k > 0 && string.charAt(k - 1) != ' ' && string.charAt(k - 1) != '\n') {
                    k--;
                }
            } else {
                int n = string.length();
                int o = string.indexOf(32, k);
                int p = string.indexOf(10, k);
                if (o == -1 && p == -1) {
                    k = -1;
                } else if (o != -1 && p != -1) {
                    k = Math.min(o, p);
                } else if (o != -1) {
                    k = o;
                } else {
                    k = p;
                }

                if (k == -1) {
                    k = n;
                } else {
                    while (bl && k < n && (string.charAt(k) == ' ' || string.charAt(k) == '\n')) {
                        k++;
                    }
                }
            }
        }

        return k;
    }

    public boolean isBidirectional() {
        return this.bidirectional;
    }

    @Environment(EnvType.CLIENT)
    static class Effect {
        protected final float minX;
        protected final float minY;
        protected final float maxX;
        protected final float maxY;
        protected final float r;
        protected final float g;
        protected final float b;
        protected final float a;

        private Effect(float f, float g, float h, float i, float j, float k, float l, float m) {
            this.minX = f;
            this.minY = g;
            this.maxX = h;
            this.maxY = i;
            this.r = j;
            this.g = k;
            this.b = l;
            this.a = m;
        }

        public void render(BufferBuilder bufferBuilder) {
            bufferBuilder.vertex(this.minX, this.minY, 0.0).color(this.r, this.g, this.b, this.a).nextVertex();
            bufferBuilder.vertex(this.maxX, this.minY, 0.0).color(this.r, this.g, this.b, this.a).nextVertex();
            bufferBuilder.vertex(this.maxX, this.maxY, 0.0).color(this.r, this.g, this.b, this.a).nextVertex();
            bufferBuilder.vertex(this.minX, this.maxY, 0.0).color(this.r, this.g, this.b, this.a).nextVertex();
        }
    }
}

