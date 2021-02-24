package net.minecraft;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.carver.Carver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_5870 extends Carver<class_5869> {
    private static final Logger field_29052 = LogManager.getLogger();

    public class_5870(Codec<class_5869> codec) {
        super(codec);
    }

    public boolean shouldCarve(class_5869 probabilityConfig, Random random) {
        return random.nextFloat() <= probabilityConfig.probability;
    }

    public boolean carve(
        class_5873 lvt1, class_5869 probabilityConfig, Chunk chunk, Function<BlockPos, Biome> function, Random random, int i, ChunkPos chunkPos, BitSet bitSet
    ) {
        int j = (this.getBranchFactor() * 2 - 1) * 16;
        double d = chunkPos.method_33939(random.nextInt(16));
        int k = this.method_33963(lvt1, probabilityConfig, random);
        double e = chunkPos.method_33941(random.nextInt(16));
        float f = random.nextFloat() * (float) (Math.PI * 2);
        float g = probabilityConfig.method_33953().method_33920(random);
        double h = probabilityConfig.method_33951().getValue(random);
        float l = probabilityConfig.method_33954().method_33920(random);
        int m = (int)(j * probabilityConfig.method_33952().method_33920(random));
        int n = 0;
        this.method_33961(lvt1, probabilityConfig, chunk, function, random.nextLong(), i, d, k, e, l, f, g, 0, m, h, bitSet);
        return true;
    }

    private void method_33961(
        class_5873 lvt1,
        class_5869 probabilityConfig,
        Chunk chunk,
        Function<BlockPos, Biome> function,
        long l,
        int i,
        double d,
        double e,
        double f,
        float g,
        float h,
        float j,
        int k,
        int m,
        double n,
        BitSet bitSet
    ) {
        Random random = new Random(l);
        float[] fs = this.method_33966(lvt1, probabilityConfig, random);
        float o = 0.0F;
        float p = 0.0F;

        for (int q = k; q < m; q++) {
            double r = 1.5 + MathHelper.sin(q * (float) Math.PI / m) * g;
            double s = r * n;
            r *= probabilityConfig.method_33956().method_33920(random);
            s = this.method_33960(probabilityConfig, random, s, m, q);
            float t = MathHelper.cos(j);
            float u = MathHelper.sin(j);
            d += MathHelper.cos(h) * t;
            e += u;
            f += MathHelper.sin(h) * t;
            j *= 0.7F;
            j += p * 0.05F;
            h += o * 0.05F;
            p *= 0.8F;
            o *= 0.5F;
            p += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            o += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (random.nextInt(4) != 0) {
                if (!method_33976(chunk.getPos(), d, f, q, m, g)) {
                    return;
                }

                this.method_33978(
                    lvt1,
                    probabilityConfig,
                    chunk,
                    function,
                    l,
                    i,
                    d,
                    e,
                    f,
                    r,
                    s,
                    bitSet,
                    (lvt2, dx, ex, fx, ix) -> this.method_33964(lvt2, fs, dx, ex, fx, ix)
                );
            }
        }
    }

    private int method_33963(class_5873 lvt1, class_5869 probabilityConfig, Random random) {
        int i = probabilityConfig.method_33947().getY(lvt1);
        int j = probabilityConfig.method_33950().getY(lvt1);
        if (i >= j) {
            field_29052.warn("Empty carver: {} [{}-{}]", this, i, j);
            return i;
        } else {
            return MathHelper.nextBetween(random, i, j);
        }
    }

    private float[] method_33966(class_5873 lvt1, class_5869 probabilityConfig, Random random) {
        int i = lvt1.getMaxY();
        float[] fs = new float[i];
        float f = 1.0F;

        for (int j = 0; j < i; j++) {
            if (j == 0 || random.nextInt(probabilityConfig.method_33955()) == 0) {
                f = 1.0F + random.nextFloat() * random.nextFloat();
            }

            fs[j] = f * f;
        }

        return fs;
    }

    private double method_33960(class_5869 probabilityConfig, Random random, double d, float f, float g) {
        float h = 1.0F - MathHelper.abs(0.5F - g / f) * 2.0F;
        float i = probabilityConfig.method_33957() + probabilityConfig.method_33958() * h;
        return i * d * MathHelper.nextBetween(random, 0.75F, 1.0F);
    }

    private boolean method_33964(class_5873 lvt1, float[] fs, double d, double e, double f, int i) {
        int j = i - lvt1.getMinY();
        return (d * d + f * f) * fs[j - 1] + e * e / 6.0 >= 1.0;
    }
}

