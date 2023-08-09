package net.minecraft.util.valueproviders;

import java.util.Arrays;
import net.minecraft.util.RandomSource;

public class MultipliedFloats implements SampledFloat {
    private final SampledFloat[] values;

    public MultipliedFloats(SampledFloat... sampledFloats) {
        this.values = sampledFloats;
    }

    public float sample(RandomSource randomSource) {
        float f = 1.0F;
        SampledFloat[] var3 = this.values;
        int var4 = var3.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            SampledFloat sampledFloat = var3[var5];
            f *= sampledFloat.sample(randomSource);
        }

        return f;
    }

    public String toString() {
        return "MultipliedFloats" + Arrays.toString(this.values);
    }
}

