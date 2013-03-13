package net.minecraft.client;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.BufferedImageSkinProvider;
import net.minecraft.client.texture.ITexturePack;
import net.minecraft.client.texture.PlayerSkinTexture;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TexturePackManager;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.collection.IntObjectStorage;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextureManager {
    private HashMap textureCache = new HashMap();
    private HashMap field_1974 = new HashMap();
    private IntObjectStorage field_1975 = new IntObjectStorage();
    private IntBuffer field_5942 = GlAllocationUtils.allocateIntBuffer(4194304);
    private Map playerSkins = new HashMap();
    private GameOptions options;
    private TexturePackManager packManager;
    private BufferedImage missingTexture = new BufferedImage(64, 64, 2);
    private final SpriteAtlasTexture field_5943;
    private final SpriteAtlasTexture field_5944;
    private int field_5945;

    public TextureManager(TexturePackManager var1, GameOptions var2) {
        this.packManager = var1;
        this.options = var2;
        Graphics var3 = this.missingTexture.getGraphics();
        var3.setColor(Color.WHITE);
        var3.fillRect(0, 0, 64, 64);
        var3.setColor(Color.BLACK);
        int var4 = 10;
        int var5 = 0;

        while (var4 < 64) {
            String var6 = var5++ % 2 == 0 ? "missing" : "texture";
            var3.drawString(var6, 1, var4);
            var4 += var3.getFont().getSize();
            if (var5 % 2 == 0) {
                var4 += 5;
            }
        }

        var3.dispose();
        this.field_5943 = new SpriteAtlasTexture(0, "terrain", "textures/blocks/", this.missingTexture);
        this.field_5944 = new SpriteAtlasTexture(1, "items", "textures/items/", this.missingTexture);
    }

    public int[] getTexturePackResource(String var1) {
        ITexturePack var2 = this.packManager.getCurrentTexturePack();
        int[] var3 = (int[])this.field_1974.get(var1);
        if (var3 != null) {
            return var3;
        }

        try {
            InputStream var7 = var2.openStream(var1);
            int[] var4;
            if (var7 == null) {
                var4 = this.getImageIntPixels(this.missingTexture);
            } else {
                var4 = this.getImageIntPixels(this.readBufferedImage(var7));
            }

            this.field_1974.put(var1, var4);
            return var4;
        } catch (IOException var6) {
            var6.printStackTrace();
            int[] var5 = this.getImageIntPixels(this.missingTexture);
            this.field_1974.put(var1, var5);
            return var5;
        }
    }

    private int[] getImageIntPixels(BufferedImage var1) {
        return this.method_1419(var1, new int[var1.getWidth() * var1.getHeight()]);
    }

    private int[] method_1419(BufferedImage var1, int[] var2) {
        int var3 = var1.getWidth();
        int var4 = var1.getHeight();
        var1.getRGB(0, 0, var3, var4, var2, 0, var3);
        return var2;
    }

    public void method_5146(String var1) {
        this.bindTexture(this.getTextureFromPath(var1));
    }

    private void bindTexture(int var1) {
        if (var1 != this.field_5945) {
            GL11.glBindTexture(3553, var1);
            this.field_5945 = var1;
        }
    }

    public void method_5142() {
        this.field_5945 = -1;
    }

    private int getTextureFromPath(String var1) {
        if (var1.equals("/terrain.png")) {
            this.field_5943.method_5239().method_5205(0);
            return this.field_5943.method_5239().method_5212();
        }

        if (var1.equals("/gui/items.png")) {
            this.field_5944.method_5239().method_5205(0);
            return this.field_5944.method_5239().method_5212();
        }

        Integer var2 = (Integer)this.textureCache.get(var1);
        if (var2 != null) {
            return var2;
        }

        String var8 = var1;

        try {
            int var3 = GlAllocationUtils.method_4929();
            boolean var9 = var1.startsWith("%blur%");
            if (var9) {
                var1 = var1.substring(6);
            }

            boolean var5 = var1.startsWith("%clamp%");
            if (var5) {
                var1 = var1.substring(7);
            }

            InputStream var6 = this.packManager.getCurrentTexturePack().openStream(var1);
            if (var6 == null) {
                this.method_5143(this.missingTexture, var3, var9, var5);
            } else {
                this.method_5143(this.readBufferedImage(var6), var3, var9, var5);
            }

            this.textureCache.put(var8, var3);
            return var3;
        } catch (Exception var7) {
            var7.printStackTrace();
            int var4 = GlAllocationUtils.method_4929();
            this.method_1418(this.missingTexture, var4);
            this.textureCache.put(var1, var4);
            return var4;
        }
    }

    public int bind(BufferedImage var1) {
        int var2 = GlAllocationUtils.method_4929();
        this.method_1418(var1, var2);
        this.field_1975.set(var2, var1);
        return var2;
    }

    public void method_1418(BufferedImage var1, int var2) {
        this.method_5143(var1, var2, false, false);
    }

    public void method_5143(BufferedImage var1, int var2, boolean var3, boolean var4) {
        this.bindTexture(var2);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        if (var3) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
        }

        if (var4) {
            GL11.glTexParameteri(3553, 10242, 10496);
            GL11.glTexParameteri(3553, 10243, 10496);
        } else {
            GL11.glTexParameteri(3553, 10242, 10497);
            GL11.glTexParameteri(3553, 10243, 10497);
        }

        int var5 = var1.getWidth();
        int var6 = var1.getHeight();
        int[] var7 = new int[var5 * var6];
        var1.getRGB(0, 0, var5, var6, var7, 0, var5);
        if (this.options != null && this.options.anaglyph3d) {
            var7 = this.method_5144(var7);
        }

        ((Buffer)this.field_5942).clear();
        this.field_5942.put(var7);
        ((Buffer)this.field_5942).position(0).limit(var7.length);
        GL11.glTexImage2D(3553, 0, 6408, var5, var6, 0, 32993, 33639, this.field_5942);
    }

    private int[] method_5144(int[] var1) {
        int[] var2 = new int[var1.length];

        for (int var3 = 0; var3 < var1.length; var3++) {
            int var4 = var1[var3] >> 24 & 0xFF;
            int var5 = var1[var3] >> 16 & 0xFF;
            int var6 = var1[var3] >> 8 & 0xFF;
            int var7 = var1[var3] & 0xFF;
            int var8 = (var5 * 30 + var6 * 59 + var7 * 11) / 100;
            int var9 = (var5 * 30 + var6 * 70) / 100;
            int var10 = (var5 * 30 + var7 * 70) / 100;
            var2[var3] = var4 << 24 | var8 << 16 | var9 << 8 | var10;
        }

        return var2;
    }

    public void method_1424(int[] var1, int var2, int var3, int var4) {
        this.bindTexture(var4);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        if (this.options != null && this.options.anaglyph3d) {
            var1 = this.method_5144(var1);
        }

        ((Buffer)this.field_5942).clear();
        this.field_5942.put(var1);
        ((Buffer)this.field_5942).position(0).limit(var1.length);
        GL11.glTexSubImage2D(3553, 0, 0, 0, var2, var3, 32993, 33639, this.field_5942);
    }

    public void method_1415(int var1) {
        this.field_1975.remove(var1);
        GL11.glDeleteTextures(var1);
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

    public void method_1414() {
        this.field_5943.update();
        this.field_5944.update();
    }

    public void updateAnaglyph3D() {
        ITexturePack var1 = this.packManager.getCurrentTexturePack();
        this.method_5147();

        for (int var3 : this.field_1975.method_2309()) {
            BufferedImage var4 = (BufferedImage)this.field_1975.get(var3);
            this.method_1418(var4, var3);
        }

        for (PlayerSkinTexture var13 : this.playerSkins.values()) {
            var13.field_1872 = false;
        }

        for (String var14 : this.textureCache.keySet()) {
            try {
                int var16 = (Integer)this.textureCache.get(var14);
                boolean var6 = var14.startsWith("%blur%");
                if (var6) {
                    var14 = var14.substring(6);
                }

                boolean var7 = var14.startsWith("%clamp%");
                if (var7) {
                    var14 = var14.substring(7);
                }

                BufferedImage var5 = this.readBufferedImage(var1.openStream(var14));
                this.method_5143(var5, var16, var6, var7);
            } catch (IOException var9) {
                var9.printStackTrace();
            }
        }

        for (String var15 : this.field_1974.keySet()) {
            try {
                BufferedImage var17 = this.readBufferedImage(var1.openStream(var15));
                this.method_1419(var17, (int[])this.field_1974.get(var15));
            } catch (IOException var8) {
                var8.printStackTrace();
            }
        }

        Minecraft.getMinecraft().textRenderer.method_4940();
        Minecraft.getMinecraft().shadowTextRenderer.method_4940();
    }

    private BufferedImage readBufferedImage(InputStream var1) {
        BufferedImage var2 = ImageIO.read(var1);
        var1.close();
        return var2;
    }

    public void method_5147() {
        this.field_5943.method_5237();
        this.field_5944.method_5237();
    }

    public Texture method_5145(int var1) {
        switch (var1) {
            case 0:
                return this.field_5943.method_5240();
            case 1:
            default:
                return this.field_5944.method_5240();
        }
    }
}

