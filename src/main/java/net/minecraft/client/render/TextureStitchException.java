package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1531;

@Environment(EnvType.CLIENT)
public class TextureStitchException extends RuntimeException {
    private final class_1531 field_5986;

    public TextureStitchException(class_1531 var1, String var2) {
        super(var2);
        this.field_5986 = var1;
    }
}

