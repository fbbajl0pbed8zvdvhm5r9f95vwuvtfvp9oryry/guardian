package net.minecraft.client.render;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface BufferedImageSkinProvider {
    BufferedImage parseSkin(BufferedImage image);

    void setAvailable();
}

