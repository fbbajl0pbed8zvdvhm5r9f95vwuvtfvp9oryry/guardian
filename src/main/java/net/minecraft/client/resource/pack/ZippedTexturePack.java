package net.minecraft.client.resource.pack;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;

@Environment(EnvType.CLIENT)
public class ZippedTexturePack extends AbstractTexturePack {
    private ZipFile zip;

    public ZippedTexturePack(String var1, File var2) {
        super(var1, var2, var2.getName());
    }

    @Override
    public void unload(TextureManager var1) {
        super.unload(var1);

        try {
            if (this.zip != null) {
                this.zip.close();
            }
        } catch (IOException var3) {
        }

        this.zip = null;
    }

    @Override
    public InputStream getResource(String var1) {
        this.open();

        try {
            ZipEntry var2 = this.zip.getEntry(var1.substring(1));
            if (var2 != null) {
                return this.zip.getInputStream(var2);
            }
        } catch (Exception var3) {
        }

        return super.getResource(var1);
    }

    private void open() {
        if (this.zip == null) {
            try {
                this.zip = new ZipFile(this.file);
            } catch (IOException var2) {
            }
        }
    }

    @Override
    public boolean checkCompatibility() {
        this.open();

        try {
            Enumeration var1 = this.zip.entries();

            while (var1.hasMoreElements()) {
                ZipEntry var2 = (ZipEntry)var1.nextElement();
                if (var2.getName().startsWith("textures/")) {
                    return true;
                }
            }

            return false;
        } catch (Exception var3) {
            return false;
        }
    }
}

