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
import net.minecraft.client.render.texture.TextureManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexturePack implements TexturePack {
    private final String key;
    private final String name;
    protected final File file;
    protected String descriptionLine1;
    protected String descriptionLine2;
    protected BufferedImage icon;
    private int iconGlId = -1;
    private boolean compatible;

    protected AbstractTexturePack(String var1, String var2) {
        this(var1, null, var2);
        this.compatible = true;
    }

    protected AbstractTexturePack(String var1, File var2, String var3) {
        this.key = var1;
        this.name = var3;
        this.file = var2;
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
            var1 = this.getResource("/pack.png");
            this.icon = ImageIO.read(var1);
        } catch (IOException var11) {
        } finally {
            try {
                var1.close();
            } catch (IOException var10) {
            }
        }
    }

    protected void loadDescription() {
        InputStream var1 = null;
        BufferedReader var2 = null;

        try {
            var1 = this.getResource("/pack.txt");
            var2 = new BufferedReader(new InputStreamReader(var1));
            this.descriptionLine1 = trimDescriptionLine(var2.readLine());
            this.descriptionLine2 = trimDescriptionLine(var2.readLine());
        } catch (IOException var12) {
        } finally {
            try {
                var2.close();
                var1.close();
            } catch (IOException var11) {
            }
        }

        this.compatible = this.checkCompatibility();
    }

    @Override
    public void unload(TextureManager var1) {
        if (this.icon != null && this.iconGlId != -1) {
            var1.release(this.iconGlId);
        }
    }

    @Override
    public void bindIcon(TextureManager var1) {
        if (this.icon != null) {
            if (this.iconGlId == -1) {
                this.iconGlId = var1.load(this.icon);
            }

            var1.bind(this.iconGlId);
        } else {
            GL11.glBindTexture(3553, var1.load("/gui/unknown_pack.png"));
        }
    }

    @Override
    public InputStream getResource(String var1) {
        return TexturePack.class.getResourceAsStream(var1);
    }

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

    @Override
    public int getResolution() {
        return 16;
    }

    @Override
    public boolean isCompatible() {
        return this.compatible;
    }

    protected abstract boolean checkCompatibility();
}

