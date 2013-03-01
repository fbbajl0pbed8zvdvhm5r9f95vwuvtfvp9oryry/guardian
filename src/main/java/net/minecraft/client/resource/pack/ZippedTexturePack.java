package net.minecraft.client.resource.pack;

import java.io.File;
import java.io.FileNotFoundException;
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

    public ZippedTexturePack(String var1, File var2, TexturePack var3) {
        super(var1, var2, var2.getName(), var3);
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
    protected InputStream openResource(String var1) {
        this.open();
        ZipEntry var2 = this.zip.getEntry(var1.substring(1));
        if (var2 == null) {
            throw new FileNotFoundException(var1);
        } else {
            return this.zip.getInputStream(var2);
        }
    }

    @Override
    public boolean hasResource(String var1) {
        try {
            this.open();
            return this.zip.getEntry(var1.substring(1)) != null;
        } catch (Exception var3) {
            return false;
        }
    }

    private void open() {
        if (this.zip == null) {
            this.zip = new ZipFile(this.file);
        }
    }

    @Override
    public boolean isCompatible() {
        try {
            this.open();
            Enumeration var1 = this.zip.entries();

            while (var1.hasMoreElements()) {
                ZipEntry var2 = (ZipEntry)var1.nextElement();
                if (var2.getName().startsWith("textures/")) {
                    return true;
                }
            }
        } catch (Exception var3) {
        }

        boolean var4 = this.hasResource("terrain.png") || this.hasResource("gui/items.png");
        return !var4;
    }
}

