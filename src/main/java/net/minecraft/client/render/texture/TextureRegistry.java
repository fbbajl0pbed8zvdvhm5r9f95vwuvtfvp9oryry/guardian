package net.minecraft.client.render.texture;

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
import net.minecraft.client.resource.pack.TexturePack;

@Environment(EnvType.CLIENT)
public class TextureRegistry {
    private static TextureRegistry INSTANCE;
    private int idCounter = 0;
    private final HashMap textures = new HashMap();
    private final HashMap atlases = new HashMap();

    public static void init() {
        INSTANCE = new TextureRegistry();
    }

    public static TextureRegistry getInstance() {
        return INSTANCE;
    }

    private TextureRegistry() {
    }

    public int nextId() {
        return this.idCounter++;
    }

    public void registerAtlas(String var1, Texture var2) {
        this.atlases.put(var1, var2.getId());
        if (!this.textures.containsKey(var2.getId())) {
            this.textures.put(var2.getId(), var2);
        }
    }

    public void register(Texture var1) {
        if (this.textures.containsValue(var1)) {
            Minecraft.getInstance().getLogger().warning("TextureManager.registerTexture called, but this texture has already been registered. ignoring.");
        } else {
            this.textures.put(var1.getId(), var1);
        }
    }

    public Stitcher createStitcher(String var1) {
        int var2 = Minecraft.getMaxTextureSize();
        return new Stitcher(var1, var2, var2, true);
    }

    public List create(String var1) {
        ArrayList var2 = new ArrayList();
        TexturePack var3 = Minecraft.getInstance().texturePacks.getSelected();

        try {
            byte var4 = 2;
            short var5 = 10496;
            short var6 = 6408;
            short var7 = 9728;
            short var8 = 9728;
            BufferedImage var9 = ImageIO.read(var3.getResource("/" + var1));
            int var10 = var9.getHeight();
            int var11 = var9.getWidth();
            String var12 = this.stripFileExtension(var1);
            if (this.hasTexture(var1, var3)) {
                int var13 = var11;
                int var14 = var11;
                int var15 = var10 / var13;

                for (int var16 = 0; var16 < var15; var16++) {
                    Texture var17 = this.register(var12, 2, var13, var14, 10496, 6408, 9728, 9728, false, var9.getSubimage(0, var14 * var16, var13, var14));
                    var2.add(var17);
                }
            } else if (var11 == var10) {
                var2.add(this.register(var12, 2, var11, var10, 10496, 6408, 9728, 9728, false, var9));
            } else {
                Minecraft.getInstance()
                    .getLogger()
                    .warning("TextureManager.createTexture: Skipping " + var1 + " because of broken aspect ratio and not animation");
            }

            return var2;
        } catch (FileNotFoundException var18) {
            Minecraft.getInstance().getLogger().warning("TextureManager.createTexture called for file " + var1 + ", but that file does not exist. Ignoring.");
        } catch (IOException var19) {
            Minecraft.getInstance()
                .getLogger()
                .warning("TextureManager.createTexture encountered an IOException when trying to read file " + var1 + ". Ignoring.");
        }

        return var2;
    }

    private String stripFileExtension(String var1) {
        File var2 = new File(var1);
        return var2.getName().substring(0, var2.getName().lastIndexOf(46));
    }

    private boolean hasTexture(String var1, TexturePack var2) {
        String var3 = "/" + var1.substring(0, var1.lastIndexOf(46)) + ".txt";
        boolean var4 = var2.hasResource("/" + var1, false);
        return Minecraft.getInstance().texturePacks.getSelected().hasResource(var3, !var4);
    }

    public Texture register(String var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, BufferedImage var10) {
        Texture var11 = new Texture(var1, var2, var3, var4, var5, var6, var7, var8, var10);
        this.register(var11);
        return var11;
    }

    public Texture register(String var1, int var2, int var3, int var4, int var5) {
        return this.register(var1, var2, var3, var4, 10496, var5, 9728, 9728, false, null);
    }
}

