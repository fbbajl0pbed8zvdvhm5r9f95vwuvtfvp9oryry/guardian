package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Sprite {
    public byte[] field_2152 = new byte[1024];
    public int field_2153;
    public boolean field_2154 = false;
    public int field_2155 = 0;
    public int field_2156 = 1;
    /**
     * {@code 0} for terrain.png, {@code 1} for /gui/items.png
     */
    public int type = 0;

    public Sprite(int var1) {
        this.field_2153 = var1;
    }

    public void method_1613() {
    }

    public void bind(TextureManager var1) {
        if (this.type == 0) {
            GL11.glBindTexture(3553, var1.getTextureFromPath("/terrain.png"));
        } else if (this.type == 1) {
            GL11.glBindTexture(3553, var1.getTextureFromPath("/gui/items.png"));
        }
    }
}

