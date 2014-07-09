package net.minecraft.client.render;

import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.resource.Identifier;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextRenderer implements ResourceReloadListener {
    private static final Identifier[] UNICODE_PAGE_LOCATIONS = new Identifier[256];
    private int[] characterWidths = new int[256];
    public int fontHeight = 9;
    public Random random = new Random();
    private byte[] glyphSizes = new byte[65536];
    private int[] colors = new int[32];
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

    public TextRenderer(GameOptions var1, Identifier var2, TextureManager var3, boolean var4) {
        this.fontLocation = var2;
        this.textureManager = var3;
        this.unicode = var4;
        var3.bind(this.fontLocation);

        for (int var5 = 0; var5 < 32; var5++) {
            int var6 = (var5 >> 3 & 1) * 85;
            int var7 = (var5 >> 2 & 1) * 170 + var6;
            int var8 = (var5 >> 1 & 1) * 170 + var6;
            int var9 = (var5 >> 0 & 1) * 170 + var6;
            if (var5 == 6) {
                var7 += 85;
            }

            if (var1.anaglyph) {
                int var10 = (var7 * 30 + var8 * 59 + var9 * 11) / 100;
                int var11 = (var7 * 30 + var8 * 70) / 100;
                int var12 = (var7 * 30 + var9 * 70) / 100;
                var7 = var10;
                var8 = var11;
                var9 = var12;
            }

            if (var5 >= 16) {
                var7 /= 4;
                var8 /= 4;
                var9 /= 4;
            }

            this.colors[var5] = (var7 & 0xFF) << 16 | (var8 & 0xFF) << 8 | var9 & 0xFF;
        }

        this.initGlyphSizes();
    }

    @Override
    public void reload(ResourceManager var1) {
        this.init();
    }

    private void init() {
        BufferedImage var1;
        try {
            var1 = TextureUtil.readImage(Minecraft.getInstance().getResourceManager().getResource(this.fontLocation).asStream());
        } catch (IOException var17) {
            throw new RuntimeException(var17);
        }

        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        int[] var4 = new int[var2 * var3];
        var1.getRGB(0, 0, var2, var3, var4, 0, var2);
        int var5 = var3 / 16;
        int var6 = var2 / 16;
        byte var7 = 1;
        float var8 = 8.0F / var6;

        for (int var9 = 0; var9 < 256; var9++) {
            int var10 = var9 % 16;
            int var11 = var9 / 16;
            if (var9 == 32) {
                this.characterWidths[var9] = 3 + var7;
            }

            int var12;
            for (var12 = var6 - 1; var12 >= 0; var12--) {
                int var13 = var10 * var6 + var12;
                boolean var14 = true;

                for (int var15 = 0; var15 < var5 && var14; var15++) {
                    int var16 = (var11 * var6 + var15) * var2;
                    if ((var4[var13 + var16] >> 24 & 0xFF) != 0) {
                        var14 = false;
                    }
                }

                if (!var14) {
                    break;
                }
            }

            this.characterWidths[var9] = (int)(0.5 + ++var12 * var8) + var7;
        }
    }

    private void initGlyphSizes() {
        InputStream var1 = null;

        try {
            var1 = Minecraft.getInstance().getResourceManager().getResource(new Identifier("font/glyph_sizes.bin")).asStream();
            var1.read(this.glyphSizes);
        } catch (IOException var6) {
            throw new RuntimeException(var6);
        } finally {
            IOUtils.closeQuietly(var1);
        }
    }

    private float drawGlyph(int var1, char var2, boolean var3) {
        if (var2 == ' ') {
            return 4.0F;
        } else {
            return "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                            .indexOf(var2)
                        != -1
                    && !this.unicode
                ? this.drawBasicGlyph(var1, var3)
                : this.drawUnicodeGlyph(var2, var3);
        }
    }

    private float drawBasicGlyph(int var1, boolean var2) {
        float var3 = var1 % 16 * 8;
        float var4 = var1 / 16 * 8;
        float var5 = var2 ? 1.0F : 0.0F;
        this.textureManager.bind(this.fontLocation);
        float var6 = this.characterWidths[var1] - 0.01F;
        GL11.glBegin(5);
        GL11.glTexCoord2f(var3 / 128.0F, var4 / 128.0F);
        GL11.glVertex3f(this.x + var5, this.y, 0.0F);
        GL11.glTexCoord2f(var3 / 128.0F, (var4 + 7.99F) / 128.0F);
        GL11.glVertex3f(this.x - var5, this.y + 7.99F, 0.0F);
        GL11.glTexCoord2f((var3 + var6 - 1.0F) / 128.0F, var4 / 128.0F);
        GL11.glVertex3f(this.x + var6 - 1.0F + var5, this.y, 0.0F);
        GL11.glTexCoord2f((var3 + var6 - 1.0F) / 128.0F, (var4 + 7.99F) / 128.0F);
        GL11.glVertex3f(this.x + var6 - 1.0F - var5, this.y + 7.99F, 0.0F);
        GL11.glEnd();
        return this.characterWidths[var1];
    }

    private Identifier getFontPage(int var1) {
        if (UNICODE_PAGE_LOCATIONS[var1] == null) {
            UNICODE_PAGE_LOCATIONS[var1] = new Identifier(String.format("textures/font/unicode_page_%02x.png", var1));
        }

        return UNICODE_PAGE_LOCATIONS[var1];
    }

    private void bindFontPageTexture(int var1) {
        this.textureManager.bind(this.getFontPage(var1));
    }

    private float drawUnicodeGlyph(char var1, boolean var2) {
        if (this.glyphSizes[var1] == 0) {
            return 0.0F;
        }

        int var3 = var1 / 256;
        this.bindFontPageTexture(var3);
        int var4 = this.glyphSizes[var1] >>> 4;
        int var5 = this.glyphSizes[var1] & 15;
        float var6 = var4;
        float var7 = var5 + 1;
        float var8 = var1 % 16 * 16 + var6;
        float var9 = (var1 & 255) / 16 * 16;
        float var10 = var7 - var6 - 0.02F;
        float var11 = var2 ? 1.0F : 0.0F;
        GL11.glBegin(5);
        GL11.glTexCoord2f(var8 / 256.0F, var9 / 256.0F);
        GL11.glVertex3f(this.x + var11, this.y, 0.0F);
        GL11.glTexCoord2f(var8 / 256.0F, (var9 + 15.98F) / 256.0F);
        GL11.glVertex3f(this.x - var11, this.y + 7.99F, 0.0F);
        GL11.glTexCoord2f((var8 + var10) / 256.0F, var9 / 256.0F);
        GL11.glVertex3f(this.x + var10 / 2.0F + var11, this.y, 0.0F);
        GL11.glTexCoord2f((var8 + var10) / 256.0F, (var9 + 15.98F) / 256.0F);
        GL11.glVertex3f(this.x + var10 / 2.0F - var11, this.y + 7.99F, 0.0F);
        GL11.glEnd();
        return (var7 - var6) / 2.0F + 1.0F;
    }

    public int drawWithShadow(String var1, float var2, float var3, int var4) {
        return this.draw(var1, var2, var3, var4, true);
    }

    public int draw(String var1, int var2, int var3, int var4) {
        return this.draw(var1, var2, var3, var4, false);
    }

    public int draw(String var1, float var2, float var3, int var4, boolean var5) {
        GlStateManager.enableAlphaTest();
        this.reset();
        int var7;
        if (var5) {
            var7 = this.drawLayer(var1, var2 + 1.0F, var3 + 1.0F, var4, true);
            var7 = Math.max(var7, this.drawLayer(var1, var2, var3, var4, false));
        } else {
            var7 = this.drawLayer(var1, var2, var3, var4, false);
        }

        return var7;
    }

    private String bidirectionalShaping(String var1) {
        try {
            Bidi var2 = new Bidi(new ArabicShaping(8).shape(var1), 127);
            var2.setReorderingMode(0);
            return var2.writeReordered(2);
        } catch (ArabicShapingException var3) {
            return var1;
        }
    }

    private void reset() {
        this.obfuscated = false;
        this.bold = false;
        this.italic = false;
        this.underlined = false;
        this.strikethrough = false;
    }

    private void drawLayer(String var1, boolean var2) {
        for (int var3 = 0; var3 < var1.length(); var3++) {
            char var4 = var1.charAt(var3);
            if (var4 == 167 && var3 + 1 < var1.length()) {
                int var12 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase().charAt(var3 + 1));
                if (var12 < 16) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underlined = false;
                    this.italic = false;
                    if (var12 < 0 || var12 > 15) {
                        var12 = 15;
                    }

                    if (var2) {
                        var12 += 16;
                    }

                    int var14 = this.colors[var12];
                    this.color = var14;
                    GlStateManager.color4f((var14 >> 16) / 255.0F, (var14 >> 8 & 0xFF) / 255.0F, (var14 & 0xFF) / 255.0F, this.a);
                } else if (var12 == 16) {
                    this.obfuscated = true;
                } else if (var12 == 17) {
                    this.bold = true;
                } else if (var12 == 18) {
                    this.strikethrough = true;
                } else if (var12 == 19) {
                    this.underlined = true;
                } else if (var12 == 20) {
                    this.italic = true;
                } else if (var12 == 21) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underlined = false;
                    this.italic = false;
                    GlStateManager.color4f(this.r, this.g, this.b, this.a);
                }

                var3++;
            } else {
                int var5 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                    .indexOf(var4);
                if (this.obfuscated && var5 != -1) {
                    int var6;
                    do {
                        var6 = this.random.nextInt(this.characterWidths.length);
                    } while (this.characterWidths[var5] != this.characterWidths[var6]);

                    var5 = var6;
                }

                float var13 = this.unicode ? 0.5F : 1.0F;
                boolean var7 = (var4 == 0 || var5 == -1 || this.unicode) && var2;
                if (var7) {
                    this.x -= var13;
                    this.y -= var13;
                }

                float var8 = this.drawGlyph(var5, var4, this.italic);
                if (var7) {
                    this.x += var13;
                    this.y += var13;
                }

                if (this.bold) {
                    this.x += var13;
                    if (var7) {
                        this.x -= var13;
                        this.y -= var13;
                    }

                    this.drawGlyph(var5, var4, this.italic);
                    this.x -= var13;
                    if (var7) {
                        this.x += var13;
                        this.y += var13;
                    }

                    var8++;
                }

                if (this.strikethrough) {
                    Tesselator var9 = Tesselator.getInstance();
                    BufferBuilder var10 = var9.getBuffer();
                    GlStateManager.disableTexture();
                    var10.begin();
                    var10.vertex(this.x, this.y + this.fontHeight / 2, 0.0);
                    var10.vertex(this.x + var8, this.y + this.fontHeight / 2, 0.0);
                    var10.vertex(this.x + var8, this.y + this.fontHeight / 2 - 1.0F, 0.0);
                    var10.vertex(this.x, this.y + this.fontHeight / 2 - 1.0F, 0.0);
                    var9.end();
                    GlStateManager.enableTexture();
                }

                if (this.underlined) {
                    Tesselator var15 = Tesselator.getInstance();
                    BufferBuilder var16 = var15.getBuffer();
                    GlStateManager.disableTexture();
                    var16.begin();
                    int var11 = this.underlined ? -1 : 0;
                    var16.vertex(this.x + var11, this.y + this.fontHeight, 0.0);
                    var16.vertex(this.x + var8, this.y + this.fontHeight, 0.0);
                    var16.vertex(this.x + var8, this.y + this.fontHeight - 1.0F, 0.0);
                    var16.vertex(this.x + var11, this.y + this.fontHeight - 1.0F, 0.0);
                    var15.end();
                    GlStateManager.enableTexture();
                }

                this.x += (int)var8;
            }
        }
    }

    private int drawLayerAligned(String var1, int var2, int var3, int var4, int var5, boolean var6) {
        if (this.bidirectional) {
            int var7 = this.getWidth(this.bidirectionalShaping(var1));
            var2 = var2 + var4 - var7;
        }

        return this.drawLayer(var1, var2, var3, var5, var6);
    }

    private int drawLayer(String var1, float var2, float var3, int var4, boolean var5) {
        if (var1 == null) {
            return 0;
        }

        if (this.bidirectional) {
            var1 = this.bidirectionalShaping(var1);
        }

        if ((var4 & -67108864) == 0) {
            var4 |= -16777216;
        }

        if (var5) {
            var4 = (var4 & 16579836) >> 2 | var4 & 0xFF000000;
        }

        this.r = (var4 >> 16 & 0xFF) / 255.0F;
        this.g = (var4 >> 8 & 0xFF) / 255.0F;
        this.b = (var4 & 0xFF) / 255.0F;
        this.a = (var4 >> 24 & 0xFF) / 255.0F;
        GlStateManager.color4f(this.r, this.g, this.b, this.a);
        this.x = var2;
        this.y = var3;
        this.drawLayer(var1, var5);
        return (int)this.x;
    }

    public int getWidth(String var1) {
        if (var1 == null) {
            return 0;
        }

        int var2 = 0;
        boolean var3 = false;

        for (int var4 = 0; var4 < var1.length(); var4++) {
            char var5 = var1.charAt(var4);
            int var6 = this.getWidth(var5);
            if (var6 < 0 && var4 < var1.length() - 1) {
                var5 = var1.charAt(++var4);
                if (var5 == 'l' || var5 == 'L') {
                    var3 = true;
                } else if (var5 == 'r' || var5 == 'R') {
                    var3 = false;
                }

                var6 = 0;
            }

            var2 += var6;
            if (var3 && var6 > 0) {
                var2++;
            }
        }

        return var2;
    }

    public int getWidth(char var1) {
        if (var1 == 167) {
            return -1;
        }

        if (var1 == ' ') {
            return 4;
        }

        int var2 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
            .indexOf(var1);
        if (var1 > 0 && var2 != -1 && !this.unicode) {
            return this.characterWidths[var2];
        }

        if (this.glyphSizes[var1] != 0) {
            int var3 = this.glyphSizes[var1] >>> 4;
            int var4 = this.glyphSizes[var1] & 15;
            if (var4 > 7) {
                var4 = 15;
                var3 = 0;
            }

            var4++;
            return (var4 - var3) / 2 + 1;
        } else {
            return 0;
        }
    }

    public String trim(String var1, int var2) {
        return this.trim(var1, var2, false);
    }

    public String trim(String var1, int var2, boolean var3) {
        StringBuilder var4 = new StringBuilder();
        int var5 = 0;
        int var6 = var3 ? var1.length() - 1 : 0;
        int var7 = var3 ? -1 : 1;
        boolean var8 = false;
        boolean var9 = false;

        for (int var10 = var6; var10 >= 0 && var10 < var1.length() && var5 < var2; var10 += var7) {
            char var11 = var1.charAt(var10);
            int var12 = this.getWidth(var11);
            if (var8) {
                var8 = false;
                if (var11 == 'l' || var11 == 'L') {
                    var9 = true;
                } else if (var11 == 'r' || var11 == 'R') {
                    var9 = false;
                }
            } else if (var12 < 0) {
                var8 = true;
            } else {
                var5 += var12;
                if (var9) {
                    var5++;
                }
            }

            if (var5 > var2) {
                break;
            }

            if (var3) {
                var4.insert(0, var11);
            } else {
                var4.append(var11);
            }
        }

        return var4.toString();
    }

    private String removeTrailingLineBreaks(String var1) {
        while (var1 != null && var1.endsWith("\n")) {
            var1 = var1.substring(0, var1.length() - 1);
        }

        return var1;
    }

    public void splitAndDraw(String var1, int var2, int var3, int var4, int var5) {
        this.reset();
        this.color = var5;
        var1 = this.removeTrailingLineBreaks(var1);
        this.splitAndDrawLayers(var1, var2, var3, var4, false);
    }

    private void splitAndDrawLayers(String var1, int var2, int var3, int var4, boolean var5) {
        for (String var8 : this.split(var1, var4)) {
            this.drawLayerAligned(var8, var2, var3, var4, this.color, var5);
            var3 += this.fontHeight;
        }
    }

    public int splitAndGetHeight(String var1, int var2) {
        return this.fontHeight * this.split(var1, var2).size();
    }

    public void setUnicode(boolean var1) {
        this.unicode = var1;
    }

    public boolean getUnicode() {
        return this.unicode;
    }

    public void setBidirectional(boolean var1) {
        this.bidirectional = var1;
    }

    public List split(String var1, int var2) {
        return Arrays.asList(this.insertLineBreaks(var1, var2).split("\n"));
    }

    String insertLineBreaks(String var1, int var2) {
        int var3 = this.indexAtWidth(var1, var2);
        if (var1.length() <= var3) {
            return var1;
        }

        String var4 = var1.substring(0, var3);
        char var5 = var1.charAt(var3);
        boolean var6 = var5 == ' ' || var5 == '\n';
        String var7 = isolateFormatting(var4) + var1.substring(var3 + (var6 ? 1 : 0));
        return var4 + "\n" + this.insertLineBreaks(var7, var2);
    }

    private int indexAtWidth(String var1, int var2) {
        int var3 = var1.length();
        int var4 = 0;
        int var5 = 0;
        int var6 = -1;
        boolean var7 = false;

        while (var5 < var3) {
            char var8 = var1.charAt(var5);
            switch (var8) {
                case '\n':
                    var5--;
                    break;
                case ' ':
                    var6 = var5;
                default:
                    var4 += this.getWidth(var8);
                    if (var7) {
                        var4++;
                    }
                    break;
                case '§':
                    if (var5 < var3 - 1) {
                        char var9 = var1.charAt(++var5);
                        if (var9 == 'l' || var9 == 'L') {
                            var7 = true;
                        } else if (var9 == 'r' || var9 == 'R' || isColor(var9)) {
                            var7 = false;
                        }
                    }
            }

            if (var8 == '\n') {
                var6 = ++var5;
                break;
            }

            if (var4 > var2) {
                break;
            }

            var5++;
        }

        return var5 != var3 && var6 != -1 && var6 < var5 ? var6 : var5;
    }

    private static boolean isColor(char var0) {
        return var0 >= '0' && var0 <= '9' || var0 >= 'a' && var0 <= 'f' || var0 >= 'A' && var0 <= 'F';
    }

    private static boolean isFormatting(char var0) {
        return var0 >= 'k' && var0 <= 'o' || var0 >= 'K' && var0 <= 'O' || var0 == 'r' || var0 == 'R';
    }

    public static String isolateFormatting(String var0) {
        String var1 = "";
        int var2 = -1;
        int var3 = var0.length();

        while ((var2 = var0.indexOf(167, var2 + 1)) != -1) {
            if (var2 < var3 - 1) {
                char var4 = var0.charAt(var2 + 1);
                if (isColor(var4)) {
                    var1 = "§" + var4;
                } else if (isFormatting(var4)) {
                    var1 = var1 + "§" + var4;
                }
            }
        }

        return var1;
    }

    public boolean isBidirectional() {
        return this.bidirectional;
    }

    public int getColor(char var1) {
        return this.colors["0123456789abcdef".indexOf(var1)];
    }
}

