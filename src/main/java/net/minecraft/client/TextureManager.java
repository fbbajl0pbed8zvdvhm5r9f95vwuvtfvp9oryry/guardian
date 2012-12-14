package net.minecraft.client;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.client.texture.ITexturePack;
import net.minecraft.client.texture.PlayerSkinTexture;
import net.minecraft.client.texture.TexturePackManager;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.collection.IntObjectStorage;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextureManager {
    private HashMap textureCache = new HashMap();
    private HashMap field_1974 = new HashMap();
    private IntObjectStorage field_1975 = new IntObjectStorage();
    private IntBuffer field_1976 = GlAllocationUtils.allocateIntBuffer(1);
    private ByteBuffer field_1977 = GlAllocationUtils.allocateByteBuffer(16777216);
    private List field_1978 = new ArrayList();
    private Map playerSkins = new HashMap();
    private GameOptions options;
    public boolean clampImage = false;
    public boolean blurImage = false;
    private TexturePackManager packManager;
    private BufferedImage missingTexture = new BufferedImage(64, 64, 2);

    public TextureManager(TexturePackManager var1, GameOptions var2) {
        this.packManager = var1;
        this.options = var2;
        Graphics var3 = this.missingTexture.getGraphics();
        var3.setColor(Color.WHITE);
        var3.fillRect(0, 0, 64, 64);
        var3.setColor(Color.BLACK);
        var3.drawString("missingtex", 1, 10);
        var3.dispose();
    }

    public int[] getTexturePackResource(String var1) {
        ITexturePack var2 = this.packManager.getCurrentTexturePack();
        int[] var3 = (int[])this.field_1974.get(var1);
        if (var3 != null) {
            return var3;
        }

        try {
            I var4 = null;
            if (var1.startsWith("##")) {
                var4 = this.getImageIntPixels(this.method_1429(this.readBufferedImage(var2.openStream(var1.substring(2)))));
            } else if (var1.startsWith("%clamp%")) {
                this.clampImage = true;
                var4 = this.getImageIntPixels(this.readBufferedImage(var2.openStream(var1.substring(7))));
                this.clampImage = false;
            } else if (var1.startsWith("%blur%")) {
                this.blurImage = true;
                this.clampImage = true;
                var4 = this.getImageIntPixels(this.readBufferedImage(var2.openStream(var1.substring(6))));
                this.clampImage = false;
                this.blurImage = false;
            } else {
                InputStream var8 = var2.openStream(var1);
                if (var8 == null) {
                    var4 = this.getImageIntPixels(this.missingTexture);
                } else {
                    var4 = this.getImageIntPixels(this.readBufferedImage(var8));
                }
            }

            this.field_1974.put(var1, var4);
            return (int[])var4;
        } catch (IOException var6) {
            var6.printStackTrace();
            int[] var5 = this.getImageIntPixels(this.missingTexture);
            this.field_1974.put(var1, var5);
            return var5;
        }
    }

    private int[] getImageIntPixels(BufferedImage var1) {
        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        int[] var4 = new int[var2 * var3];
        var1.getRGB(0, 0, var2, var3, var4, 0, var2);
        return var4;
    }

    private int[] method_1419(BufferedImage var1, int[] var2) {
        int var3 = var1.getWidth();
        int var4 = var1.getHeight();
        var1.getRGB(0, 0, var3, var4, var2, 0, var3);
        return var2;
    }

    public int getTextureFromPath(String var1) {
        Integer var2 = (Integer)this.textureCache.get(var1);
        if (var2 != null) {
            return var2;
        }

        ITexturePack var6 = this.packManager.getCurrentTexturePack();

        try {
            ((Buffer)this.field_1976).clear();
            GlAllocationUtils.method_850(this.field_1976);
            int var3 = this.field_1976.get(0);
            if (var1.startsWith("##")) {
                this.method_1418(this.method_1429(this.readBufferedImage(var6.openStream(var1.substring(2)))), var3);
            } else if (var1.startsWith("%clamp%")) {
                this.clampImage = true;
                this.method_1418(this.readBufferedImage(var6.openStream(var1.substring(7))), var3);
                this.clampImage = false;
            } else if (var1.startsWith("%blur%")) {
                this.blurImage = true;
                this.method_1418(this.readBufferedImage(var6.openStream(var1.substring(6))), var3);
                this.blurImage = false;
            } else if (var1.startsWith("%blurclamp%")) {
                this.blurImage = true;
                this.clampImage = true;
                this.method_1418(this.readBufferedImage(var6.openStream(var1.substring(11))), var3);
                this.blurImage = false;
                this.clampImage = false;
            } else {
                InputStream var7 = var6.openStream(var1);
                if (var7 == null) {
                    this.method_1418(this.missingTexture, var3);
                } else {
                    this.method_1418(this.readBufferedImage(var7), var3);
                }
            }

            this.textureCache.put(var1, var3);
            return var3;
        } catch (Exception var5) {
            var5.printStackTrace();
            GlAllocationUtils.method_850(this.field_1976);
            int var4 = this.field_1976.get(0);
            this.method_1418(this.missingTexture, var4);
            this.textureCache.put(var1, var4);
            return var4;
        }
    }

    private BufferedImage method_1429(BufferedImage var1) {
        int var2 = var1.getWidth() / 16;
        BufferedImage var3 = new BufferedImage(16, var1.getHeight() * var2, 2);
        Graphics var4 = var3.getGraphics();

        for (int var5 = 0; var5 < var2; var5++) {
            var4.drawImage(var1, -var5 * 16, var5 * var1.getHeight(), null);
        }

        var4.dispose();
        return var3;
    }

    public int bind(BufferedImage var1) {
        ((Buffer)this.field_1976).clear();
        GlAllocationUtils.method_850(this.field_1976);
        int var2 = this.field_1976.get(0);
        this.method_1418(var1, var2);
        this.field_1975.set(var2, var1);
        return var2;
    }

    public void method_1418(BufferedImage var1, int var2) {
        GL11.glBindTexture(3553, var2);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        if (this.blurImage) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
        }

        if (this.clampImage) {
            GL11.glTexParameteri(3553, 10242, 10496);
            GL11.glTexParameteri(3553, 10243, 10496);
        } else {
            GL11.glTexParameteri(3553, 10242, 10497);
            GL11.glTexParameteri(3553, 10243, 10497);
        }

        int var3 = var1.getWidth();
        int var4 = var1.getHeight();
        int[] var5 = new int[var3 * var4];
        byte[] var6 = new byte[var3 * var4 * 4];
        var1.getRGB(0, 0, var3, var4, var5, 0, var3);

        for (int var7 = 0; var7 < var5.length; var7++) {
            int var8 = var5[var7] >> 24 & 0xFF;
            int var9 = var5[var7] >> 16 & 0xFF;
            int var10 = var5[var7] >> 8 & 0xFF;
            int var11 = var5[var7] & 0xFF;
            if (this.options != null && this.options.anaglyph3d) {
                int var12 = (var9 * 30 + var10 * 59 + var11 * 11) / 100;
                int var13 = (var9 * 30 + var10 * 70) / 100;
                int var14 = (var9 * 30 + var11 * 70) / 100;
                var9 = var12;
                var10 = var13;
                var11 = var14;
            }

            var6[var7 * 4 + 0] = (byte)var9;
            var6[var7 * 4 + 1] = (byte)var10;
            var6[var7 * 4 + 2] = (byte)var11;
            var6[var7 * 4 + 3] = (byte)var8;
        }

        ((Buffer)this.field_1977).clear();
        this.field_1977.put(var6);
        ((Buffer)this.field_1977).position(0).limit(var6.length);
        GL11.glTexImage2D(3553, 0, 6408, var3, var4, 0, 6408, 5121, this.field_1977);
    }

    public void method_1424(int[] var1, int var2, int var3, int var4) {
        GL11.glBindTexture(3553, var4);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        if (this.blurImage) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
        }

        if (this.clampImage) {
            GL11.glTexParameteri(3553, 10242, 10496);
            GL11.glTexParameteri(3553, 10243, 10496);
        } else {
            GL11.glTexParameteri(3553, 10242, 10497);
            GL11.glTexParameteri(3553, 10243, 10497);
        }

        byte[] var5 = new byte[var2 * var3 * 4];

        for (int var6 = 0; var6 < var1.length; var6++) {
            int var7 = var1[var6] >> 24 & 0xFF;
            int var8 = var1[var6] >> 16 & 0xFF;
            int var9 = var1[var6] >> 8 & 0xFF;
            int var10 = var1[var6] & 0xFF;
            if (this.options != null && this.options.anaglyph3d) {
                int var11 = (var8 * 30 + var9 * 59 + var10 * 11) / 100;
                int var12 = (var8 * 30 + var9 * 70) / 100;
                int var13 = (var8 * 30 + var10 * 70) / 100;
                var8 = var11;
                var9 = var12;
                var10 = var13;
            }

            var5[var6 * 4 + 0] = (byte)var8;
            var5[var6 * 4 + 1] = (byte)var9;
            var5[var6 * 4 + 2] = (byte)var10;
            var5[var6 * 4 + 3] = (byte)var7;
        }

        ((Buffer)this.field_1977).clear();
        this.field_1977.put(var5);
        ((Buffer)this.field_1977).position(0).limit(var5.length);
        GL11.glTexSubImage2D(3553, 0, 0, 0, var2, var3, 6408, 5121, this.field_1977);
    }

    public void method_1415(int var1) {
        this.field_1975.remove(var1);
        ((Buffer)this.field_1976).clear();
        this.field_1976.put(var1);
        ((Buffer)this.field_1976).flip();
        GL11.glDeleteTextures(this.field_1976);
    }

    public int method_1423(String var1, String var2) {
        PlayerSkinTexture var3 = (PlayerSkinTexture)this.playerSkins.get(var1);
        if (var3 != null && var3.field_1869 != null && !var3.field_1872) {
            if (var3.field_1871 < 0) {
                var3.field_1871 = this.bind(var3.field_1869);
            } else {
                this.method_1418(var3.field_1869, var3.field_1871);
            }

            var3.field_1872 = true;
        }

        if (var3 != null && var3.field_1871 >= 0) {
            return var3.field_1871;
        } else {
            return var2 == null ? -1 : this.getTextureFromPath(var2);
        }
    }

    public boolean method_4310(String var1) {
        return this.playerSkins.containsKey(var1);
    }

    public PlayerSkinTexture addPlayerSkin(String var1, BufferedImageSkinProvider var2) {
        PlayerSkinTexture var3 = (PlayerSkinTexture)this.playerSkins.get(var1);
        if (var3 == null) {
            this.playerSkins.put(var1, new PlayerSkinTexture(var1, var2));
        } else {
            var3.field_1870++;
        }

        return var3;
    }

    public void removePlayerSkin(String var1) {
        PlayerSkinTexture var2 = (PlayerSkinTexture)this.playerSkins.get(var1);
        if (var2 != null) {
            var2.field_1870--;
            if (var2.field_1870 == 0) {
                if (var2.field_1871 >= 0) {
                    this.method_1415(var2.field_1871);
                }

                this.playerSkins.remove(var1);
            }
        }
    }

    public void method_1416(Sprite var1) {
        this.field_1978.add(var1);
        var1.method_1613();
    }

    public void method_1414() {
        int var1 = -1;

        for (int var2 = 0; var2 < this.field_1978.size(); var2++) {
            Sprite var3 = (Sprite)this.field_1978.get(var2);
            var3.field_2154 = this.options.anaglyph3d;
            var3.method_1613();
            var1 = this.method_4309(var3, var1);
        }
    }

    public int method_4309(Sprite var1, int var2) {
        ((Buffer)this.field_1977).clear();
        this.field_1977.put(var1.field_2152);
        ((Buffer)this.field_1977).position(0).limit(var1.field_2152.length);
        if (var1.field_2153 != var2) {
            var1.bind(this);
            var2 = var1.field_2153;
        }

        for (int var3 = 0; var3 < var1.field_2156; var3++) {
            for (int var4 = 0; var4 < var1.field_2156; var4++) {
                GL11.glTexSubImage2D(3553, 0, var1.field_2153 % 16 * 16 + var3 * 16, var1.field_2153 / 16 * 16 + var4 * 16, 16, 16, 6408, 5121, this.field_1977);
            }
        }

        return var2;
    }

    public void updateAnaglyph3D() {
        ITexturePack var1 = this.packManager.getCurrentTexturePack();

        for (int var3 : this.field_1975.method_2309()) {
            BufferedImage var4 = (BufferedImage)this.field_1975.get(var3);
            this.method_1418(var4, var3);
        }

        for (PlayerSkinTexture var11 : this.playerSkins.values()) {
            var11.field_1872 = false;
        }

        for (String var12 : this.textureCache.keySet()) {
            try {
                BufferedImage var14;
                if (var12.startsWith("##")) {
                    var14 = this.method_1429(this.readBufferedImage(var1.openStream(var12.substring(2))));
                } else if (var12.startsWith("%clamp%")) {
                    this.clampImage = true;
                    var14 = this.readBufferedImage(var1.openStream(var12.substring(7)));
                } else if (var12.startsWith("%blur%")) {
                    this.blurImage = true;
                    var14 = this.readBufferedImage(var1.openStream(var12.substring(6)));
                } else if (var12.startsWith("%blurclamp%")) {
                    this.blurImage = true;
                    this.clampImage = true;
                    var14 = this.readBufferedImage(var1.openStream(var12.substring(11)));
                } else {
                    var14 = this.readBufferedImage(var1.openStream(var12));
                }

                int var5 = (Integer)this.textureCache.get(var12);
                this.method_1418(var14, var5);
                this.blurImage = false;
                this.clampImage = false;
            } catch (IOException var7) {
                var7.printStackTrace();
            }
        }

        for (String var13 : this.field_1974.keySet()) {
            try {
                BufferedImage var15;
                if (var13.startsWith("##")) {
                    var15 = this.method_1429(this.readBufferedImage(var1.openStream(var13.substring(2))));
                } else if (var13.startsWith("%clamp%")) {
                    this.clampImage = true;
                    var15 = this.readBufferedImage(var1.openStream(var13.substring(7)));
                } else if (var13.startsWith("%blur%")) {
                    this.blurImage = true;
                    var15 = this.readBufferedImage(var1.openStream(var13.substring(6)));
                } else {
                    var15 = this.readBufferedImage(var1.openStream(var13));
                }

                this.method_1419(var15, (int[])this.field_1974.get(var13));
                this.blurImage = false;
                this.clampImage = false;
            } catch (IOException var6) {
                var6.printStackTrace();
            }
        }
    }

    private BufferedImage readBufferedImage(InputStream var1) {
        BufferedImage var2 = ImageIO.read(var1);
        var1.close();
        return var2;
    }

    public void bindTexture(int var1) {
        if (var1 >= 0) {
            GL11.glBindTexture(3553, var1);
        }
    }
}

