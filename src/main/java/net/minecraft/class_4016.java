package net.minecraft;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.world.biome.Biome;

public class class_4016 implements class_4012<class_4013> {
    public void method_17723(
        Random random,
        class_3781 blockView,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        class_4013 lvt14
    ) {
        if (d > 1.75) {
            Biome.field_17594.method_17718(random, blockView, biome, i, j, k, d, blockState, blockState2, l, m, Biome.field_17585);
        } else if (d > -0.95) {
            Biome.field_17594.method_17718(random, blockView, biome, i, j, k, d, blockState, blockState2, l, m, Biome.field_17586);
        } else {
            Biome.field_17594.method_17718(random, blockView, biome, i, j, k, d, blockState, blockState2, l, m, Biome.field_17582);
        }
    }
}

