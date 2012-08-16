package net.minecraft.client.texture;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.TextureManager;

@Environment(EnvType.CLIENT)
public class ZipTexturePack extends AbstractTexturePack {
    private ZipFile zip;

    public ZipTexturePack(String var1, File var2) {
        super(var1, var2, var2.getName());
    }

    @Override
    public void method_1669(TextureManager var1) {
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
    public InputStream openStream(String var1) {
        this.method_1668();

        try {
            ZipEntry var2 = this.zip.getEntry(var1.substring(1));
            if (var2 != null) {
                return this.zip.getInputStream(var2);
            }
        } catch (Exception var3) {
        }

        return super.openStream(var1);
    }

    private void method_1668() {
        if (this.zip == null) {
            try {
                this.zip = new ZipFile(this.file);
            } catch (IOException var2) {
            }
        }
    }
}

