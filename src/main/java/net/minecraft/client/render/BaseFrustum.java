package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BaseFrustum {
    public float[][] homogeneousCoordinates = new float[6][4];
    public float[] projectionMatrix = new float[16];
    public float[] modelMatrix = new float[16];
    public float[] clipMatrix = new float[16];

    private double multiply(float[] var1, double var2, double var4, double var6) {
        return var1[0] * var2 + var1[1] * var4 + var1[2] * var6 + var1[3];
    }

    public boolean isInFrustum(double var1, double var3, double var5, double var7, double var9, double var11) {
        for (int var13 = 0; var13 < 6; var13++) {
            float[] var14 = this.homogeneousCoordinates[var13];
            if (!(this.multiply(var14, var1, var3, var5) > 0.0)
                && !(this.multiply(var14, var7, var3, var5) > 0.0)
                && !(this.multiply(var14, var1, var9, var5) > 0.0)
                && !(this.multiply(var14, var7, var9, var5) > 0.0)
                && !(this.multiply(var14, var1, var3, var11) > 0.0)
                && !(this.multiply(var14, var7, var3, var11) > 0.0)
                && !(this.multiply(var14, var1, var9, var11) > 0.0)
                && !(this.multiply(var14, var7, var9, var11) > 0.0)) {
                return false;
            }
        }

        return true;
    }
}

