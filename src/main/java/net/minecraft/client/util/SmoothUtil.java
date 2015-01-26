package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SmoothUtil {
    private float actualSum;
    private float smoothedSum;
    private float movementLatency;

    public float smooth(float f, float g) {
        this.actualSum += f;
        f = (this.actualSum - this.smoothedSum) * g;
        this.movementLatency = this.movementLatency + (f - this.movementLatency) * 0.5F;
        if (f > 0.0F && f > this.movementLatency || f < 0.0F && f < this.movementLatency) {
            f = this.movementLatency;
        }

        this.smoothedSum += f;
        return f;
    }

    public void reset() {
        this.actualSum = 0.0F;
        this.smoothedSum = 0.0F;
        this.movementLatency = 0.0F;
    }
}

