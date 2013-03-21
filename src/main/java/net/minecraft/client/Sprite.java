package net.minecraft.client;

import com.mojang.blaze3d.platform.GLX;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@Environment(EnvType.CLIENT)
public class Sprite {
    private int field_5987;
    private int field_5988;
    private int field_5989;
    private final int field_5990;
    private final int field_5991;
    private final int field_5992;
    private final int field_5993;
    private final int field_5994;
    private final int field_5995;
    private final int field_5996;
    private final int field_5997;
    private final boolean field_5998;
    private final String field_5999;
    private AnimationFrameResourceMetadata field_6000;
    private boolean field_6001;
    private boolean field_6002;
    private boolean field_6003;
    private ByteBuffer field_6004;

    private Sprite(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
        this.field_5999 = var1;
        this.field_5989 = var2;
        this.field_5990 = var3;
        this.field_5991 = var4;
        this.field_5992 = var5;
        this.field_5993 = var7;
        this.field_5995 = var8;
        this.field_5996 = var9;
        this.field_5997 = var6;
        this.field_6000 = new AnimationFrameResourceMetadata(0, 0, var3, var4);
        if (var4 == 1 && var5 == 1) {
            this.field_5994 = 3552;
        } else if (var5 == 1) {
            this.field_5994 = 3553;
        } else {
            this.field_5994 = 32879;
        }

        this.field_5998 = var8 != 9728 && var8 != 9729 || var9 != 9728 && var9 != 9729;
        if (var2 != 2) {
            this.field_5987 = GL11.glGenTextures();
            GL11.glBindTexture(this.field_5994, this.field_5987);
            GL11.glTexParameteri(this.field_5994, 10241, var8);
            GL11.glTexParameteri(this.field_5994, 10240, var9);
            GL11.glTexParameteri(this.field_5994, 10242, var6);
            GL11.glTexParameteri(this.field_5994, 10243, var6);
        } else {
            this.field_5987 = -1;
        }

        this.field_5988 = net.minecraft.client.texture.TextureManager.method_5232().method_5234();
    }

    public Sprite(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, BufferedImage var9) {
        this(var1, var2, var3, var4, 1, var5, var6, var7, var8, var9);
    }

    public Sprite(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, BufferedImage var10) {
        this(var1, var2, var3, var4, var5, var6, var7, var8, var9);
        if (var10 == null) {
            if (var3 != -1 && var4 != -1) {
                byte[] var11 = new byte[var3 * var4 * var5 * 4];

                for (int var12 = 0; var12 < var11.length; var12++) {
                    var11[var12] = 0;
                }

                this.field_6004 = ByteBuffer.allocateDirect(var11.length);
                ((Buffer)this.field_6004).clear();
                this.field_6004.put(var11);
                ((Buffer)this.field_6004).position(0).limit(var11.length);
                if (this.field_6002) {
                    this.method_5216();
                } else {
                    this.field_6003 = false;
                }
            } else {
                this.field_6001 = false;
            }
        } else {
            this.field_6001 = true;
            this.method_5208(var10);
            if (var2 != 2) {
                this.method_5216();
                this.field_6002 = false;
            }
        }
    }

    public final AnimationFrameResourceMetadata method_5204() {
        return this.field_6000;
    }

    public void method_5207(AnimationFrameResourceMetadata var1, int var2) {
        if (this.field_5994 != 32879) {
            AnimationFrameResourceMetadata var3 = new AnimationFrameResourceMetadata(0, 0, this.field_5990, this.field_5991);
            var3.method_5138(var1);
            ((Buffer)this.field_6004).position(0);

            for (int var4 = var3.method_5139(); var4 < var3.method_5139() + var3.getTime(); var4++) {
                int var5 = var4 * this.field_5990 * 4;

                for (int var6 = var3.getIndex(); var6 < var3.getIndex() + var3.method_5140(); var6++) {
                    this.field_6004.put(var5 + var6 * 4 + 0, (byte)(var2 >> 24 & 0xFF));
                    this.field_6004.put(var5 + var6 * 4 + 1, (byte)(var2 >> 16 & 0xFF));
                    this.field_6004.put(var5 + var6 * 4 + 2, (byte)(var2 >> 8 & 0xFF));
                    this.field_6004.put(var5 + var6 * 4 + 3, (byte)(var2 >> 0 & 0xFF));
                }
            }

            if (this.field_6002) {
                this.method_5216();
            } else {
                this.field_6003 = false;
            }
        }
    }

    public void method_5211(String var1) {
        BufferedImage var2 = new BufferedImage(this.field_5990, this.field_5991, 2);
        ByteBuffer var3 = this.method_5217();
        byte[] var4 = new byte[this.field_5990 * this.field_5991 * 4];
        ((Buffer)var3).position(0);
        var3.get(var4);

        for (int var5 = 0; var5 < this.field_5990; var5++) {
            for (int var6 = 0; var6 < this.field_5991; var6++) {
                int var7 = var6 * this.field_5990 * 4 + var5 * 4;
                int var8 = 0;
                var8 |= (var4[var7 + 2] & 255) << 0;
                var8 |= (var4[var7 + 1] & 255) << 8;
                var8 |= (var4[var7 + 0] & 255) << 16;
                var8 |= (var4[var7 + 3] & 255) << 24;
                var2.setRGB(var5, var6, var8);
            }
        }

        ((Buffer)this.field_6004).position(this.field_5990 * this.field_5991 * 4);

        try {
            ImageIO.write(var2, "png", new File(Minecraft.getGameFolder(), var1));
        } catch (IOException var9) {
            var9.printStackTrace();
        }
    }

    public void method_5206(int var1, int var2, Sprite var3, boolean var4) {
        if (this.field_5994 != 32879) {
            ByteBuffer var5 = var3.method_5217();
            ((Buffer)this.field_6004).position(0);
            ((Buffer)var5).position(0);

            for (int var6 = 0; var6 < var3.method_5214(); var6++) {
                int var7 = var2 + var6;
                int var8 = var6 * var3.method_5213() * 4;
                int var9 = var7 * this.field_5990 * 4;
                if (var4) {
                    var7 = var2 + (var3.method_5214() - var6);
                }

                for (int var10 = 0; var10 < var3.method_5213(); var10++) {
                    int var11 = var9 + (var10 + var1) * 4;
                    int var12 = var8 + var10 * 4;
                    if (var4) {
                        var11 = var1 + var10 * this.field_5990 * 4 + var7 * 4;
                    }

                    this.field_6004.put(var11 + 0, var5.get(var12 + 0));
                    this.field_6004.put(var11 + 1, var5.get(var12 + 1));
                    this.field_6004.put(var11 + 2, var5.get(var12 + 2));
                    this.field_6004.put(var11 + 3, var5.get(var12 + 3));
                }
            }

            ((Buffer)this.field_6004).position(this.field_5990 * this.field_5991 * 4);
            if (this.field_6002) {
                this.method_5216();
            } else {
                this.field_6003 = false;
            }
        }
    }

    public void method_5208(BufferedImage var1) {
        if (this.field_5994 != 32879) {
            int var2 = var1.getWidth();
            int var3 = var1.getHeight();
            if (var2 <= this.field_5990 && var3 <= this.field_5991) {
                int[] var4 = new int[]{3, 0, 1, 2};
                int[] var5 = new int[]{3, 2, 1, 0};
                int[] var6 = this.field_5993 == 32993 ? var5 : var4;
                int[] var7 = new int[this.field_5990 * this.field_5991];
                int var8 = var1.getTransparency();
                var1.getRGB(0, 0, this.field_5990, this.field_5991, var7, 0, var2);
                byte[] var9 = new byte[this.field_5990 * this.field_5991 * 4];

                for (int var10 = 0; var10 < this.field_5991; var10++) {
                    for (int var11 = 0; var11 < this.field_5990; var11++) {
                        int var12 = var10 * this.field_5990 + var11;
                        int var13 = var12 * 4;
                        var9[var13 + var6[0]] = (byte)(var7[var12] >> 24 & 0xFF);
                        var9[var13 + var6[1]] = (byte)(var7[var12] >> 16 & 0xFF);
                        var9[var13 + var6[2]] = (byte)(var7[var12] >> 8 & 0xFF);
                        var9[var13 + var6[3]] = (byte)(var7[var12] >> 0 & 0xFF);
                    }
                }

                this.field_6004 = ByteBuffer.allocateDirect(var9.length);
                ((Buffer)this.field_6004).clear();
                this.field_6004.put(var9);
                ((Buffer)this.field_6004).limit(var9.length);
                if (this.field_6002) {
                    this.method_5216();
                } else {
                    this.field_6003 = false;
                }
            } else {
                Minecraft.getMinecraft()
                    .getLogManager()
                    .warn(
                        "transferFromImage called with a BufferedImage with dimensions ("
                            + var2
                            + ", "
                            + var3
                            + ") larger than the Texture dimensions ("
                            + this.field_5990
                            + ", "
                            + this.field_5991
                            + "). Ignoring."
                    );
            }
        }
    }

    public int method_5209() {
        return this.field_5988;
    }

    public int method_5212() {
        return this.field_5987;
    }

    public int method_5213() {
        return this.field_5990;
    }

    public int method_5214() {
        return this.field_5991;
    }

    public String method_5215() {
        return this.field_5999;
    }

    public void method_5205(int var1) {
        if (this.field_5992 == 1) {
            GL11.glEnable(3553);
        } else {
            GL11.glEnable(32879);
        }

        GLX.gl13ActiveTexture(GLX.textureUnit + var1);
        GL11.glBindTexture(this.field_5994, this.field_5987);
        if (!this.field_6003) {
            this.method_5216();
        }
    }

    public void method_5216() {
        ((Buffer)this.field_6004).flip();
        if (this.field_5991 != 1 && this.field_5992 != 1) {
            GL12.glTexImage3D(this.field_5994, 0, this.field_5993, this.field_5990, this.field_5991, this.field_5992, 0, this.field_5993, 5121, this.field_6004);
        } else if (this.field_5991 != 1) {
            GL11.glTexImage2D(this.field_5994, 0, this.field_5993, this.field_5990, this.field_5991, 0, this.field_5993, 5121, this.field_6004);
        } else {
            GL11.glTexImage1D(this.field_5994, 0, this.field_5993, this.field_5990, 0, this.field_5993, 5121, this.field_6004);
        }

        this.field_6003 = true;
    }

    public ByteBuffer method_5217() {
        return this.field_6004;
    }
}

