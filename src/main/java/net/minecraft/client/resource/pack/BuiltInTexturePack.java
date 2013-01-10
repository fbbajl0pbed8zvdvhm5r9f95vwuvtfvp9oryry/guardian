package net.minecraft.client.resource.pack;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BuiltInTexturePack extends AbstractTexturePack {
    public BuiltInTexturePack() {
        super("default", "Default");
    }

    @Override
    protected void loadDescription() {
        this.descriptionLine1 = "The default look of Minecraft";
    }

    @Override
    public boolean checkCompatibility() {
        return true;
    }
}

