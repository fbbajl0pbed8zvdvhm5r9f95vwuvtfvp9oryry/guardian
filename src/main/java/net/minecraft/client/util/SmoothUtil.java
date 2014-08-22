package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SmoothUtil {
    private float actualSum;
    private float smoothedSum;
    private float movementLatency;

    public float smooth(float var1, float var2) {
        this.actualSum += var1;
        var1 = (this.actualSum - this.smoothedSum) * var2;
        this.movementLatency = this.movementLatency + (var1 - this.movementLatency) * 0.5F;
        if (var1 > 0.0F && var1 > this.movementLatency || var1 < 0.0F && var1 < this.movementLatency) {
            var1 = this.movementLatency;
        }

        this.smoothedSum += var1;
        return var1;
    }

    public void reset() {
        this.actualSum = 0.0F;
        this.smoothedSum = 0.0F;
        this.movementLatency = 0.0F;
    }
}

