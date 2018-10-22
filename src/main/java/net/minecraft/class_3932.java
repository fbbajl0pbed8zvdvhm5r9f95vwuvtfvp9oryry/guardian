package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3932 extends class_3945<class_3937> {
    public <C extends class_3845> boolean method_17517(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3937 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        int i = lvt5.field_19319;
        if (random.nextFloat() < lvt5.field_19320) {
            i += lvt5.field_19321;
        }

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            lvt6.method_17343(iWorld, chunkGenerator, random, iWorld.method_16373(class_3804.class_3805.MOTION_BLOCKING, blockPos.add(k, 0, l)), lvt7);
        }

        return true;
    }
}

