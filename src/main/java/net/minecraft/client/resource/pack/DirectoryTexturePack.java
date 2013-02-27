package net.minecraft.client.resource.pack;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DirectoryTexturePack extends AbstractTexturePack {
    public DirectoryTexturePack(String var1, File var2, TexturePack var3) {
        super(var1, var2, var2.getName(), var3);
    }

    @Override
    protected InputStream openResource(String var1) {
        File var2 = new File(this.file, var1.substring(1));
        if (!var2.exists()) {
            throw new FileNotFoundException(var1);
        } else {
            return new BufferedInputStream(new FileInputStream(var2));
        }
    }

    @Override
    public boolean hasResource(String var1) {
        File var2 = new File(this.file, var1);
        return var2.exists() && var2.isFile();
    }

    @Override
    public boolean isCompatible() {
        File var1 = new File(this.file, "textures/");
        boolean var2 = var1.exists() && var1.isDirectory();
        boolean var3 = this.hasResource("terrain.png") || this.hasResource("gui/items.png");
        return var2 || !var3;
    }
}

