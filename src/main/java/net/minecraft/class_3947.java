package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3947 extends class_3945<class_3934> {
    public <C extends class_3845> boolean method_17538(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3934 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        if (random.nextFloat() < 1.0F / lvt5.field_19315) {
            int i = random.nextInt(8) + 4;
            int j = random.nextInt(8) + 4;
            BlockPos blockPos2 = iWorld.method_16373(class_3804.class_3805.MOTION_BLOCKING, blockPos.add(i, 0, j));
            lvt6.method_17343(iWorld, chunkGenerator, random, blockPos2, lvt7);
        }

        return true;
    }
}

