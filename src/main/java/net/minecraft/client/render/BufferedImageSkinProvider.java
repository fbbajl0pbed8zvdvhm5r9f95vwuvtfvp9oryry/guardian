package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4277;

@Environment(EnvType.CLIENT)
public interface BufferedImageSkinProvider {
    class_4277 method_19128(class_4277 autoCloseable);

    void setAvailable();
}

