package net.minecraft.client;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexturePack;

@Environment(EnvType.CLIENT)
public class FolderTexturePack extends AbstractTexturePack {
    public FolderTexturePack(String var1, File var2) {
        super(var1, var2, var2.getName());
    }

    @Override
    public InputStream openStream(String var1) {
        try {
            File var2 = new File(this.file, var1.substring(1));
            if (var2.exists()) {
                return new BufferedInputStream(new FileInputStream(var2));
            }
        } catch (IOException var3) {
        }

        return super.openStream(var1);
    }
}

