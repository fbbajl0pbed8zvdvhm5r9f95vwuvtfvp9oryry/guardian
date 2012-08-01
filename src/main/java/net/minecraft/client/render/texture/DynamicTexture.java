package net.minecraft.client.render.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DynamicTexture {
    public byte[] pixels = new byte[1024];
    public int sprite;
    public boolean anaglyph = false;
    public int copyTo = 0;
    public int replicate = 1;
    public int atlas = 0;

    public DynamicTexture(int var1) {
        this.sprite = var1;
    }

    public void tick() {
    }

    public void bind(TextureManager var1) {
        if (this.atlas == 0) {
            GL11.glBindTexture(3553, var1.load("/terrain.png"));
        } else if (this.atlas == 1) {
            GL11.glBindTexture(3553, var1.load("/gui/items.png"));
        }
    }
}

