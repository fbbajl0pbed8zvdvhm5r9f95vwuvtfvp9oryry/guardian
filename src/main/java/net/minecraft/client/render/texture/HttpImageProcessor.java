package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;

@Environment(EnvType.CLIENT)
public interface HttpImageProcessor {
    NativeImage process(NativeImage nativeImage);

    void onTextureDownloaded();
}

