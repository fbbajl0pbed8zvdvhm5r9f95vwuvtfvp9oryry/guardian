package net.minecraft.client.render.texture;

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
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.resource.pack.TexturePack;
import net.minecraft.client.resource.pack.TexturePacks;
import net.minecraft.unmapped.C_24599571;
import net.minecraft.util.Int2ObjectHashMap;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TextureManager {
    private HashMap textureIds = new HashMap();
    private HashMap colors = new HashMap();
    private Int2ObjectHashMap textureImages = new Int2ObjectHashMap();
    private IntBuffer imageBuffer = MemoryTracker.createIntBuffer(4194304);
    private Map httpTextures = new HashMap();
    private Map f_53095405 = new HashMap();
    private GameOptions options;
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
            InputStream var7 = var2.getResource(var1);
            int[] var4;
            if (var7 == null) {
                var4 = this.readColors(this.image);
            } else {
                var4 = this.readColors(this.readImage(var7));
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
        return this.readColors(var1, new int[var1.getWidth() * var1.getHeight()]);
    }

    private int[] readColors(BufferedImage var1, int[] var2) {
        int var3 = var1.getWidth();
        int var4 = var1.getHeight();
        var1.getRGB(0, 0, var3, var4, var2, 0, var3);
        return var2;
    }

    public void bind(String var1) {
        this.bind(this.load(var1));
    }

    private void bind(int var1) {
        if (var1 != this.lastBoundTexture) {
            GL11.glBindTexture(3553, var1);
            this.lastBoundTexture = var1;
        }
    }

    public void clear() {
        this.lastBoundTexture = -1;
    }

    private int load(String var1) {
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

        String var8 = var1;

        try {
            int var3 = MemoryTracker.genTextures();
            boolean var9 = var1.startsWith("%blur%");
            if (var9) {
                var1 = var1.substring(6);
            }

            boolean var5 = var1.startsWith("%clamp%");
            if (var5) {
                var1 = var1.substring(7);
            }

            InputStream var6 = this.texturePacks.getSelected().getResource(var1);
            if (var6 == null) {
                this.load(this.image, var3, var9, var5);
            } else {
                this.load(this.readImage(var6), var3, var9, var5);
            }

            this.textureIds.put(var8, var3);
            return var3;
        } catch (Exception var7) {
            var7.printStackTrace();
            int var4 = MemoryTracker.genTextures();
            this.load(this.image, var4);
            this.textureIds.put(var1, var4);
            return var4;
        }
    }

    public int load(BufferedImage var1) {
        int var2 = MemoryTracker.genTextures();
        this.load(var1, var2);
        this.textureImages.put(var2, var1);
        return var2;
    }

    public void load(BufferedImage var1, int var2) {
        this.load(var1, var2, false, false);
    }

    public void load(BufferedImage var1, int var2, boolean var3, boolean var4) {
        this.bind(var2);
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
        if (this.options != null && this.options.anaglyph) {
            var7 = this.applyAnaglyphFilter(var7);
        }

        ((Buffer)this.imageBuffer).clear();
        this.imageBuffer.put(var7);
        ((Buffer)this.imageBuffer).position(0).limit(var7.length);
        GL11.glTexImage2D(3553, 0, 6408, var5, var6, 0, 32993, 33639, this.imageBuffer);
    }

    private int[] applyAnaglyphFilter(int[] var1) {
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

    public void bind(int[] var1, int var2, int var3, int var4) {
        this.bind(var4);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        if (this.options != null && this.options.anaglyph) {
            var1 = this.applyAnaglyphFilter(var1);
        }

        ((Buffer)this.imageBuffer).clear();
        this.imageBuffer.put(var1);
        ((Buffer)this.imageBuffer).position(0).limit(var1.length);
        GL11.glTexSubImage2D(3553, 0, 0, 0, var2, var3, 32993, 33639, this.imageBuffer);
    }

    public void release(int var1) {
        this.textureImages.remove(var1);
        GL11.glDeleteTextures(var1);
    }

    public int loadHttpTexture(String var1, String var2) {
        HttpTexture var3 = null;
        if (var1 != null) {
            var3 = (HttpTexture)this.httpTextures.get(var1);
            if (var3 != null && var3.image != null && !var3.uploaded) {
                if (var3.id < 0) {
                    var3.id = this.load(var3.image);
                } else {
                    this.load(var3.image, var3.id);
                }

                var3.uploaded = true;
            }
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

    public void m_71280687(String var1, String[] var2) {
        C_24599571 var3 = (C_24599571)this.f_53095405.get(var1);
        if (var3 == null) {
            var3 = new C_24599571();
            this.f_53095405.put(var1, var3);
        }

        if (!var3.m_61566169()) {
            System.out.println("Creating " + var1);
            TexturePack var4 = this.texturePacks.getSelected();
            BufferedImage var5 = null;

            try {
                for (String var9 : var2) {
                    if (var9 != null) {
                        InputStream var10 = var4.getResource(var9);
                        BufferedImage var11 = null;
                        if (var10 == null) {
                            var11 = this.image;
                        } else {
                            var11 = this.readImage(var10);
                        }

                        if (var5 == null) {
                            var5 = new BufferedImage(var11.getWidth(), var11.getHeight(), 2);
                            var5.createGraphics();
                        }

                        var5.getGraphics().drawImage(var11, 0, 0, null);
                    }
                }
            } catch (IOException var12) {
                var12.printStackTrace();
                return;
            }

            if (var3.m_93843356() < 0) {
                var3.m_24035931(this.load(var5));
            } else {
                this.load(var5, var3.m_93843356());
            }

            var3.m_51058283(true);
        }

        this.bind(var3.m_93843356());
    }

    public void tick() {
        this.blocksAtlas.tick();
        this.itemsAtlas.tick();
    }

    public void reload() {
        TexturePack var1 = this.texturePacks.getSelected();
        this.init();

        for (int var3 : this.textureImages.getIds()) {
            BufferedImage var4 = (BufferedImage)this.textureImages.get(var3);
            this.load(var4, var3);
        }

        for (HttpTexture var14 : this.httpTextures.values()) {
            var14.uploaded = false;
        }

        for (C_24599571 var15 : this.f_53095405.values()) {
            var15.m_51058283(false);
        }

        for (String var16 : this.textureIds.keySet()) {
            try {
                int var18 = (Integer)this.textureIds.get(var16);
                boolean var6 = var16.startsWith("%blur%");
                if (var6) {
                    var16 = var16.substring(6);
                }

                boolean var7 = var16.startsWith("%clamp%");
                if (var7) {
                    var16 = var16.substring(7);
                }

                BufferedImage var5 = this.readImage(var1.getResource(var16));
                this.load(var5, var18, var6, var7);
            } catch (IOException var9) {
                var9.printStackTrace();
            }
        }

        for (String var17 : this.colors.keySet()) {
            try {
                BufferedImage var19 = this.readImage(var1.getResource(var17));
                this.readColors(var19, (int[])this.colors.get(var17));
            } catch (IOException var8) {
                var8.printStackTrace();
            }
        }

        Minecraft.getInstance().textRenderer.reload();
        Minecraft.getInstance().enchantingPhraseRenderer.reload();
    }

    private BufferedImage readImage(InputStream var1) {
        BufferedImage var2 = ImageIO.read(var1);
        var1.close();
        return var2;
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

