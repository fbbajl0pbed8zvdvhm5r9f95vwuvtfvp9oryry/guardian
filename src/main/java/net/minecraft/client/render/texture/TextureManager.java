package net.minecraft.client.render.texture;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.resource.pack.TexturePack;
import net.minecraft.client.resource.pack.TexturePacks;
import net.minecraft.util.Int2ObjectHashMap;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextureManager {
    private HashMap textureIds = new HashMap();
    private HashMap colors = new HashMap();
    private Int2ObjectHashMap textureImages = new Int2ObjectHashMap();
    private IntBuffer idBuffer = MemoryTracker.createIntBuffer(1);
    private ByteBuffer imageBuffer = MemoryTracker.createByteBuffer(16777216);
    private Map httpTextures = new HashMap();
    private GameOptions options;
    public boolean clamp = false;
    public boolean blur = false;
    private TexturePacks texturePacks;
    private BufferedImage image = new BufferedImage(64, 64, 2);
    private final TextureAtlas blocksAtlas;
    private final TextureAtlas itemsAtlas;
    private int lastBoundTexture;

    public TextureManager(TexturePacks var1, GameOptions var2) {
        this.texturePacks = var1;
        this.options = var2;
        Graphics var3 = this.image.getGraphics();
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
        this.blocksAtlas = new TextureAtlas(0, "terrain", "textures/blocks/", this.image);
        this.itemsAtlas = new TextureAtlas(1, "items", "textures/items/", this.image);
    }

    public int[] getColors(String var1) {
        TexturePack var2 = this.texturePacks.getSelected();
        int[] var3 = (int[])this.colors.get(var1);
        if (var3 != null) {
            return var3;
        }

        try {
            int[] var4;
            if (var1.startsWith("##")) {
                var4 = this.readColors(this.rescale(this.readImage(var2.getResource(var1.substring(2)))));
            } else if (var1.startsWith("%clamp%")) {
                this.clamp = true;
                var4 = this.readColors(this.readImage(var2.getResource(var1.substring(7))));
                this.clamp = false;
            } else if (var1.startsWith("%blur%")) {
                this.blur = true;
                this.clamp = true;
                var4 = this.readColors(this.readImage(var2.getResource(var1.substring(6))));
                this.clamp = false;
                this.blur = false;
            } else {
                InputStream var7 = var2.getResource(var1);
                if (var7 == null) {
                    var4 = this.readColors(this.image);
                } else {
                    var4 = this.readColors(this.readImage(var7));
                }
            }

            this.colors.put(var1, var4);
            return var4;
        } catch (IOException var6) {
            var6.printStackTrace();
            int[] var5 = this.readColors(this.image);
            this.colors.put(var1, var5);
            return var5;
        }
    }

    private int[] readColors(BufferedImage var1) {
        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        int[] var4 = new int[var2 * var3];
        var1.getRGB(0, 0, var2, var3, var4, 0, var2);
        return var4;
    }

    private int[] readColors(BufferedImage var1, int[] var2) {
        int var3 = var1.getWidth();
        int var4 = var1.getHeight();
        var1.getRGB(0, 0, var3, var4, var2, 0, var3);
        return var2;
    }

    public int load(String var1) {
        if (var1.equals("/terrain.png")) {
            this.blocksAtlas.getTexture().load(0);
            return this.blocksAtlas.getTexture().getGlId();
        }

        if (var1.equals("/gui/items.png")) {
            this.itemsAtlas.getTexture().load(0);
            return this.itemsAtlas.getTexture().getGlId();
        }

        Integer var2 = (Integer)this.textureIds.get(var1);
        if (var2 != null) {
            return var2;
        }

        TexturePack var6 = this.texturePacks.getSelected();

        try {
            ((Buffer)this.idBuffer).clear();
            MemoryTracker.genTextures(this.idBuffer);
            int var3 = this.idBuffer.get(0);
            if (var1.startsWith("##")) {
                this.load(this.rescale(this.readImage(var6.getResource(var1.substring(2)))), var3);
            } else if (var1.startsWith("%clamp%")) {
                this.clamp = true;
                this.load(this.readImage(var6.getResource(var1.substring(7))), var3);
                this.clamp = false;
            } else if (var1.startsWith("%blur%")) {
                this.blur = true;
                this.load(this.readImage(var6.getResource(var1.substring(6))), var3);
                this.blur = false;
            } else if (var1.startsWith("%blurclamp%")) {
                this.blur = true;
                this.clamp = true;
                this.load(this.readImage(var6.getResource(var1.substring(11))), var3);
                this.blur = false;
                this.clamp = false;
            } else {
                InputStream var7 = var6.getResource(var1);
                if (var7 == null) {
                    this.load(this.image, var3);
                } else {
                    this.load(this.readImage(var7), var3);
                }
            }

            this.textureIds.put(var1, var3);
            return var3;
        } catch (Exception var5) {
            var5.printStackTrace();
            MemoryTracker.genTextures(this.idBuffer);
            int var4 = this.idBuffer.get(0);
            this.load(this.image, var4);
            this.textureIds.put(var1, var4);
            return var4;
        }
    }

    private BufferedImage rescale(BufferedImage var1) {
        int var2 = var1.getWidth() / 16;
        BufferedImage var3 = new BufferedImage(16, var1.getHeight() * var2, 2);
        Graphics var4 = var3.getGraphics();

        for (int var5 = 0; var5 < var2; var5++) {
            var4.drawImage(var1, -var5 * 16, var5 * var1.getHeight(), null);
        }

        var4.dispose();
        return var3;
    }

    public int load(BufferedImage var1) {
        ((Buffer)this.idBuffer).clear();
        MemoryTracker.genTextures(this.idBuffer);
        int var2 = this.idBuffer.get(0);
        this.load(var1, var2);
        this.textureImages.put(var2, var1);
        return var2;
    }

    public void load(BufferedImage var1, int var2) {
        GL11.glBindTexture(3553, var2);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        if (this.blur) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
        }

        if (this.clamp) {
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
            if (this.options != null && this.options.anaglyph) {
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

        ((Buffer)this.imageBuffer).clear();
        this.imageBuffer.put(var6);
        ((Buffer)this.imageBuffer).position(0).limit(var6.length);
        GL11.glTexImage2D(3553, 0, 6408, var3, var4, 0, 6408, 5121, this.imageBuffer);
    }

    public void bind(int[] var1, int var2, int var3, int var4) {
        GL11.glBindTexture(3553, var4);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        if (this.blur) {
            GL11.glTexParameteri(3553, 10241, 9729);
            GL11.glTexParameteri(3553, 10240, 9729);
        }

        if (this.clamp) {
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
            if (this.options != null && this.options.anaglyph) {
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

        ((Buffer)this.imageBuffer).clear();
        this.imageBuffer.put(var5);
        ((Buffer)this.imageBuffer).position(0).limit(var5.length);
        GL11.glTexSubImage2D(3553, 0, 0, 0, var2, var3, 6408, 5121, this.imageBuffer);
    }

    public void release(int var1) {
        this.textureImages.remove(var1);
        ((Buffer)this.idBuffer).clear();
        this.idBuffer.put(var1);
        ((Buffer)this.idBuffer).flip();
        GL11.glDeleteTextures(this.idBuffer);
    }

    public int loadHttpTexture(String var1, String var2) {
        HttpTexture var3 = (HttpTexture)this.httpTextures.get(var1);
        if (var3 != null && var3.image != null && !var3.uploaded) {
            if (var3.id < 0) {
                var3.id = this.load(var3.image);
            } else {
                this.load(var3.image, var3.id);
            }

            var3.uploaded = true;
        }

        if (var3 != null && var3.id >= 0) {
            return var3.id;
        } else {
            return var2 == null ? -1 : this.load(var2);
        }
    }

    public boolean hasHttpTexture(String var1) {
        return this.httpTextures.containsKey(var1);
    }

    public HttpTexture addHttpTexture(String var1, HttpImageProcessor var2) {
        HttpTexture var3 = (HttpTexture)this.httpTextures.get(var1);
        if (var3 == null) {
            this.httpTextures.put(var1, new HttpTexture(var1, var2));
        } else {
            var3.count++;
        }

        return var3;
    }

    public void removeHttpTexture(String var1) {
        HttpTexture var2 = (HttpTexture)this.httpTextures.get(var1);
        if (var2 != null) {
            var2.count--;
            if (var2.count == 0) {
                if (var2.id >= 0) {
                    this.release(var2.id);
                }

                this.httpTextures.remove(var1);
            }
        }
    }

    public void tick() {
        if ((this.lastBoundTexture & 1) == 0) {
            this.blocksAtlas.tick();
            this.itemsAtlas.tick();
        }
    }

    public void reload() {
        TexturePack var1 = this.texturePacks.getSelected();
        this.init();

        for (int var3 : this.textureImages.getIds()) {
            BufferedImage var4 = (BufferedImage)this.textureImages.get(var3);
            this.load(var4, var3);
        }

        for (HttpTexture var11 : this.httpTextures.values()) {
            var11.uploaded = false;
        }

        for (String var12 : this.textureIds.keySet()) {
            try {
                BufferedImage var14;
                if (var12.startsWith("##")) {
                    var14 = this.rescale(this.readImage(var1.getResource(var12.substring(2))));
                } else if (var12.startsWith("%clamp%")) {
                    this.clamp = true;
                    var14 = this.readImage(var1.getResource(var12.substring(7)));
                } else if (var12.startsWith("%blur%")) {
                    this.blur = true;
                    var14 = this.readImage(var1.getResource(var12.substring(6)));
                } else if (var12.startsWith("%blurclamp%")) {
                    this.blur = true;
                    this.clamp = true;
                    var14 = this.readImage(var1.getResource(var12.substring(11)));
                } else {
                    var14 = this.readImage(var1.getResource(var12));
                }

                int var5 = (Integer)this.textureIds.get(var12);
                this.load(var14, var5);
                this.blur = false;
                this.clamp = false;
            } catch (IOException var7) {
                var7.printStackTrace();
            }
        }

        for (String var13 : this.colors.keySet()) {
            try {
                BufferedImage var15;
                if (var13.startsWith("##")) {
                    var15 = this.rescale(this.readImage(var1.getResource(var13.substring(2))));
                } else if (var13.startsWith("%clamp%")) {
                    this.clamp = true;
                    var15 = this.readImage(var1.getResource(var13.substring(7)));
                } else if (var13.startsWith("%blur%")) {
                    this.blur = true;
                    var15 = this.readImage(var1.getResource(var13.substring(6)));
                } else {
                    var15 = this.readImage(var1.getResource(var13));
                }

                this.readColors(var15, (int[])this.colors.get(var13));
                this.blur = false;
                this.clamp = false;
            } catch (IOException var6) {
                var6.printStackTrace();
            }
        }
    }

    private BufferedImage readImage(InputStream var1) {
        BufferedImage var2 = ImageIO.read(var1);
        var1.close();
        return var2;
    }

    public void bind(int var1) {
        if (var1 >= 0) {
            GL11.glBindTexture(3553, var1);
        }
    }

    public void init() {
        this.blocksAtlas.init();
        this.itemsAtlas.init();
    }

    public Sprite getMissingTextureSprite(int var1) {
        switch (var1) {
            case 0:
                return this.blocksAtlas.getMissingTextureSprite();
            case 1:
            default:
                return this.itemsAtlas.getMissingTextureSprite();
        }
    }
}

