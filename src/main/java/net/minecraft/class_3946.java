package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3946 extends class_3945<class_3935> {
    public <C extends class_3845> boolean method_17537(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3935 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        int i = random.nextInt(lvt5.field_19316);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            BlockPos blockPos2 = iWorld.method_16373(class_3804.class_3805.MOTION_BLOCKING, blockPos.add(k, 0, l));
            lvt6.method_17343(iWorld, chunkGenerator, random, blockPos2, lvt7);
        }

        return true;
    }
}

