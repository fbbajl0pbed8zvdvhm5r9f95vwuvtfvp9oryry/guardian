package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3961 extends class_3945<class_3829> {
    public <C extends class_3845> boolean method_17551(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3829 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        if (random.nextFloat() < lvt5.field_19080) {
            int i = random.nextInt(16);
            int j = random.nextInt(lvt5.field_19083 - lvt5.field_19081) + lvt5.field_19082;
            int k = random.nextInt(16);
            lvt6.method_17343(iWorld, chunkGenerator, random, blockPos.add(i, j, k), lvt7);
        }

        return true;
    }
}

