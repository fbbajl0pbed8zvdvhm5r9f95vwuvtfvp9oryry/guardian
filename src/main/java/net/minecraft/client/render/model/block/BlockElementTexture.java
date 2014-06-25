package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockElementTexture {
    public float[] coordinates;
    public final int rotation;

    public BlockElementTexture(float[] var1, int var2) {
        this.coordinates = var1;
        this.rotation = var2;
    }

    public float getU(int var1) {
        if (this.coordinates == null) {
            throw new NullPointerException("uvs");
        }

        int var2 = this.index(var1);
        return var2 != 0 && var2 != 1 ? this.coordinates[2] : this.coordinates[0];
    }

    public float getV(int var1) {
        if (this.coordinates == null) {
            throw new NullPointerException("uvs");
        }

        int var2 = this.index(var1);
        return var2 != 0 && var2 != 3 ? this.coordinates[3] : this.coordinates[1];
    }

    private int index(int var1) {
        return (var1 + this.rotation / 90) % 4;
    }

    public int reverseIndex(int var1) {
        return (var1 + (4 - this.rotation / 90)) % 4;
    }

    public void setCoordinates(float[] var1) {
        if (this.coordinates == null) {
            this.coordinates = var1;
        }
    }
}

