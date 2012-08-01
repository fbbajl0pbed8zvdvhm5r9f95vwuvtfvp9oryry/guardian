package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class HttpTexture {
    public BufferedImage image;
    public int count = 1;
    public int id = -1;
    public boolean uploaded = false;

    public HttpTexture(String var1, HttpImageProcessor var2) {
        new HttpTexture__34366662(this, var1, var2).start();
    }
}

