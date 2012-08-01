package net.minecraft.client.texture;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_526;
import net.minecraft.client.render.BufferedImageSkinProvider;

@Environment(EnvType.CLIENT)
public class PlayerSkinTexture {
    public BufferedImage field_1869;
    public int field_1870 = 1;
    public int field_1871 = -1;
    public boolean field_1872 = false;

    public PlayerSkinTexture(String var1, BufferedImageSkinProvider var2) {
        new class_526(this, var1, var2).start();
    }
}

