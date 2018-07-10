package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.FontSet;
import net.minecraft.client.render.font.GlyphInfo;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextRenderer implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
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
        GlStateManager.enableAlphaTest();
        return this.drawLayer(string, f, g, i, true);
    }

    public int draw(String string, float f, float g, int i) {
        GlStateManager.enableAlphaTest();
        return this.drawLayer(string, f, g, i, false);
    }

    private String bidirectionalShaping(String string) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(string), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        } catch (ArabicShapingException var3) {
            return string;
        }
    }

    private int drawLayer(String string, float f, float g, int i, boolean bl) {
        if (string == null) {
            return 0;
        }

        if (this.bidirectional) {
            string = this.bidirectionalShaping(string);
        }

        if ((i & -67108864) == 0) {
            i |= -16777216;
        }

        float h = (i >> 16 & 0xFF) / 255.0F;
        float j = (i >> 8 & 0xFF) / 255.0F;
        float k = (i & 0xFF) / 255.0F;
        float l = (i >> 24 & 0xFF) / 255.0F;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        Identifier identifier = null;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        boolean bl5 = false;
        boolean bl6 = false;
        List<TextRenderer.Effect> list = Collections.emptyList();

        for (int m = 0; m < string.length(); m++) {
            char c = string.charAt(m);
            if (c == 167 && m + 1 < string.length()) {
                Formatting formatting = Formatting.byCode(string.charAt(m + 1));
                if (formatting != null) {
                    if (formatting.shouldReset()) {
                        bl2 = false;
                        bl3 = false;
                        bl6 = false;
                        bl5 = false;
                        bl4 = false;
                        h = (i >> 16 & 0xFF) / 255.0F;
                        j = (i >> 8 & 0xFF) / 255.0F;
                        k = (i & 0xFF) / 255.0F;
                    }

                    if (formatting.getColor() != null) {
                        int n = formatting.getColor();
                        h = (n >> 16 & 0xFF) / 255.0F;
                        j = (n >> 8 & 0xFF) / 255.0F;
                        k = (n & 0xFF) / 255.0F;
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

                m++;
            } else {
                GlyphInfo glyphInfo = this.fonts.getGlyphInfo(c);
                if (bl2 && c != ' ') {
                    glyphInfo = this.fonts.getRandomGlyph(glyphInfo);
                }

                float o = glyphInfo.m_21097816();
                if (glyphInfo.getTextureLocation() != null) {
                    if (glyphInfo.getTextureLocation() != identifier) {
                        tesselator.end();
                        this.textureManager.bind(glyphInfo.getTextureLocation());
                        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                        identifier = glyphInfo.getTextureLocation();
                    }

                    float p = bl ? glyphInfo.m_68971395() : 0.0F;
                    float q = bl3 ? glyphInfo.m_30993084() : 0.0F;
                    if (bl) {
                        glyphInfo.render(this.textureManager, bl4, f + p, g + p, bufferBuilder, h / 4.0F, j / 4.0F, k / 4.0F, l);
                    }

                    glyphInfo.render(this.textureManager, bl4, f, g, bufferBuilder, h, j, k, l);
                    if (bl3) {
                        float r = f;
                        f += q;
                        if (bl) {
                            glyphInfo.render(this.textureManager, bl4, f + p, g + p, bufferBuilder, h / 4.0F, j / 4.0F, k / 4.0F, l);
                        }

                        glyphInfo.render(this.textureManager, bl4, f, g, bufferBuilder, h, j, k, l);
                        f = r;
                        o += q;
                    }
                }

                if (bl6) {
                    if (list.isEmpty()) {
                        list = Lists.newArrayList();
                    }

                    list.add(new TextRenderer.Effect(f, g + this.fontHeight / 2.0F, f + o, g + this.fontHeight / 2.0F - 1.0F, h, j, k, l));
                }

                if (bl5) {
                    if (list.isEmpty()) {
                        list = Lists.newArrayList();
                    }

                    list.add(new TextRenderer.Effect(f - 1.0F, g + this.fontHeight, f + o, g + this.fontHeight - 1.0F, h, j, k, l));
                }

                f += o;
            }
        }

        tesselator.end();
        if (!list.isEmpty()) {
            GlStateManager.disableTexture();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);

            for (TextRenderer.Effect effect : list) {
                effect.render(bufferBuilder);
            }

            tesselator.end();
            GlStateManager.enableTexture();
        }

        return (int)f + (bl ? 1 : 0);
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
                f += this.getWidth(c);
                if (bl) {
                    f++;
                }
            }
        }

        return MathHelper.ceil(f);
    }

    private float getWidth(char c) {
        return c == 167 ? 0.0F : MathHelper.ceil(this.fonts.getGlyphInfo(c).m_21097816());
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

            this.drawLayer(string2, f, j, l, false);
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

    private int indexAtWidth(String string, int i) {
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

