package net.minecraft.client.font;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.Bidi;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.SharedConstants;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextRenderer {
    private static final Identifier[] PAGES = new Identifier[256];
    private int[] characterWidths = new int[256];
    public int fontHeight = 9;
    public Random random = new Random();
    private byte[] glyphWidths = new byte[65536];
    private int[] colorCodes = new int[32];
    private final Identifier fontTexture;
    private final TextureManager textureManager;
    private float x;
    private float y;
    private boolean unicode;
    private boolean rightToLeft;
    private float red;
    private float green;
    private float blue;
    private float alpha;
    private int color;
    private boolean obfuscated;
    private boolean bold;
    private boolean italic;
    private boolean underline;
    private boolean strikethrough;

    public TextRenderer(GameOptions var1, Identifier var2, TextureManager var3, boolean var4) {
        this.fontTexture = var2;
        this.textureManager = var3;
        this.unicode = var4;
        this.method_5895();
        var3.bindTexture(this.fontTexture);

        for (int var5 = 0; var5 < 32; var5++) {
            int var6 = (var5 >> 3 & 1) * 85;
            int var7 = (var5 >> 2 & 1) * 170 + var6;
            int var8 = (var5 >> 1 & 1) * 170 + var6;
            int var9 = (var5 >> 0 & 1) * 170 + var6;
            if (var5 == 6) {
                var7 += 85;
            }

            if (var1.anaglyph3d) {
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

            this.colorCodes[var5] = (var7 & 0xFF) << 16 | (var8 & 0xFF) << 8 | var9 & 0xFF;
        }
    }

    public void method_5895() {
        this.readGlyphSizes();
        this.init();
    }

    private void init() {
        BufferedImage var1;
        try {
            var1 = ImageIO.read(MinecraftClient.getInstance().getResourceManager().getResource(this.fontTexture).getInputStream());
        } catch (IOException var14) {
            throw new RuntimeException(var14);
        }

        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        int[] var4 = new int[var2 * var3];
        var1.getRGB(0, 0, var2, var3, var4, 0, var2);

        for (int var5 = 0; var5 < 256; var5++) {
            int var6 = var5 % 16;
            int var7 = var5 / 16;

            int var8;
            for (var8 = 7; var8 >= 0; var8--) {
                int var9 = var6 * 8 + var8;
                boolean var10 = true;

                for (int var11 = 0; var11 < 8 && var10; var11++) {
                    int var12 = (var7 * 8 + var11) * var2;
                    int var13 = var4[var9 + var12] & 0xFF;
                    if (var13 > 0) {
                        var10 = false;
                    }
                }

                if (!var10) {
                    break;
                }
            }

            if (var5 == 32) {
                var8 = 2;
            }

            this.characterWidths[var5] = var8 + 2;
        }
    }

    private void readGlyphSizes() {
        try {
            InputStream var1 = MinecraftClient.getInstance().getResourceManager().getResource(new Identifier("font/glyph_sizes.bin")).getInputStream();
            var1.read(this.glyphWidths);
        } catch (IOException var2) {
            throw new RuntimeException(var2);
        }
    }

    private float method_952(int var1, char var2, boolean var3) {
        if (var2 == ' ') {
            return 4.0F;
        } else {
            return var1 > 0 && !this.unicode ? this.drawLayerNormal(var1 + 32, var3) : this.drawLayerUnicode(var2, var3);
        }
    }

    private float drawLayerNormal(int var1, boolean var2) {
        float var3 = var1 % 16 * 8;
        float var4 = var1 / 16 * 8;
        float var5 = var2 ? 1.0F : 0.0F;
        this.textureManager.bindTexture(this.fontTexture);
        float var6 = this.characterWidths[var1] - 0.01F;
        GL11.glBegin(5);
        GL11.glTexCoord2f(var3 / 128.0F, var4 / 128.0F);
        GL11.glVertex3f(this.x + var5, this.y, 0.0F);
        GL11.glTexCoord2f(var3 / 128.0F, (var4 + 7.99F) / 128.0F);
        GL11.glVertex3f(this.x - var5, this.y + 7.99F, 0.0F);
        GL11.glTexCoord2f((var3 + var6) / 128.0F, var4 / 128.0F);
        GL11.glVertex3f(this.x + var6 + var5, this.y, 0.0F);
        GL11.glTexCoord2f((var3 + var6) / 128.0F, (var4 + 7.99F) / 128.0F);
        GL11.glVertex3f(this.x + var6 - var5, this.y + 7.99F, 0.0F);
        GL11.glEnd();
        return this.characterWidths[var1];
    }

    private Identifier getFontPage(int var1) {
        if (PAGES[var1] == null) {
            PAGES[var1] = new Identifier(String.format("textures/font/unicode_page_%02x.png", var1));
        }

        return PAGES[var1];
    }

    private void bindPageTexture(int var1) {
        this.textureManager.bindTexture(this.getFontPage(var1));
    }

    private float drawLayerUnicode(char var1, boolean var2) {
        if (this.glyphWidths[var1] == 0) {
            return 0.0F;
        }

        int var3 = var1 / 256;
        this.bindPageTexture(var3);
        int var4 = this.glyphWidths[var1] >>> 4;
        int var5 = this.glyphWidths[var1] & 15;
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

    public int method_956(String var1, int var2, int var3, int var4) {
        return this.draw(var1, var2, var3, var4, true);
    }

    public int draw(String var1, int var2, int var3, int var4) {
        return this.draw(var1, var2, var3, var4, false);
    }

    public int draw(String var1, int var2, int var3, int var4, boolean var5) {
        this.resetState();
        if (this.rightToLeft) {
            var1 = this.method_970(var1);
        }

        int var7;
        if (var5) {
            var7 = this.method_957(var1, var2 + 1, var3 + 1, var4, true);
            var7 = Math.max(var7, this.method_957(var1, var2, var3, var4, false));
        } else {
            var7 = this.method_957(var1, var2, var3, var4, false);
        }

        return var7;
    }

    private String method_970(String var1) {
        if (var1 != null && Bidi.requiresBidi(var1.toCharArray(), 0, var1.length())) {
            Bidi var2 = new Bidi(var1, -2);
            byte[] var3 = new byte[var2.getRunCount()];
            String[] var4 = new String[var3.length];

            for (int var5 = 0; var5 < var3.length; var5++) {
                int var6 = var2.getRunStart(var5);
                int var7 = var2.getRunLimit(var5);
                int var8 = var2.getRunLevel(var5);
                String var9 = var1.substring(var6, var7);
                var3[var5] = (byte)var8;
                var4[var5] = var9;
            }

            String[] var11 = (String[])var4.clone();
            Bidi.reorderVisually(var3, 0, var4, 0, var3.length);
            StringBuilder var12 = new StringBuilder();

            for (int var13 = 0; var13 < var4.length; var13++) {
                byte var14 = var3[var13];

                for (int var15 = 0; var15 < var11.length; var15++) {
                    if (var11[var15].equals(var4[var13])) {
                        var14 = var3[var15];
                        break;
                    }
                }

                if ((var14 & 1) == 0) {
                    var12.append(var4[var13]);
                } else {
                    for (int var16 = var4[var13].length() - 1; var16 >= 0; var16--) {
                        char var10 = var4[var13].charAt(var16);
                        if (var10 == '(') {
                            var10 = ')';
                        } else if (var10 == ')') {
                            var10 = '(';
                        }

                        var12.append(var10);
                    }
                }
            }

            return var12.toString();
        } else {
            return var1;
        }
    }

    private void resetState() {
        this.obfuscated = false;
        this.bold = false;
        this.italic = false;
        this.underline = false;
        this.strikethrough = false;
    }

    private void draw(String var1, boolean var2) {
        for (int var3 = 0; var3 < var1.length(); var3++) {
            char var4 = var1.charAt(var3);
            if (var4 == 167 && var3 + 1 < var1.length()) {
                int var11 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase().charAt(var3 + 1));
                if (var11 < 16) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underline = false;
                    this.italic = false;
                    if (var11 < 0 || var11 > 15) {
                        var11 = 15;
                    }

                    if (var2) {
                        var11 += 16;
                    }

                    int var13 = this.colorCodes[var11];
                    this.color = var13;
                    GL11.glColor4f((var13 >> 16) / 255.0F, (var13 >> 8 & 0xFF) / 255.0F, (var13 & 0xFF) / 255.0F, this.alpha);
                } else if (var11 == 16) {
                    this.obfuscated = true;
                } else if (var11 == 17) {
                    this.bold = true;
                } else if (var11 == 18) {
                    this.strikethrough = true;
                } else if (var11 == 19) {
                    this.underline = true;
                } else if (var11 == 20) {
                    this.italic = true;
                } else if (var11 == 21) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underline = false;
                    this.italic = false;
                    GL11.glColor4f(this.red, this.green, this.blue, this.alpha);
                }

                var3++;
            } else {
                int var5 = SharedConstants.FONT_CHARS.indexOf(var4);
                if (this.obfuscated && var5 > 0) {
                    int var6;
                    do {
                        var6 = this.random.nextInt(SharedConstants.FONT_CHARS.length());
                    } while (this.characterWidths[var5 + 32] != this.characterWidths[var6 + 32]);

                    var5 = var6;
                }

                float var12 = this.unicode ? 0.5F : 1.0F;
                boolean var7 = (var5 <= 0 || this.unicode) && var2;
                if (var7) {
                    this.x -= var12;
                    this.y -= var12;
                }

                float var8 = this.method_952(var5, var4, this.italic);
                if (var7) {
                    this.x += var12;
                    this.y += var12;
                }

                if (this.bold) {
                    this.x += var12;
                    if (var7) {
                        this.x -= var12;
                        this.y -= var12;
                    }

                    this.method_952(var5, var4, this.italic);
                    this.x -= var12;
                    if (var7) {
                        this.x += var12;
                        this.y += var12;
                    }

                    var8++;
                }

                if (this.strikethrough) {
                    Tessellator var9 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var9.begin();
                    var9.vertex(this.x, this.y + this.fontHeight / 2, 0.0);
                    var9.vertex(this.x + var8, this.y + this.fontHeight / 2, 0.0);
                    var9.vertex(this.x + var8, this.y + this.fontHeight / 2 - 1.0F, 0.0);
                    var9.vertex(this.x, this.y + this.fontHeight / 2 - 1.0F, 0.0);
                    var9.end();
                    GL11.glEnable(3553);
                }

                if (this.underline) {
                    Tessellator var14 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var14.begin();
                    int var10 = this.underline ? -1 : 0;
                    var14.vertex(this.x + var10, this.y + this.fontHeight, 0.0);
                    var14.vertex(this.x + var8, this.y + this.fontHeight, 0.0);
                    var14.vertex(this.x + var8, this.y + this.fontHeight - 1.0F, 0.0);
                    var14.vertex(this.x + var10, this.y + this.fontHeight - 1.0F, 0.0);
                    var14.end();
                    GL11.glEnable(3553);
                }

                this.x += (int)var8;
            }
        }
    }

    private int drawLayer(String var1, int var2, int var3, int var4, int var5, boolean var6) {
        if (this.rightToLeft) {
            var1 = this.method_970(var1);
            int var7 = this.getStringWidth(var1);
            var2 = var2 + var4 - var7;
        }

        return this.method_957(var1, var2, var3, var5, var6);
    }

    private int method_957(String var1, int var2, int var3, int var4, boolean var5) {
        if (var1 == null) {
            return 0;
        }

        if ((var4 & -67108864) == 0) {
            var4 |= -16777216;
        }

        if (var5) {
            var4 = (var4 & 16579836) >> 2 | var4 & 0xFF000000;
        }

        this.red = (var4 >> 16 & 0xFF) / 255.0F;
        this.green = (var4 >> 8 & 0xFF) / 255.0F;
        this.blue = (var4 & 0xFF) / 255.0F;
        this.alpha = (var4 >> 24 & 0xFF) / 255.0F;
        GL11.glColor4f(this.red, this.green, this.blue, this.alpha);
        this.x = var2;
        this.y = var3;
        this.draw(var1, var5);
        return (int)this.x;
    }

    public int getStringWidth(String var1) {
        if (var1 == null) {
            return 0;
        }

        int var2 = 0;
        boolean var3 = false;

        for (int var4 = 0; var4 < var1.length(); var4++) {
            char var5 = var1.charAt(var4);
            int var6 = this.getCharWidth(var5);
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
            if (var3) {
                var2++;
            }
        }

        return var2;
    }

    public int getCharWidth(char var1) {
        if (var1 == 167) {
            return -1;
        }

        if (var1 == ' ') {
            return 4;
        }

        int var2 = SharedConstants.FONT_CHARS.indexOf(var1);
        if (var2 >= 0 && !this.unicode) {
            return this.characterWidths[var2 + 32];
        }

        if (this.glyphWidths[var1] != 0) {
            int var3 = this.glyphWidths[var1] >>> 4;
            int var4 = this.glyphWidths[var1] & 15;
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

    public String trimToWidth(String var1, int var2) {
        return this.trimToWidth(var1, var2, false);
    }

    public String trimToWidth(String var1, int var2, boolean var3) {
        StringBuilder var4 = new StringBuilder();
        int var5 = 0;
        int var6 = var3 ? var1.length() - 1 : 0;
        int var7 = var3 ? -1 : 1;
        boolean var8 = false;
        boolean var9 = false;

        for (int var10 = var6; var10 >= 0 && var10 < var1.length() && var5 < var2; var10 += var7) {
            char var11 = var1.charAt(var10);
            int var12 = this.getCharWidth(var11);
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

    private String trimEndNewlines(String var1) {
        while (var1 != null && var1.endsWith("\n")) {
            var1 = var1.substring(0, var1.length() - 1);
        }

        return var1;
    }

    public void drawTrimmed(String var1, int var2, int var3, int var4, int var5) {
        this.resetState();
        this.color = var5;
        var1 = this.trimEndNewlines(var1);
        this.drawTrimmed(var1, var2, var3, var4, false);
    }

    private void drawTrimmed(String var1, int var2, int var3, int var4, boolean var5) {
        for (String var8 : this.wrapLines(var1, var4)) {
            this.drawLayer(var8, var2, var3, var4, this.color, var5);
            var3 += this.fontHeight;
        }
    }

    public int getHeightSplit(String var1, int var2) {
        return this.fontHeight * this.wrapLines(var1, var2).size();
    }

    public void setUnicode(boolean var1) {
        this.unicode = var1;
    }

    public boolean isUnicode() {
        return this.unicode;
    }

    public void setRightToLeft(boolean var1) {
        this.rightToLeft = var1;
    }

    public List wrapLines(String var1, int var2) {
        return Arrays.asList(this.wrapStringToWidth(var1, var2).split("\n"));
    }

    String wrapStringToWidth(String var1, int var2) {
        int var3 = this.getCharacterCountForWidth(var1, var2);
        if (var1.length() <= var3) {
            return var1;
        }

        String var4 = var1.substring(0, var3);
        char var5 = var1.charAt(var3);
        boolean var6 = var5 == ' ' || var5 == '\n';
        String var7 = getFormattingOnly(var4) + var1.substring(var3 + (var6 ? 1 : 0));
        return var4 + "\n" + this.wrapStringToWidth(var7, var2);
    }

    private int getCharacterCountForWidth(String var1, int var2) {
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
                    var4 += this.getCharWidth(var8);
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

    private static boolean isSpecial(char var0) {
        return var0 >= 'k' && var0 <= 'o' || var0 >= 'K' && var0 <= 'O' || var0 == 'r' || var0 == 'R';
    }

    private static String getFormattingOnly(String var0) {
        String var1 = "";
        int var2 = -1;
        int var3 = var0.length();

        while ((var2 = var0.indexOf(167, var2 + 1)) != -1) {
            if (var2 < var3 - 1) {
                char var4 = var0.charAt(var2 + 1);
                if (isColor(var4)) {
                    var1 = "§" + var4;
                } else if (isSpecial(var4)) {
                    var1 = var1 + "§" + var4;
                }
            }
        }

        return var1;
    }

    public boolean isRightToLeft() {
        return this.rightToLeft;
    }
}

