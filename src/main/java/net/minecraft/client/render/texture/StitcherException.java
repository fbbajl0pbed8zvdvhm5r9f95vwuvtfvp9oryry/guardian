package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StitcherException extends RuntimeException {
    private final SpriteHolder sprite;

    public StitcherException(SpriteHolder var1) {
        this.sprite = var1;
    }
}

