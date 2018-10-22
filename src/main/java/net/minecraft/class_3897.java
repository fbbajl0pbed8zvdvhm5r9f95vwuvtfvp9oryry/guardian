package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3897 extends class_3844<class_3896> {
    public boolean method_17416(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3896 lvt5) {
        int i = random.nextInt(lvt5.field_19253.length);
        return this.method_17417(lvt5.field_19253[i], lvt5.field_19254[i], iWorld, chunkGenerator, random, blockPos);
    }

    <FC extends class_3845> boolean method_17417(
        class_3844<FC> lvt1, class_3845 lvt2, IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos
    ) {
        return lvt1.method_17343(iWorld, chunkGenerator, random, blockPos, (FC)lvt2);
    }
}

