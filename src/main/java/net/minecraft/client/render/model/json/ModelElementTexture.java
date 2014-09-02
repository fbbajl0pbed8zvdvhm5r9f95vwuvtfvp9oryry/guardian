package net.minecraft.client.render.model.json;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelElementTexture {
    public float[] uvs;
    public final int rotation;

    public ModelElementTexture(float[] var1, int var2) {
        this.uvs = var1;
        this.rotation = var2;
    }

    public float method_9999(int var1) {
        if (this.uvs == null) {
            throw new NullPointerException("uvs");
        }

        int var2 = this.getRotatedUVIndex(var1);
        return var2 != 0 && var2 != 1 ? this.uvs[2] : this.uvs[0];
    }

    public float method_10001(int var1) {
        if (this.uvs == null) {
            throw new NullPointerException("uvs");
        }

        int var2 = this.getRotatedUVIndex(var1);
        return var2 != 0 && var2 != 3 ? this.uvs[3] : this.uvs[1];
    }

    private int getRotatedUVIndex(int var1) {
        return (var1 + this.rotation / 90) % 4;
    }

    public int getDirectionIndex(int var1) {
        return (var1 + (4 - this.rotation / 90)) % 4;
    }

    public void setUvs(float[] var1) {
        if (this.uvs == null) {
            this.uvs = var1;
        }
    }
}

