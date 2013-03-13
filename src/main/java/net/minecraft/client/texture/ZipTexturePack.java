package net.minecraft.client.texture;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ZipTexturePack extends AbstractTexturePack {
    private ZipFile zip;

    public ZipTexturePack(String var1, File var2, ITexturePack var3) {
        super(var1, var2, var2.getName(), var3);
    }

    @Override
    public void method_1669(net.minecraft.client.TextureManager var1) {
        super.method_1669(var1);

        try {
            if (this.zip != null) {
                this.zip.close();
            }
        } catch (IOException var3) {
        }

        this.zip = null;
    }

    @Override
    protected InputStream method_5243(String var1) {
        this.method_1668();
        ZipEntry var2 = this.zip.getEntry(var1.substring(1));
        if (var2 == null) {
            throw new FileNotFoundException(var1);
        } else {
            return this.zip.getInputStream(var2);
        }
    }

    @Override
    public boolean method_5244(String var1) {
        try {
            this.method_1668();
            return this.zip.getEntry(var1.substring(1)) != null;
        } catch (Exception var3) {
            return false;
        }
    }

    private void method_1668() {
        if (this.zip == null) {
            this.zip = new ZipFile(this.file);
        }
    }

    @Override
    public boolean method_5247() {
        try {
            this.method_1668();
            Enumeration var1 = this.zip.entries();

            while (var1.hasMoreElements()) {
                ZipEntry var2 = (ZipEntry)var1.nextElement();
                if (var2.getName().startsWith("textures/")) {
                    return true;
                }
            }
        } catch (Exception var3) {
        }

        boolean var4 = this.method_5244("terrain.png") || this.method_5244("gui/items.png");
        return !var4;
    }
}

