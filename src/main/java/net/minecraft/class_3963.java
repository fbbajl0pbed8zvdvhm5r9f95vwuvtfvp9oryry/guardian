package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3963 extends class_3945<class_3935> {
    public <C extends class_3845> boolean method_17553(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3935 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        for (int i = 0; i < random.nextInt(random.nextInt(lvt5.field_19316) + 1) + 1; i++) {
            int j = random.nextInt(16);
            int k = random.nextInt(120) + 4;
            int l = random.nextInt(16);
            lvt6.method_17343(iWorld, chunkGenerator, random, blockPos.add(j, k, l), lvt7);
        }

        return true;
    }
}

