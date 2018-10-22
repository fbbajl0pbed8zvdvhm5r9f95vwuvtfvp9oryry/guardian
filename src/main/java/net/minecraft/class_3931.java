package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3931 extends class_3945<class_3831> {
    public <C extends class_3845> boolean method_17516(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3831 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        for (int i = 0; i < lvt5.field_19085; i++) {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = random.nextInt(random.nextInt(random.nextInt(lvt5.field_19088 - lvt5.field_19087) + lvt5.field_19086) + lvt5.field_19086);
            BlockPos blockPos2 = blockPos.add(j, l, k);
            lvt6.method_17343(iWorld, chunkGenerator, random, blockPos2, lvt7);
        }

        return true;
    }
}

