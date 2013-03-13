package net.minecraft.client.texture;

import java.io.FileNotFoundException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultTexturePack extends AbstractTexturePack {
    public DefaultTexturePack() {
        super("default", null, "Default", null);
    }

    @Override
    protected void readManifest() {
        this.description = "The default look of Minecraft";
    }

    @Override
    public boolean method_5244(String var1) {
        return DefaultTexturePack.class.getResourceAsStream(var1) != null;
    }

    @Override
    public boolean method_5247() {
        return true;
    }

    @Override
    protected InputStream method_5243(String var1) {
        InputStream var2 = DefaultTexturePack.class.getResourceAsStream(var1);
        if (var2 == null) {
            throw new FileNotFoundException(var1);
        } else {
            return var2;
        }
    }
}

