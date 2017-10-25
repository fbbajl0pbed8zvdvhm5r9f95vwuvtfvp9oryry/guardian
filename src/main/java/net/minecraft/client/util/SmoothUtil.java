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
        d = (this.actualSum - this.smoothedSum) * e;
        this.movementLatency = this.movementLatency + (d - this.movementLatency) * 0.5;
        if (d > 0.0 && d > this.movementLatency || d < 0.0 && d < this.movementLatency) {
            d = this.movementLatency;
        }

        this.smoothedSum += d;
        return d;
    }

    public void reset() {
        this.actualSum = 0.0;
        this.smoothedSum = 0.0;
        this.movementLatency = 0.0;
    }
}

