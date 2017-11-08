package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SmoothUtil {
    private double actualSum;
    private double smoothedSum;
    private double movementLatency;

    public double smooth(double d, double e) {
        this.actualSum += d;
        double f = this.actualSum - this.smoothedSum;
        double g = this.movementLatency + (f - this.movementLatency) * 0.5;
        double h = Math.signum(f);
        if (h * f > h * this.movementLatency) {
            f = g;
        }

        this.movementLatency = g;
        this.smoothedSum += f * e;
        return f * e;
    }

    public void reset() {
        this.actualSum = 0.0;
        this.smoothedSum = 0.0;
        this.movementLatency = 0.0;
    }
}

