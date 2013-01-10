package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GLContext;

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
            Minecraft.getLogger().log(Level.WARNING, "TextureManager.registerTexture called, but this texture has already been registered. ignoring.");
        } else {
            this.textures.put(var1.getId(), var1);
        }
    }

    public Stitcher createStitcher(String var1) {
        return new Stitcher(var1, 4096, 4096, GLContext.getCapabilities().GL_ARB_texture_non_power_of_two);
    }

    public List create(String var1) {
        try {
            File var2 = new File(var1);
            InputStream var3 = Minecraft.getInstance().texturePacks.getSelected().getResource("/" + var1);
            if (var3 == null) {
                throw new FileNotFoundException();
            }

            BufferedImage var4 = ImageIO.read(var3);
            byte var5 = 2;
            short var6 = 10496;
            short var7 = 6408;
            short var8 = 9728;
            short var9 = 9728;
            int var10 = var4.getHeight() / var4.getWidth();
            String var11 = var2.getName().substring(0, var2.getName().lastIndexOf(46));
            if (var10 != 1 && var4.getHeight() % var4.getWidth() == 0) {
                ArrayList var18 = new ArrayList();
                int var13 = var4.getWidth();

                for (int var14 = 0; var14 < var10; var14++) {
                    Texture var15 = this.register(var5, var13, var13, var6, var7, var8, var9, false, var4.getSubimage(0, var13 * var14, var13, var13));
                    var15.setPath(var11);
                    var18.add(var15);
                }

                return var18;
            }

            Texture var12 = this.register(var5, var4.getWidth(), var4.getHeight(), var6, var7, var8, var9, false, var4);
            var12.setPath(var11);
            return Arrays.asList(var12);
        } catch (FileNotFoundException var16) {
            Minecraft.getLogger().log(Level.WARNING, "TextureManager.createTexture called for file " + var1 + ", but that file does not exist. Ignoring.");
        } catch (IOException var17) {
            Minecraft.getLogger()
                .log(Level.WARNING, "TextureManager.createTexture encountered an IOException when trying to read file " + var1 + ". Ignoring.");
        }

        return null;
    }

    public Texture register(int var1, int var2, int var3, int var4) {
        return this.register(var1, var2, var3, 10496, var4, 9728, 9728, false, (BufferedImage)null);
    }

    public Texture register(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, BufferedImage var9) {
        Texture var10 = new Texture(var1, var2, var3, var4, var5, var6, var7, var9);
        this.register(var10);
        return var10;
    }
}

