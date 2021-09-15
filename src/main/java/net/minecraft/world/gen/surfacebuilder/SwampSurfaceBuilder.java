package net.minecraft.world.gen.surfacebuilder;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.class_6557;
import net.minecraft.block.BlockState;
import net.minecraft.world.biome.Biome;

public class SwampSurfaceBuilder extends SurfaceBuilder<TernarySurfaceConfig> {
    public SwampSurfaceBuilder(Codec<TernarySurfaceConfig> codec) {
        super(codec);
    }

    public void generate(
        Random random,
        class_6557 lvt2,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        int m,
        long n,
        TernarySurfaceConfig ternarySurfaceConfig
    ) {
        double e = Biome.FOLIAGE_NOISE.sample(i * 0.25, j * 0.25, false);
        if (e > 0.0) {
            for (int o = k; o >= m; o--) {
                if (!lvt2.getState(o).isAir()) {
                    if (o == 62 && !lvt2.getState(o).isOf(blockState2.getBlock())) {
                        lvt2.method_38092(o, blockState2);
                    }
                    break;
                }
            }
        }

        SurfaceBuilder.DEFAULT.generate(random, lvt2, biome, i, j, k, d, blockState, blockState2, l, m, n, ternarySurfaceConfig);
    }
}

