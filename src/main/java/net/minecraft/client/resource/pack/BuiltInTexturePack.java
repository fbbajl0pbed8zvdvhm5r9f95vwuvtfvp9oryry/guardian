package net.minecraft.client.resource.pack;

import java.io.FileNotFoundException;
import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BuiltInTexturePack extends AbstractTexturePack {
    public BuiltInTexturePack() {
        super("default", null, "Default", null);
    }

    @Override
    protected void loadDescription() {
        this.descriptionLine1 = "The default look of Minecraft";
    }

    @Override
    public boolean hasResource(String var1) {
        return BuiltInTexturePack.class.getResourceAsStream("/" + var1) != null;
    }

    @Override
    public boolean isCompatible() {
        return true;
    }

    @Override
    protected InputStream openResource(String var1) {
        InputStream var2 = BuiltInTexturePack.class.getResourceAsStream("/" + var1);
        if (var2 == null) {
            throw new FileNotFoundException(var1);
        } else {
            return var2;
        }
    }
}

