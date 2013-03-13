package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Sprite;
import net.minecraft.client.render.TextureStitcher;

@Environment(EnvType.CLIENT)
public class TextureManager {
    private static TextureManager field_6010;
    private int field_6011 = 0;
    private final HashMap field_6012 = new HashMap();
    private final HashMap field_6013 = new HashMap();

    public static void method_5226() {
        field_6010 = new TextureManager();
    }

    public static TextureManager method_5232() {
        return field_6010;
    }

    private TextureManager() {
    }

    public int method_5234() {
        return this.field_6011++;
    }

    public void method_5230(String var1, Sprite var2) {
        this.field_6013.put(var1, var2.method_5209());
        if (!this.field_6012.containsKey(var2.method_5209())) {
            this.field_6012.put(var2.method_5209(), var2);
        }
    }

    public void method_5227(Sprite var1) {
        if (this.field_6012.containsValue(var1)) {
            Minecraft.getMinecraft().getLogManager().warn("TextureManager.registerTexture called, but this texture has already been registered. ignoring.");
        } else {
            this.field_6012.put(var1.method_5209(), var1);
        }
    }

    public TextureStitcher method_5233(String var1) {
        int var2 = Minecraft.getMaxTextureSize();
        return new TextureStitcher(var1, var2, var2, true);
    }

    public List method_5235(String var1) {
        ArrayList var2 = new ArrayList();
        ITexturePack var3 = Minecraft.getMinecraft().texturePackManager.getCurrentTexturePack();

        try {
            BufferedImage var9 = ImageIO.read(var3.openStream("/" + var1));
            int var10 = var9.getHeight();
            int var11 = var9.getWidth();
            String var12 = this.method_5236(var1);
            if (this.method_5231(var1, var3)) {
                int var13 = var11;
                int var14 = var11;
                int var15 = var10 / var13;

                for (int var16 = 0; var16 < var15; var16++) {
                    Sprite var17 = this.method_5229(var12, 2, var13, var14, 10496, 6408, 9728, 9728, false, var9.getSubimage(0, var14 * var16, var13, var14));
                    var2.add(var17);
                }
            } else if (var11 == var10) {
                var2.add(this.method_5229(var12, 2, var11, var10, 10496, 6408, 9728, 9728, false, var9));
            } else {
                Minecraft.getMinecraft()
                    .getLogManager()
                    .warn("TextureManager.createTexture: Skipping " + var1 + " because of broken aspect ratio and not animation");
            }

            return var2;
        } catch (FileNotFoundException var18) {
            Minecraft.getMinecraft().getLogManager().warn("TextureManager.createTexture called for file " + var1 + ", but that file does not exist. Ignoring.");
        } catch (IOException var19) {
            Minecraft.getMinecraft()
                .getLogManager()
                .warn("TextureManager.createTexture encountered an IOException when trying to read file " + var1 + ". Ignoring.");
        }

        return var2;
    }

    private String method_5236(String var1) {
        File var2 = new File(var1);
        return var2.getName().substring(0, var2.getName().lastIndexOf(46));
    }

    private boolean method_5231(String var1, ITexturePack var2) {
        String var3 = "/" + var1.substring(0, var1.lastIndexOf(46)) + ".txt";
        boolean var4 = var2.method_5246("/" + var1, false);
        return Minecraft.getMinecraft().texturePackManager.getCurrentTexturePack().method_5246(var3, !var4);
    }

    public Sprite method_5229(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, BufferedImage var10) {
        Sprite var11 = new Sprite(var1, var2, var3, var4, var5, var6, var7, var8, var10);
        this.method_5227(var11);
        return var11;
    }

    public Sprite method_5228(String var1, int var2, int var3, int var4, int var5) {
        return this.method_5229(var1, var2, var3, var4, 10496, var5, 9728, 9728, false, null);
    }
}

