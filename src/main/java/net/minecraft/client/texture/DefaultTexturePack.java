package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DefaultTexturePack extends AbstractTexturePack {
    public DefaultTexturePack() {
        super("default", "Default");
    }

    @Override
    protected void readManifest() {
        this.description = "The default look of Minecraft";
    }
}

