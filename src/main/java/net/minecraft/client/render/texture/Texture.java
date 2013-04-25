package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GLX;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

@Environment(EnvType.CLIENT)
public class Texture {
    private int glId;
    private int id;
    private int type;
    private final int width;
    private final int height;
    private final int glWrapMode;
    private final int glTexFormat;
    private final int glTarget;
    private final int glMinFilter;
    private final int glMagFilter;
    private final int glPixelFormat;
    private final boolean filter;
    private final String path;
    private TextureCoordinates coordinates;
    private boolean isFromImage;
    private boolean reload;
    private boolean uploaded;
    private ByteBuffer pixels;

    private Texture(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9) {
        this.path = var1;
        this.type = var2;
        this.width = var3;
        this.height = var4;
        this.glWrapMode = var5;
        this.glTexFormat = var7;
        this.glMinFilter = var8;
        this.glMagFilter = var9;
        this.glPixelFormat = var6;
        this.coordinates = new TextureCoordinates(0, 0, var3, var4);
        if (var4 == 1 && var5 == 1) {
            this.glTarget = 3552;
        } else if (var5 == 1) {
            this.glTarget = 3553;
        } else {
            this.glTarget = 32879;
        }

        this.filter = var8 != 9728 && var8 != 9729 || var9 != 9728 && var9 != 9729;
        if (var2 != 2) {
            this.glId = GL11.glGenTextures();
            GL11.glBindTexture(this.glTarget, this.glId);
            GL11.glTexParameteri(this.glTarget, 10241, var8);
            GL11.glTexParameteri(this.glTarget, 10240, var9);
            GL11.glTexParameteri(this.glTarget, 10242, var6);
            GL11.glTexParameteri(this.glTarget, 10243, var6);
        } else {
            this.glId = -1;
        }

        this.id = TextureRegistry.getInstance().nextId();
    }

    public Texture(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, BufferedImage var9) {
        this(var1, var2, var3, var4, 1, var5, var6, var7, var8, var9);
    }

    public Texture(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, BufferedImage var10) {
        this(var1, var2, var3, var4, var5, var6, var7, var8, var9);
        if (var10 == null) {
            if (var3 != -1 && var4 != -1) {
                byte[] var11 = new byte[var3 * var4 * var5 * 4];

                for (int var12 = 0; var12 < var11.length; var12++) {
                    var11[var12] = 0;
                }

                this.pixels = ByteBuffer.allocateDirect(var11.length);
                ((Buffer)this.pixels).clear();
                this.pixels.put(var11);
                ((Buffer)this.pixels).position(0).limit(var11.length);
                if (this.reload) {
                    this.upload();
                } else {
                    this.uploaded = false;
                }
            } else {
                this.isFromImage = false;
            }
        } else {
            this.isFromImage = true;
            this.transferFromImage(var10);
            if (var2 != 2) {
                this.upload();
                this.reload = false;
            }
        }
    }

    public final TextureCoordinates getCoordinates() {
        return this.coordinates;
    }

    public void move(TextureCoordinates var1, int var2) {
        if (this.glTarget != 32879) {
            TextureCoordinates var3 = new TextureCoordinates(0, 0, this.width, this.height);
            var3.move(var1);
            ((Buffer)this.pixels).position(0);

            for (int var4 = var3.getY(); var4 < var3.getY() + var3.getHeight(); var4++) {
                int var5 = var4 * this.width * 4;

                for (int var6 = var3.getX(); var6 < var3.getX() + var3.getWidth(); var6++) {
                    this.pixels.put(var5 + var6 * 4 + 0, (byte)(var2 >> 24 & 0xFF));
                    this.pixels.put(var5 + var6 * 4 + 1, (byte)(var2 >> 16 & 0xFF));
                    this.pixels.put(var5 + var6 * 4 + 2, (byte)(var2 >> 8 & 0xFF));
                    this.pixels.put(var5 + var6 * 4 + 3, (byte)(var2 >> 0 & 0xFF));
                }
            }

            if (this.reload) {
                this.upload();
            } else {
                this.uploaded = false;
            }
        }
    }

    public void write(File var1) {
        BufferedImage var2 = new BufferedImage(this.width, this.height, 2);
        ByteBuffer var3 = this.getPixels();
        byte[] var4 = new byte[this.width * this.height * 4];
        ((Buffer)var3).position(0);
        var3.get(var4);

        for (int var5 = 0; var5 < this.width; var5++) {
            for (int var6 = 0; var6 < this.height; var6++) {
                int var7 = var6 * this.width * 4 + var5 * 4;
                int var8 = 0;
                var8 |= (var4[var7 + 2] & 255) << 0;
                var8 |= (var4[var7 + 1] & 255) << 8;
                var8 |= (var4[var7 + 0] & 255) << 16;
                var8 |= (var4[var7 + 3] & 255) << 24;
                var2.setRGB(var5, var6, var8);
            }
        }

        ((Buffer)this.pixels).position(this.width * this.height * 4);

        try {
            ImageIO.write(var2, "png", var1);
        } catch (IOException var9) {
            var9.printStackTrace();
        }
    }

    public void transferFromTexture(int var1, int var2, Texture var3, boolean var4) {
        if (this.glTarget != 32879) {
            ByteBuffer var5 = var3.getPixels();
            ((Buffer)this.pixels).position(0);
            ((Buffer)var5).position(0);

            for (int var6 = 0; var6 < var3.getHeight(); var6++) {
                int var7 = var2 + var6;
                int var8 = var6 * var3.getWidth() * 4;
                int var9 = var7 * this.width * 4;
                if (var4) {
                    var7 = var1 + (var3.getHeight() - var6 - 1);
                }

                for (int var10 = 0; var10 < var3.getWidth(); var10++) {
                    int var11 = var9 + (var10 + var1) * 4;
                    int var12 = var8 + var10 * 4;
                    if (var4) {
                        var11 = (var2 + var10) * this.width * 4 + var7 * 4;
                    }

                    this.pixels.put(var11 + 0, var5.get(var12 + 0));
                    this.pixels.put(var11 + 1, var5.get(var12 + 1));
                    this.pixels.put(var11 + 2, var5.get(var12 + 2));
                    this.pixels.put(var11 + 3, var5.get(var12 + 3));
                }
            }

            ((Buffer)this.pixels).position(this.width * this.height * 4);
            if (this.reload) {
                this.upload();
            } else {
                this.uploaded = false;
            }
        }
    }

    public void m_26955160(int var1, int var2, Texture var3) {
        GL11.glBindTexture(this.glTarget, this.glId);
        GL11.glTexSubImage2D(
            this.glTarget, 0, var1, var2, var3.getWidth(), var3.getHeight(), this.glTexFormat, 5121, (ByteBuffer)((Buffer)var3.getPixels()).position(0)
        );
        this.uploaded = true;
    }

    public void transferFromImage(BufferedImage var1) {
        if (this.glTarget != 32879) {
            int var2 = var1.getWidth();
            int var3 = var1.getHeight();
            if (var2 <= this.width && var3 <= this.height) {
                int[] var4 = new int[]{3, 0, 1, 2};
                int[] var5 = new int[]{3, 2, 1, 0};
                int[] var6 = this.glTexFormat == 32993 ? var5 : var4;
                int[] var7 = new int[this.width * this.height];
                int var8 = var1.getTransparency();
                var1.getRGB(0, 0, this.width, this.height, var7, 0, var2);
                byte[] var9 = new byte[this.width * this.height * 4];

                for (int var10 = 0; var10 < this.height; var10++) {
                    for (int var11 = 0; var11 < this.width; var11++) {
                        int var12 = var10 * this.width + var11;
                        int var13 = var12 * 4;
                        var9[var13 + var6[0]] = (byte)(var7[var12] >> 24 & 0xFF);
                        var9[var13 + var6[1]] = (byte)(var7[var12] >> 16 & 0xFF);
                        var9[var13 + var6[2]] = (byte)(var7[var12] >> 8 & 0xFF);
                        var9[var13 + var6[3]] = (byte)(var7[var12] >> 0 & 0xFF);
                    }
                }

                this.pixels = ByteBuffer.allocateDirect(var9.length);
                ((Buffer)this.pixels).clear();
                this.pixels.put(var9);
                ((Buffer)this.pixels).limit(var9.length);
                if (this.reload) {
                    this.upload();
                } else {
                    this.uploaded = false;
                }
            } else {
                Minecraft.getInstance()
                    .getLogger()
                    .warning(
                        "transferFromImage called with a BufferedImage with dimensions ("
                            + var2
                            + ", "
                            + var3
                            + ") larger than the Texture dimensions ("
                            + this.width
                            + ", "
                            + this.height
                            + "). Ignoring."
                    );
            }
        }
    }

    public int getId() {
        return this.id;
    }

    public int getGlId() {
        return this.glId;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public String getPath() {
        return this.path;
    }

    public void load(int var1) {
        if (this.glWrapMode == 1) {
            GL11.glEnable(3553);
        } else {
            GL11.glEnable(32879);
        }

        GLX.activeTexture(GLX.GL_TEXTURE0 + var1);
        GL11.glBindTexture(this.glTarget, this.glId);
        if (!this.uploaded) {
            this.upload();
        }
    }

    public void upload() {
        ((Buffer)this.pixels).flip();
        if (this.height != 1 && this.glWrapMode != 1) {
            GL12.glTexImage3D(this.glTarget, 0, this.glTexFormat, this.width, this.height, this.glWrapMode, 0, this.glTexFormat, 5121, this.pixels);
        } else if (this.height != 1) {
            GL11.glTexImage2D(this.glTarget, 0, this.glTexFormat, this.width, this.height, 0, this.glTexFormat, 5121, this.pixels);
        } else {
            GL11.glTexImage1D(this.glTarget, 0, this.glTexFormat, this.width, 0, this.glTexFormat, 5121, this.pixels);
        }

        this.uploaded = true;
    }

    public ByteBuffer getPixels() {
        return this.pixels;
    }
}

