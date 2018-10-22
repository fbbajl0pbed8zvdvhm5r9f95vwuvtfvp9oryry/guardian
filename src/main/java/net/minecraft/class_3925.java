package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3925 extends class_3945<class_3941> {
    public <C extends class_3845> boolean method_17510(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3941 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        int i = lvt5.field_19328;
        int j = lvt5.field_19329;
        int k = lvt5.field_19330;

        for (int l = 0; l < i; l++) {
            int m = random.nextInt(16);
            int n = random.nextInt(k) + random.nextInt(k) - k + j;
            int o = random.nextInt(16);
            BlockPos blockPos2 = blockPos.add(m, n, o);
            lvt6.method_17343(iWorld, chunkGenerator, random, blockPos2, lvt7);
        }

        return true;
    }
}

