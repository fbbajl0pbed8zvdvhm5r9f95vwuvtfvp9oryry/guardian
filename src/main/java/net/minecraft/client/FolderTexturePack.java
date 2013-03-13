package net.minecraft.client;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexturePack;
import net.minecraft.client.texture.ITexturePack;

@Environment(EnvType.CLIENT)
public class FolderTexturePack extends AbstractTexturePack {
    public FolderTexturePack(String var1, File var2, ITexturePack var3) {
        super(var1, var2, var2.getName(), var3);
    }

    @Override
    protected InputStream method_5243(String var1) {
        File var2 = new File(this.file, var1.substring(1));
        if (!var2.exists()) {
            throw new FileNotFoundException(var1);
        } else {
            return new BufferedInputStream(new FileInputStream(var2));
        }
    }

    @Override
    public boolean method_5244(String var1) {
        File var2 = new File(this.file, var1);
        return var2.exists() && var2.isFile();
    }

    @Override
    public boolean method_5247() {
        File var1 = new File(this.file, "textures/");
        boolean var2 = var1.exists() && var1.isDirectory();
        boolean var3 = this.method_5244("terrain.png") || this.method_5244("gui/items.png");
        return var2 || !var3;
    }
}

