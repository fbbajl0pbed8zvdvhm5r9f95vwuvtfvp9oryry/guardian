package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StitcherException extends RuntimeException {
    private final Stitcher__Holder sprite;

    public StitcherException(Stitcher__Holder var1, String var2) {
        super(var2);
        this.sprite = var1;
    }
}

