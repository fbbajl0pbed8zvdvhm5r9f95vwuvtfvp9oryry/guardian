package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BaseFrustum {
    public float[][] homogeneousCoordinates = new float[16][16];
    public float[] projectionMatrix = new float[16];
    public float[] modelMatrix = new float[16];
    public float[] clipMatrix = new float[16];

    public boolean isInFrustum(double var1, double var3, double var5, double var7, double var9, double var11) {
        for (int var13 = 0; var13 < 6; var13++) {
            if (!(
                    this.homogeneousCoordinates[var13][0] * var1
                            + this.homogeneousCoordinates[var13][1] * var3
                            + this.homogeneousCoordinates[var13][2] * var5
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var7
                            + this.homogeneousCoordinates[var13][1] * var3
                            + this.homogeneousCoordinates[var13][2] * var5
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var1
                            + this.homogeneousCoordinates[var13][1] * var9
                            + this.homogeneousCoordinates[var13][2] * var5
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var7
                            + this.homogeneousCoordinates[var13][1] * var9
                            + this.homogeneousCoordinates[var13][2] * var5
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var1
                            + this.homogeneousCoordinates[var13][1] * var3
                            + this.homogeneousCoordinates[var13][2] * var11
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var7
                            + this.homogeneousCoordinates[var13][1] * var3
                            + this.homogeneousCoordinates[var13][2] * var11
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var1
                            + this.homogeneousCoordinates[var13][1] * var9
                            + this.homogeneousCoordinates[var13][2] * var11
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )
                && !(
                    this.homogeneousCoordinates[var13][0] * var7
                            + this.homogeneousCoordinates[var13][1] * var9
                            + this.homogeneousCoordinates[var13][2] * var11
                            + this.homogeneousCoordinates[var13][3]
                        > 0.0
                )) {
                return false;
            }
        }

        return true;
    }
}

