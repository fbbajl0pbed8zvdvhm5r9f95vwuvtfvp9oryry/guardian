package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3884 extends class_3844<class_3880> {
    public boolean method_17402(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3880 lvt5) {
        for (int i = 0; i < lvt5.field_19236.length; i++) {
            if (random.nextFloat() < lvt5.field_19238[i]) {
                return this.method_17403(lvt5.field_19236[i], lvt5.field_19237[i], iWorld, chunkGenerator, random, blockPos);
            }
        }

        return this.method_17403(lvt5.field_19239, lvt5.field_19240, iWorld, chunkGenerator, random, blockPos);
    }

    <FC extends class_3845> boolean method_17403(
        class_3844<FC> lvt1, class_3845 lvt2, IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos
    ) {
        return lvt1.method_17343(iWorld, chunkGenerator, random, blockPos, (FC)lvt2);
    }
}

