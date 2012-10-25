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
import net.minecraft.client.TextureManager;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.SharedConstants;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextRenderer {
    private int[] characterWidths = new int[256];
    public int field_1140 = 0;
    public int fontHeight = 9;
    public Random random = new Random();
    private byte[] glyphWidths = new byte[65536];
    private final int[] field_1145 = new int[256];
    private int[] colorCodes = new int[32];
    private int field_1147;
    private final TextureManager field_1148;
    private float x;
    private float y;
    private boolean unicode;
    private boolean rightToLeft;
    private float red;
    private float green;
    private float blue;
    private float alpha;
    private int color;
    private boolean obfuscated = false;
    private boolean bold = false;
    private boolean italic = false;
    private boolean underline = false;
    private boolean strikethrough = false;

    TextRenderer() {
        this.field_1148 = null;
    }

    public TextRenderer(GameOptions var1, String var2, TextureManager var3, boolean var4) {
        this.field_1148 = var3;
        this.unicode = var4;

        BufferedImage var5;
        try {
            var5 = ImageIO.read(TextureManager.class.getResourceAsStream(var2));
            InputStream var6 = TextureManager.class.getResourceAsStream("/font/glyph_sizes.bin");
            var6.read(this.glyphWidths);
        } catch (IOException var18) {
            throw new RuntimeException(var18);
        }

        int var19 = var5.getWidth();
        int var7 = var5.getHeight();
        int[] var8 = new int[var19 * var7];
        var5.getRGB(0, 0, var19, var7, var8, 0, var19);

        for (int var9 = 0; var9 < 256; var9++) {
            int var10 = var9 % 16;
            int var11 = var9 / 16;

            int var12;
            for (var12 = 7; var12 >= 0; var12--) {
                int var13 = var10 * 8 + var12;
                boolean var14 = true;

                for (int var15 = 0; var15 < 8 && var14; var15++) {
                    int var16 = (var11 * 8 + var15) * var19;
                    int var17 = var8[var13 + var16] & 0xFF;
                    if (var17 > 0) {
                        var14 = false;
                    }
                }

                if (!var14) {
                    break;
                }
            }

            if (var9 == 32) {
                var12 = 2;
            }

            this.characterWidths[var9] = var12 + 2;
        }

        this.field_1140 = var3.bind(var5);

        for (int var20 = 0; var20 < 32; var20++) {
            int var21 = (var20 >> 3 & 1) * 85;
            int var22 = (var20 >> 2 & 1) * 170 + var21;
            int var23 = (var20 >> 1 & 1) * 170 + var21;
            int var24 = (var20 >> 0 & 1) * 170 + var21;
            if (var20 == 6) {
                var22 += 85;
            }

            if (var1.anaglyph3d) {
                int var25 = (var22 * 30 + var23 * 59 + var24 * 11) / 100;
                int var26 = (var22 * 30 + var23 * 70) / 100;
                int var27 = (var22 * 30 + var24 * 70) / 100;
                var22 = var25;
                var23 = var26;
                var24 = var27;
            }

            if (var20 >= 16) {
                var22 /= 4;
                var23 /= 4;
                var24 /= 4;
            }

            this.colorCodes[var20] = (var22 & 0xFF) << 16 | (var23 & 0xFF) << 8 | var24 & 0xFF;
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
        if (this.field_1147 != this.field_1140) {
            GL11.glBindTexture(3553, this.field_1140);
            this.field_1147 = this.field_1140;
        }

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

    private void bindPageTexture(int var1) {
        String var3 = String.format("/font/glyph_%02X.png", var1);

        BufferedImage var2;
        try {
            var2 = ImageIO.read(TextureManager.class.getResourceAsStream(var3));
        } catch (IOException var5) {
            throw new RuntimeException(var5);
        }

        this.field_1145[var1] = this.field_1148.bind(var2);
        this.field_1147 = this.field_1145[var1];
    }

    private float drawLayerUnicode(char var1, boolean var2) {
        if (this.glyphWidths[var1] == 0) {
            return 0.0F;
        }

        int var3 = var1 / 256;
        if (this.field_1145[var3] == 0) {
            this.bindPageTexture(var3);
        }

        if (this.field_1147 != this.field_1145[var3]) {
            GL11.glBindTexture(3553, this.field_1145[var3]);
            this.field_1147 = this.field_1145[var3];
        }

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
        this.resetState();
        if (this.rightToLeft) {
            var1 = this.method_970(var1);
        }

        int var5 = this.method_957(var1, var2 + 1, var3 + 1, var4, true);
        return Math.max(var5, this.method_957(var1, var2, var3, var4, false));
    }

    public void method_4247(String var1, int var2, int var3, int var4) {
        this.resetState();
        if (this.rightToLeft) {
            var1 = this.method_970(var1);
        }

        this.method_957(var1, var2, var3, var4, false);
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
                int var9 = "0123456789abcdefklmnor".indexOf(var1.toLowerCase().charAt(var3 + 1));
                if (var9 < 16) {
                    this.obfuscated = false;
                    this.bold = false;
                    this.strikethrough = false;
                    this.underline = false;
                    this.italic = false;
                    if (var9 < 0 || var9 > 15) {
                        var9 = 15;
                    }

                    if (var2) {
                        var9 += 16;
                    }

                    int var11 = this.colorCodes[var9];
                    this.color = var11;
                    GL11.glColor4f((var11 >> 16) / 255.0F, (var11 >> 8 & 0xFF) / 255.0F, (var11 & 0xFF) / 255.0F, this.alpha);
                } else if (var9 == 16) {
                    this.obfuscated = true;
                } else if (var9 == 17) {
                    this.bold = true;
                } else if (var9 == 18) {
                    this.strikethrough = true;
                } else if (var9 == 19) {
                    this.underline = true;
                } else if (var9 == 20) {
                    this.italic = true;
                } else if (var9 == 21) {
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

                float var10 = this.method_952(var5, var4, this.italic);
                if (this.bold) {
                    this.x++;
                    this.method_952(var5, var4, this.italic);
                    this.x--;
                    var10++;
                }

                if (this.strikethrough) {
                    Tessellator var7 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var7.begin();
                    var7.vertex(this.x, this.y + this.fontHeight / 2, 0.0);
                    var7.vertex(this.x + var10, this.y + this.fontHeight / 2, 0.0);
                    var7.vertex(this.x + var10, this.y + this.fontHeight / 2 - 1.0F, 0.0);
                    var7.vertex(this.x, this.y + this.fontHeight / 2 - 1.0F, 0.0);
                    var7.end();
                    GL11.glEnable(3553);
                }

                if (this.underline) {
                    Tessellator var12 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var12.begin();
                    int var8 = this.underline ? -1 : 0;
                    var12.vertex(this.x + var8, this.y + this.fontHeight, 0.0);
                    var12.vertex(this.x + var10, this.y + this.fontHeight, 0.0);
                    var12.vertex(this.x + var10, this.y + this.fontHeight - 1.0F, 0.0);
                    var12.vertex(this.x + var8, this.y + this.fontHeight - 1.0F, 0.0);
                    var12.end();
                    GL11.glEnable(3553);
                }

                this.x += (int)var10;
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
        if (var1 != null) {
            this.field_1147 = 0;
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
        } else {
            return 0;
        }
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
        this.method_22522(var1, var2, var3, var4, var5);
    }

    private void method_22522(String var1, int var2, int var3, int var4, int var5) {
        this.color = var5;
        this.drawTrimmed(var1, var2, var3, var4, false);
    }

    private void drawTrimmed(String var1, int var2, int var3, int var4, boolean var5) {
        String[] var6 = var1.split("\n");
        if (var6.length > 1) {
            boolean var12 = false;

            for (String var16 : var6) {
                if (var12) {
                    var16 = "§" + var16;
                    var12 = false;
                }

                if (var16.endsWith("§")) {
                    var12 = true;
                    var16 = var16.substring(0, var16.length() - 1);
                }

                this.drawTrimmed(var16, var2, var3, var4, var5);
                var3 += this.getHeightSplit(var16, var4);
            }
        } else {
            String[] var7 = var1.split(" ");
            int var8 = 0;
            String var9 = "";

            while (var8 < var7.length) {
                String var10 = var7[var8];
                if (this.getStringWidth(var10) < var4) {
                    if (this.getStringWidth(var9 + " " + var10) >= var4) {
                        this.drawLayer(var9, var2, var3, var4, this.color, var5);
                        var3 += this.fontHeight;
                        var9 = var10;
                    } else {
                        if (var9.length() > 0) {
                            var9 = var9 + " ";
                        }

                        var9 = var9 + var10;
                    }
                } else {
                    if (var9.length() > 0) {
                        this.drawLayer(var9, var2, var3, var4, this.color, var5);
                        var3 += this.fontHeight;
                    }

                    do {
                        int var11 = 1;

                        while (this.getStringWidth(var10.substring(0, var11)) < var4) {
                            var11++;
                        }

                        this.drawLayer(var10.substring(0, var11 - 1), var2, var3, var4, this.color, var5);
                        var3 += this.fontHeight;
                        var10 = var10.substring(var11 - 1);
                    } while (this.getStringWidth(var10) >= var4);

                    var9 = var10;
                }

                var8++;
            }

            this.drawLayer(var9, var2, var3, var4, this.color, var5);
        }
    }

    public int getHeightSplit(String var1, int var2) {
        String[] var3 = var1.split("\n");
        if (var3.length > 1) {
            int var10 = 0;

            for (String var14 : var3) {
                var10 += this.getHeightSplit(var14, var2);
            }

            return var10;
        } else {
            String[] var4 = var1.split(" ");
            int var5 = 0;
            int var6 = 0;
            String var7 = "";

            while (var6 < var4.length) {
                String var8 = var4[var6];
                if (this.getStringWidth(var8) < var2) {
                    if (this.getStringWidth(var7 + " " + var8) >= var2) {
                        var5 += this.fontHeight;
                        var7 = var8;
                    } else {
                        if (var7.length() > 0) {
                            var7 = var7 + " ";
                        }

                        var7 = var7 + var8;
                    }
                } else {
                    if (var7.length() > 0) {
                        var5 += this.fontHeight;
                    }

                    do {
                        int var9 = 1;

                        while (this.getStringWidth(var8.substring(0, var9)) < var2) {
                            var9++;
                        }

                        var5 += this.fontHeight;
                        var8 = var8.substring(var9 - 1);
                    } while (this.getStringWidth(var8) >= var2);

                    var7 = var8;
                }

                var6++;
            }

            if (var7.length() > 0) {
                var5 += this.fontHeight;
            }

            return var5;
        }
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
        String var5 = getFormattingOnly(var4) + var1.substring(var3 + (var1.charAt(var3) == ' ' ? 1 : 0));
        return var4 + "\n" + this.wrapStringToWidth(var5, var2);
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
                        } else if (var9 == 'r' || var9 == 'R') {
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

