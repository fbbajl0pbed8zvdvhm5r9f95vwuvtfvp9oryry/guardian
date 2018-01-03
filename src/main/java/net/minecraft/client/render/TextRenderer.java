package net.minecraft.client.render;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.text.Formatting;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextRenderer implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier[] UNICODE_PAGE_LOCATIONS = new Identifier[256];
    private final int[] characterWidths = new int[256];
    public int fontHeight = 9;
    public Random random = new Random();
    private final byte[] glyphSizes = new byte[65536];
    private final int[] colors = new int[32];
    private final Identifier fontLocation;
    private final TextureManager textureManager;
    private float x;
    private float y;
    private boolean unicode;
    private boolean bidirectional;
    private float r;
    private float g;
    private float b;
    private float a;
    private int color;
    private boolean obfuscated;
    private boolean bold;
    private boolean italic;
    private boolean underlined;
    private boolean strikethrough;

    public TextRenderer(GameOptions gameOptions, Identifier identifier, TextureManager textureManager, boolean bl) {
        this.fontLocation = identifier;
        this.textureManager = textureManager;
        this.unicode = bl;
        textureManager.bind(this.fontLocation);

        for (int i = 0; i < 32; i++) {
            int j = (i >> 3 & 1) * 85;
            int k = (i >> 2 & 1) * 170 + j;
            int l = (i >> 1 & 1) * 170 + j;
            int m = (i >> 0 & 1) * 170 + j;
            if (i == 6) {
                k += 85;
            }

            if (i >= 16) {
                k /= 4;
                l /= 4;
                m /= 4;
            }

            this.colors[i] = (k & 0xFF) << 16 | (l & 0xFF) << 8 | m & 0xFF;
        }

        this.initGlyphSizes();
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.init();
        this.initGlyphSizes();
    }

    private void init() {
        try (
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(this.fontLocation);
            NativeImage nativeImage = NativeImage.read(resource.asStream());
        ) {
            int i = nativeImage.getWidth();
            int j = nativeImage.getHeight();
            int k = j / 16;
            int l = i / 16;
            int m = 1;
            float f = 8.0F / l;

            for (int n = 0; n < 256; n++) {
                int o = n % 16;
                int p = n / 16;
                if (n == 32) {
                    this.characterWidths[n] = 4;
                }

                int q;
                for (q = l - 1; q >= 0; q--) {
                    int r = o * l + q;
                    boolean bl = true;

                    for (int s = 0; s < k && bl; s++) {
                        int t = p * l + s;
                        if ((nativeImage.getPixelRGBA(r, t) >> 24 & 0xFF) != 0) {
                            bl = false;
                        }
                    }

                    if (!bl) {
                        break;
                    }
                }

                this.characterWidths[n] = (int)(0.5 + ++q * f) + 1;
            }
        } catch (IOException iOException) {
            LOGGER.error("Cannot load font glyphs, font will not display correctly", iOException);
        }
    }

    private void initGlyphSizes() {
        Resource resource = null;

        try {
            resource = Minecraft.getInstance().getResourceManager().getResource(new Identifier("font/glyph_sizes.bin"));
            resource.asStream().read(this.glyphSizes);
        } catch (IOException iOException) {
            LOGGER.error("Cannot load font/glyph_sizes.bin, unicode glyphs will not render correctly");
        } finally {
            IOUtils.closeQuietly(resource);
        }
    }

    private float drawGlyph(char c, boolean bl) {
        if (c == ' ') {
            return 4.0F;
        }

        int i = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(c);
        return i != -1 && !this.unicode ? this.drawBasicGlyph(i, bl) : this.drawUnicodeGlyph(c, bl);
    }

    private float drawBasicGlyph(int i, boolean bl) {
        int j = i % 16 * 8;
        int k = i / 16 * 8;
        int l = bl ? 1 : 0;
        this.textureManager.bind(this.fontLocation);
        int m = this.characterWidths[i];
        float f = m - 0.01F;
        GlStateManager.begin(5);
        GlStateManager.texCoord2f(j / 128.0F, k / 128.0F);
        GlStateManager.vertex3f(this.x + l, this.y, 0.0F);
        GlStateManager.texCoord2f(j / 128.0F, (k + 7.99F) / 128.0F);
        GlStateManager.vertex3f(this.x - l, this.y + 7.99F, 0.0F);
        GlStateManager.texCoord2f((j + f - 1.0F) / 128.0F, k / 128.0F);
        GlStateManager.vertex3f(this.x + f - 1.0F + l, this.y, 0.0F);
        GlStateManager.texCoord2f((j + f - 1.0F) / 128.0F, (k + 7.99F) / 128.0F);
        GlStateManager.vertex3f(this.x + f - 1.0F - l, this.y + 7.99F, 0.0F);
        GlStateManager.end();
        return m;
    }

    private Identifier getFontPage(int i) {
        if (UNICODE_PAGE_LOCATIONS[i] == null) {
            UNICODE_PAGE_LOCATIONS[i] = new Identifier(String.format("textures/font/unicode_page_%02x.png", i));
        }

        return UNICODE_PAGE_LOCATIONS[i];
    }

    private void bindFontPageTexture(int i) {
        this.textureManager.bind(this.getFontPage(i));
    }

    private float drawUnicodeGlyph(char c, boolean bl) {
        int i = this.glyphSizes[c] & 255;
        if (i == 0) {
            return 0.0F;
        }

        int j = c / 256;
        this.bindFontPageTexture(j);
        int k = i >>> 4;
        int l = i & 15;
        float f = k;
        float g = l + 1;
        float h = c % 16 * 16 + f;
        float m = (c & 255) / 16 * 16;
        float n = g - f - 0.02F;
        float o = bl ? 1.0F : 0.0F;
        GlStateManager.begin(5);
        GlStateManager.texCoord2f(h / 256.0F, m / 256.0F);
        GlStateManager.vertex3f(this.x + o, this.y, 0.0F);
        GlStateManager.texCoord2f(h / 256.0F, (m + 15.98F) / 256.0F);
        GlStateManager.vertex3f(this.x - o, this.y + 7.99F, 0.0F);
        GlStateManager.texCoord2f((h + n) / 256.0F, m / 256.0F);
        GlStateManager.vertex3f(this.x + n / 2.0F + o, this.y, 0.0F);
        GlStateManager.texCoord2f((h + n) / 256.0F, (m + 15.98F) / 256.0F);
        GlStateManager.vertex3f(this.x + n / 2.0F - o, this.y + 7.99F, 0.0F);
        GlStateManager.end();
        return (g - f) / 2.0F + 1.0F;
    }

    public int drawWithShadow(String string, float f, float g, int i) {
        return this.draw(string, f, g, i, true);
    }

    public int draw(String string, int i, int j, int k) {
        return this.draw(string, i, j, k, false);
    }

    public int draw(String string, float f, float g, int i, boolean bl) {
        GlStateManager.enableAlphaTest();
        this.reset();
        int k;
        if (bl) {
            k = this.drawLayer(string, f + 1.0F, g + 1.0F, i, true);
            k = Math.max(k, this.drawLayer(string, f, g, i, false));
        } else {
            k = this.drawLayer(string, f, g, i, false);
        }

        return k;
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

    private void reset() {
        this.obfuscated = false;
        this.bold = false;
        this.italic = false;
        this.underlined = false;
        this.strikethrough = false;
    }

    private void drawLayer(String string, boolean bl) {
        for (int i = 0; i < string.length(); i++) {
            char c = string.charAt(i);
            if (c == 167 && i + 1 < string.length()) {
                int j = "0123456789abcdefklmnor".indexOf(String.valueOf(string.charAt(i + 1)).toLowerCase(Locale.ROOT).charAt(0));
                if (j < 16) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underlined = false;
                    this.italic = false;
                    if (j < 0 || j > 15) {
                        j = 15;
                    }

                    if (bl) {
                        j += 16;
                    }

                    int k = this.colors[j];
                    this.color = k;
                    GlStateManager.color4f((k >> 16) / 255.0F, (k >> 8 & 0xFF) / 255.0F, (k & 0xFF) / 255.0F, this.a);
                } else if (j == 16) {
                    this.obfuscated = true;
                } else if (j == 17) {
                    this.bold = true;
                } else if (j == 18) {
                    this.strikethrough = true;
                } else if (j == 19) {
                    this.underlined = true;
                } else if (j == 20) {
                    this.italic = true;
                } else if (j == 21) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underlined = false;
                    this.italic = false;
                    GlStateManager.color4f(this.r, this.g, this.b, this.a);
                }

                i++;
            } else {
                int l = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                    .indexOf(c);
                if (this.obfuscated && l != -1) {
                    int m = this.getWidth(c);

                    char d;
                    do {
                        l = this.random
                            .nextInt(
                                "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                                    .length()
                            );
                        d = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                            .charAt(l);
                    } while (m != this.getWidth(d));

                    c = d;
                }

                float f = this.unicode ? 0.5F : 1.0F;
                boolean bl2 = (c == 0 || l == -1 || this.unicode) && bl;
                if (bl2) {
                    this.x -= f;
                    this.y -= f;
                }

                float g = this.drawGlyph(c, this.italic);
                if (bl2) {
                    this.x += f;
                    this.y += f;
                }

                if (this.bold) {
                    this.x += f;
                    if (bl2) {
                        this.x -= f;
                        this.y -= f;
                    }

                    this.drawGlyph(c, this.italic);
                    this.x -= f;
                    if (bl2) {
                        this.x += f;
                        this.y += f;
                    }

                    g++;
                }

                if (this.strikethrough) {
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    GlStateManager.disableTexture();
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION);
                    bufferBuilder.vertex(this.x, this.y + this.fontHeight / 2, 0.0).nextVertex();
                    bufferBuilder.vertex(this.x + g, this.y + this.fontHeight / 2, 0.0).nextVertex();
                    bufferBuilder.vertex(this.x + g, this.y + this.fontHeight / 2 - 1.0F, 0.0).nextVertex();
                    bufferBuilder.vertex(this.x, this.y + this.fontHeight / 2 - 1.0F, 0.0).nextVertex();
                    tesselator.end();
                    GlStateManager.enableTexture();
                }

                if (this.underlined) {
                    Tesselator tesselator2 = Tesselator.getInstance();
                    BufferBuilder bufferBuilder2 = tesselator2.getBuffer();
                    GlStateManager.disableTexture();
                    bufferBuilder2.begin(7, DefaultVertexFormat.POSITION);
                    int n = this.underlined ? -1 : 0;
                    bufferBuilder2.vertex(this.x + n, this.y + this.fontHeight, 0.0).nextVertex();
                    bufferBuilder2.vertex(this.x + g, this.y + this.fontHeight, 0.0).nextVertex();
                    bufferBuilder2.vertex(this.x + g, this.y + this.fontHeight - 1.0F, 0.0).nextVertex();
                    bufferBuilder2.vertex(this.x + n, this.y + this.fontHeight - 1.0F, 0.0).nextVertex();
                    tesselator2.end();
                    GlStateManager.enableTexture();
                }

                this.x += (int)g;
            }
        }
    }

    private int drawLayerAligned(String string, int i, int j, int k, int l, boolean bl) {
        if (this.bidirectional) {
            int m = this.getWidth(this.bidirectionalShaping(string));
            i = i + k - m;
        }

        return this.drawLayer(string, i, j, l, bl);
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

        if (bl) {
            i = (i & 16579836) >> 2 | i & 0xFF000000;
        }

        this.r = (i >> 16 & 0xFF) / 255.0F;
        this.g = (i >> 8 & 0xFF) / 255.0F;
        this.b = (i & 0xFF) / 255.0F;
        this.a = (i >> 24 & 0xFF) / 255.0F;
        GlStateManager.color4f(this.r, this.g, this.b, this.a);
        this.x = f;
        this.y = g;
        this.drawLayer(string, bl);
        return (int)this.x;
    }

    public int getWidth(String string) {
        if (string == null) {
            return 0;
        }

        int i = 0;
        boolean bl = false;

        for (int j = 0; j < string.length(); j++) {
            char c = string.charAt(j);
            int k = this.getWidth(c);
            if (c == 167 && j < string.length() - 1) {
                c = string.charAt(++j);
                if (c == 'l' || c == 'L') {
                    bl = true;
                } else if (c == 'r' || c == 'R') {
                    bl = false;
                }

                k = 0;
            }

            i += k;
            if (bl && k > 0) {
                i++;
            }
        }

        return i;
    }

    private int getWidth(char c) {
        if (c == 167) {
            return 0;
        } else if (c == ' ') {
            return 4;
        } else {
            int i = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                .indexOf(c);
            if (c > 0 && i != -1 && !this.unicode) {
                return this.characterWidths[i];
            } else if (this.glyphSizes[c] != 0) {
                int j = this.glyphSizes[c] & 255;
                int k = j >>> 4;
                int l = j & 15;
                l++;
                return (l - k) / 2 + 1;
            } else {
                return 0;
            }
        }
    }

    public String trim(String string, int i) {
        return this.trim(string, i, false);
    }

    public String trim(String string, int i, boolean bl) {
        StringBuilder stringBuilder = new StringBuilder();
        int j = 0;
        int k = bl ? string.length() - 1 : 0;
        int l = bl ? -1 : 1;
        boolean bl2 = false;
        boolean bl3 = false;

        for (int m = k; m >= 0 && m < string.length() && j < i; m += l) {
            char c = string.charAt(m);
            int n = this.getWidth(c);
            if (bl2) {
                bl2 = false;
                if (c == 'l' || c == 'L') {
                    bl3 = true;
                } else if (c == 'r' || c == 'R') {
                    bl3 = false;
                }
            } else if (c == 167) {
                bl2 = true;
            } else {
                j += n;
                if (bl3) {
                    j++;
                }
            }

            if (j > i) {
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
        this.reset();
        this.color = l;
        string = this.removeTrailingLineBreaks(string);
        this.splitAndDrawLayers(string, i, j, k, false);
    }

    private void splitAndDrawLayers(String string, int i, int j, int k, boolean bl) {
        for (String string2 : this.split(string, k)) {
            this.drawLayerAligned(string2, i, j, k, this.color, bl);
            j += this.fontHeight;
        }
    }

    public int splitAndGetHeight(String string, int i) {
        return this.fontHeight * this.split(string, i).size();
    }

    public void setUnicode(boolean bl) {
        this.unicode = bl;
    }

    public boolean getUnicode() {
        return this.unicode;
    }

    public void setBidirectional(boolean bl) {
        this.bidirectional = bl;
    }

    public List<String> split(String string, int i) {
        return Arrays.asList(this.insertLineBreaks(string, i).split("\n"));
    }

    private String insertLineBreaks(String string, int i) {
        String string2 = "";

        while (!string.isEmpty()) {
            int j = this.indexAtWidth(string, i);
            if (string.length() <= j) {
                return string2 + string;
            }

            String string3 = string.substring(0, j);
            char c = string.charAt(j);
            boolean bl = c == ' ' || c == '\n';
            string = isolateFormatting(string3) + string.substring(j + (bl ? 1 : 0));
            string2 = string2 + string3 + "\n";
        }

        return string2;
    }

    private int indexAtWidth(String string, int i) {
        int j = Math.max(1, i);
        int k = string.length();
        int l = 0;
        int m = 0;
        int n = -1;
        boolean bl = false;
        boolean bl2 = true;

        while (m < k) {
            char c = string.charAt(m);
            switch (c) {
                case '\n':
                    m--;
                    break;
                case ' ':
                    n = m;
                default:
                    if (l != 0) {
                        bl2 = false;
                    }

                    l += this.getWidth(c);
                    if (bl) {
                        l++;
                    }
                    break;
                case '§':
                    if (m < k - 1) {
                        char d = string.charAt(++m);
                        if (d == 'l' || d == 'L') {
                            bl = true;
                        } else if (d == 'r' || d == 'R' || isColor(d)) {
                            bl = false;
                        }
                    }
            }

            if (c == '\n') {
                n = ++m;
                break;
            }

            if (l > j) {
                if (bl2) {
                    m++;
                }
                break;
            }

            m++;
        }

        return m != k && n != -1 && n < m ? n : m;
    }

    private static boolean isColor(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
    }

    private static boolean isFormatting(char c) {
        return c >= 'k' && c <= 'o' || c >= 'K' && c <= 'O' || c == 'r' || c == 'R';
    }

    public static String isolateFormatting(String string) {
        String string2 = Character.toString('§');
        String string3 = "";
        int i = -1;
        int j = string.length();

        while ((i = string.indexOf(167, i + 1)) != -1) {
            if (i < j - 1) {
                char c = string.charAt(i + 1);
                if (isColor(c)) {
                    string3 = string2 + c;
                } else if (isFormatting(c)) {
                    string3 = string3 + string2 + c;
                }
            }
        }

        return string3;
    }

    public boolean isBidirectional() {
        return this.bidirectional;
    }

    public int getColor(Formatting formatting) {
        int i = formatting.getId();
        return i >= 0 && i < this.colors.length ? this.colors[i] : -1;
    }
}

