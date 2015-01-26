package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TextureStitchException extends RuntimeException {
    private final TextureStitcher.Holder holder;

    public TextureStitchException(TextureStitcher.Holder holder, String string) {
        super(string);
        this.holder = holder;
    }
}

