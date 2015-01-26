package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FrustumData {
    public float[][] frustum = new float[6][4];
    public float[] projectionMatrix = new float[16];
    public float[] modelMatrix = new float[16];
    public float[] clipMatrix = new float[16];

    private double discriminant(float[] fs, double d, double e, double f) {
        return fs[0] * d + fs[1] * e + fs[2] * f + fs[3];
    }

    public boolean contains(double d, double e, double f, double g, double h, double i) {
        for (int j = 0; j < 6; j++) {
            float[] fs = this.frustum[j];
            if (!(this.discriminant(fs, d, e, f) > 0.0)
                && !(this.discriminant(fs, g, e, f) > 0.0)
                && !(this.discriminant(fs, d, h, f) > 0.0)
                && !(this.discriminant(fs, g, h, f) > 0.0)
                && !(this.discriminant(fs, d, e, i) > 0.0)
                && !(this.discriminant(fs, g, e, i) > 0.0)
                && !(this.discriminant(fs, d, h, i) > 0.0)
                && !(this.discriminant(fs, g, h, i) > 0.0)) {
                return false;
            }
        }

        return true;
    }
}

