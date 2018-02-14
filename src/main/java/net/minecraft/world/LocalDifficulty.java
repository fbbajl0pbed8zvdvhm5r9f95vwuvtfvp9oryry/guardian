package net.minecraft.world;

import javax.annotation.concurrent.Immutable;
import net.minecraft.util.math.MathHelper;

@Immutable
public class LocalDifficulty {
    private final Difficulty base;
    private final float difficulty;

    public LocalDifficulty(Difficulty difficulty, long l, long m, float f) {
        this.base = difficulty;
        this.difficulty = this.calculate(difficulty, l, m, f);
    }

    public Difficulty getBase() {
        return this.base;
    }

    public float get() {
        return this.difficulty;
    }

    public boolean isGreaterThan(float f) {
        return this.difficulty > f;
    }

    public float getMultiplier() {
        if (this.difficulty < 2.0F) {
            return 0.0F;
        } else {
            return this.difficulty > 4.0F ? 1.0F : (this.difficulty - 2.0F) / 2.0F;
        }
    }

    private float calculate(Difficulty difficulty, long l, long m, float f) {
        if (difficulty == Difficulty.PEACEFUL) {
            return 0.0F;
        }

        boolean bl = difficulty == Difficulty.HARD;
        float g = 0.75F;
        float h = MathHelper.clamp(((float)l + -72000.0F) / 1440000.0F, 0.0F, 1.0F) * 0.25F;
        g += h;
        float i = 0.0F;
        i += MathHelper.clamp((float)m / 3600000.0F, 0.0F, 1.0F) * (bl ? 1.0F : 0.75F);
        i += MathHelper.clamp(f * 0.25F, 0.0F, h);
        if (difficulty == Difficulty.EASY) {
            i *= 0.5F;
        }

        g += i;
        return difficulty.getId() * g;
    }
}

