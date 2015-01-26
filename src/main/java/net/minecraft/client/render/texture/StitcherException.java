package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StitcherException extends RuntimeException {
    private final Stitcher.Holder sprite;

    public StitcherException(Stitcher.Holder holder, String string) {
        super(string);
        this.sprite = holder;
    }
}

