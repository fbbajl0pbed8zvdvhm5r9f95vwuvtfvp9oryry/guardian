package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3949 extends class_3945<class_3948> {
    public <C extends class_3845> boolean method_17539(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3948 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        if (random.nextInt(lvt5.field_19331 / 10) == 0) {
            int i = random.nextInt(16);
            int j = random.nextInt(random.nextInt(chunkGenerator.method_17026() - 8) + 8);
            int k = random.nextInt(16);
            if (j < iWorld.method_8483() || random.nextInt(lvt5.field_19331 / 8) == 0) {
                lvt6.method_17343(iWorld, chunkGenerator, random, blockPos.add(i, j, k), lvt7);
            }
        }

        return true;
    }
}

