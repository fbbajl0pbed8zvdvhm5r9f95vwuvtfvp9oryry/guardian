package net.minecraft.client.resource.pack;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexturePack implements TexturePack {
    private final String key;
    private final String name;
    protected final File file;
    protected String descriptionLine1;
    protected String descriptionLine2;
    private final TexturePack defaultTextures;
    private DynamicTexture icon;
    private String iconPath = "gui/unknown_pack.png";
    private int f_98790540 = -1;

    protected AbstractTexturePack(String var1, File var2, String var3, TexturePack var4) {
        this.key = var1;
        this.name = var3;
        this.file = var2;
        this.defaultTextures = var4;
        this.loadIcon();
        this.loadDescription();
    }

    private static String trimDescriptionLine(String var0) {
        if (var0 != null && var0.length() > 34) {
            var0 = var0.substring(0, 34);
        }

        return var0;
    }

    private void loadIcon() {
        InputStream var1 = null;

        try {
            var1 = this.getResource("pack.png", false);
            BufferedImage var2 = ImageIO.read(var1);
            if (var2 == null) {
                throw new IOException("iconImage is null, image is somehow bad and API spec doesn't cover this!");
            }

            int var3 = var2.getWidth();
            int var4 = var2.getHeight();
            this.icon = new DynamicTexture(var3, var4);
            var2.getRGB(0, 0, var3, var4, this.icon.getPixels(), 0, var3);
        } catch (IOException var8) {
        } finally {
            IOUtils.closeQuietly(var1);
        }
    }

    protected void loadDescription() {
        BufferedReader var1 = null;

        try {
            var1 = new BufferedReader(new InputStreamReader(this.openResource("pack.txt")));
            this.descriptionLine1 = trimDescriptionLine(var1.readLine());
            this.descriptionLine2 = trimDescriptionLine(var1.readLine());
        } catch (IOException var6) {
        } finally {
            IOUtils.closeQuietly(var1);
        }
    }

    @Override
    public InputStream getResource(String var1, boolean var2) {
        try {
            return this.openResource(var1);
        } catch (IOException var4) {
            if (this.defaultTextures != null && var2) {
                return this.defaultTextures.getResource(var1, true);
            } else {
                throw var4;
            }
        }
    }

    @Override
    public InputStream getResource(String var1) {
        return this.getResource(var1, true);
    }

    protected abstract InputStream openResource(String string);

    @Override
    public void unload(TextureManager var1) {
        if (this.icon != null) {
            var1.remove(this.iconPath);
        }
    }

    @Override
    public void bindIcon(TextureManager var1) {
        if (this.icon != null) {
            this.iconPath = var1.register(this.icon, "texturepackicon");
            this.icon.upload();
        }

        var1.bind(this.iconPath);
    }

    @Override
    public boolean hasResource(String var1, boolean var2) {
        boolean var3 = this.hasResource(var1);
        return !var3 && var2 && this.defaultTextures != null ? this.defaultTextures.hasResource(var1, var2) : var3;
    }

    public abstract boolean hasResource(String string);

    @Override
    public String getKey() {
        return this.key;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDescriptionLine1() {
        return this.descriptionLine1;
    }

    @Override
    public String getDescriptionLine2() {
        return this.descriptionLine2;
    }
}

