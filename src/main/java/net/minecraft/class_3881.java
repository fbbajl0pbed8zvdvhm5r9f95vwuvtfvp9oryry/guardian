package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3881 extends class_3844<class_3882> {
    public boolean method_17397(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3882 lvt5) {
        int i = random.nextInt(5) - 3 + lvt5.field_19243;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(lvt5.field_19241.length);
            this.method_17398(lvt5.field_19241[k], lvt5.field_19242[k], iWorld, chunkGenerator, random, blockPos);
        }

        return true;
    }

    <FC extends class_3845> boolean method_17398(
        class_3844<FC> lvt1, class_3845 lvt2, IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos
    ) {
        return lvt1.method_17343(iWorld, chunkGenerator, random, blockPos, (FC)lvt2);
    }
}

