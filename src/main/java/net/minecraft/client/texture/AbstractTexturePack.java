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
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractTexturePack implements ITexturePack {
    private final String field_2235;
    private final String name;
    protected final File file;
    protected String description;
    protected String field_2233;
    private final ITexturePack field_6025;
    protected BufferedImage icon;
    private int field_2237 = -1;

    protected AbstractTexturePack(String var1, File var2, String var3, ITexturePack var4) {
        this.field_2235 = var1;
        this.name = var3;
        this.file = var2;
        this.field_6025 = var4;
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
            var1 = this.method_5245("/pack.png", false);
            this.icon = ImageIO.read(var1);
        } catch (IOException var11) {
        } finally {
            try {
                if (var1 != null) {
                    var1.close();
                }
            } catch (IOException var10) {
            }
        }
    }

    protected void readManifest() {
        InputStream var1 = null;
        BufferedReader var2 = null;

        try {
            var1 = this.method_5243("/pack.txt");
            var2 = new BufferedReader(new InputStreamReader(var1));
            this.description = cutString(var2.readLine());
            this.field_2233 = cutString(var2.readLine());
        } catch (IOException var12) {
        } finally {
            try {
                if (var2 != null) {
                    var2.close();
                }

                if (var1 != null) {
                    var1.close();
                }
            } catch (IOException var11) {
            }
        }
    }

    @Override
    public InputStream method_5245(String var1, boolean var2) {
        try {
            return this.method_5243(var1);
        } catch (IOException var4) {
            if (this.field_6025 != null && var2) {
                return this.field_6025.method_5245(var1, true);
            } else {
                throw var4;
            }
        }
    }

    @Override
    public InputStream openStream(String var1) {
        return this.method_5245(var1, true);
    }

    protected abstract InputStream method_5243(String string);

    @Override
    public void method_1669(net.minecraft.client.TextureManager var1) {
        if (this.icon != null && this.field_2237 != -1) {
            var1.method_1415(this.field_2237);
        }
    }

    @Override
    public void bindIcon(net.minecraft.client.TextureManager var1) {
        if (this.icon != null) {
            if (this.field_2237 == -1) {
                this.field_2237 = var1.bind(this.icon);
            }

            GL11.glBindTexture(3553, this.field_2237);
            var1.method_5142();
        } else {
            var1.method_5146("/gui/unknown_pack.png");
        }
    }

    @Override
    public boolean method_5246(String var1, boolean var2) {
        boolean var3 = this.method_5244(var1);
        return !var3 && var2 && this.field_6025 != null ? this.field_6025.method_5246(var1, var2) : var3;
    }

    public abstract boolean method_5244(String string);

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
}

