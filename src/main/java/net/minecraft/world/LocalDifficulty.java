package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

public class LocalDifficulty {
    private final Difficulty base;
    private final float difficulty;

    public LocalDifficulty(Difficulty var1, long var2, long var4, float var6) {
        this.base = var1;
        this.difficulty = this.calculate(var1, var2, var4, var6);
    }

    @Environment(EnvType.CLIENT)
    public float get() {
        return this.difficulty;
    }

    public float getMultiplier() {
        if (this.difficulty < 2.0F) {
            return 0.0F;
        } else {
            return this.difficulty > 4.0F ? 1.0F : (this.difficulty - 2.0F) / 2.0F;
        }
    }

    private float calculate(Difficulty var1, long var2, long var4, float var6) {
        if (var1 == Difficulty.PEACEFUL) {
            return 0.0F;
        }

        boolean var7 = var1 == Difficulty.HARD;
        float var8 = 0.75F;
        float var9 = MathHelper.clamp(((float)var2 + -72000.0F) / 1440000.0F, 0.0F, 1.0F) * 0.25F;
        var8 += var9;
        float var10 = 0.0F;
        var10 += MathHelper.clamp((float)var4 / 3600000.0F, 0.0F, 1.0F) * (var7 ? 1.0F : 0.75F);
        var10 += MathHelper.clamp(var6 * 0.25F, 0.0F, var9);
        if (var1 == Difficulty.EASY) {
            var10 *= 0.5F;
        }

        var8 += var10;
        return var1.getId() * var8;
    }
}

