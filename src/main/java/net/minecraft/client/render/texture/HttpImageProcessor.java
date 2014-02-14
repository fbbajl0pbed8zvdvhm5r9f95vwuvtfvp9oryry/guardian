package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface HttpImageProcessor {
    BufferedImage process(BufferedImage bufferedImage);

    void onTextureDownloaded();
}

