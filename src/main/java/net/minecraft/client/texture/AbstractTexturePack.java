package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.TextureManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexturePack implements ITexturePack {
    private final String field_2235;
    private final String name;
    protected final File file;
    protected String description;
    protected String field_2233;
    protected BufferedImage icon;
    private int field_2237 = -1;

    protected AbstractTexturePack(String var1, String var2) {
        this(var1, null, var2);
    }

    protected AbstractTexturePack(String var1, File var2, String var3) {
        this.field_2235 = var1;
        this.name = var3;
        this.file = var2;
        this.readIcon();
        this.readManifest();
    }

    private static String cutString(String var0) {
        if (var0 != null && var0.length() > 34) {
            var0 = var0.substring(0, 34);
        }

        return var0;
    }

    private void readIcon() {
        InputStream var1 = null;

        try {
            var1 = this.openStream("/pack.png");
            this.icon = ImageIO.read(var1);
        } catch (IOException var11) {
        } finally {
            try {
                var1.close();
            } catch (IOException var10) {
            }
        }
    }

    protected void readManifest() {
        InputStream var1 = null;
        BufferedReader var2 = null;

        try {
            var1 = this.openStream("/pack.txt");
            var2 = new BufferedReader(new InputStreamReader(var1));
            this.description = cutString(var2.readLine());
            this.field_2233 = cutString(var2.readLine());
        } catch (IOException var12) {
        } finally {
            try {
                var2.close();
                var1.close();
            } catch (IOException var11) {
            }
        }
    }

    @Override
    public void method_1669(TextureManager var1) {
        if (this.icon != null && this.field_2237 != -1) {
            var1.method_1415(this.field_2237);
        }
    }

    @Override
    public void bindIcon(TextureManager var1) {
        if (this.icon != null) {
            if (this.field_2237 == -1) {
                this.field_2237 = var1.bind(this.icon);
            }

            var1.bindTexture(this.field_2237);
        } else {
            GL11.glBindTexture(3553, var1.getTextureFromPath("/gui/unknown_pack.png"));
        }
    }

    @Override
    public InputStream openStream(String var1) {
        return ITexturePack.class.getResourceAsStream(var1);
    }

    @Override
    public String method_1671() {
        return this.field_2235;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getDescription() {
        return this.description;
    }

    @Override
    public String method_1675() {
        return this.field_2233;
    }

    @Override
    public int getResolution() {
        return 16;
    }
}

