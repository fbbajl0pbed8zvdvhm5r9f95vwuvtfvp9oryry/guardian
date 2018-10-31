package net.minecraft.client.render.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface HttpImageProcessor {
    NativeImage process(NativeImage nativeImage);

    void onTextureDownloaded();
}

