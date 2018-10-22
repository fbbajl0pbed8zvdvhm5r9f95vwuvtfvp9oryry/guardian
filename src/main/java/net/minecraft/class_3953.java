package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.biome.Biome;

public class class_3953 extends class_3945<class_3832> {
    public <C extends class_3845> boolean method_17542(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3832 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        double d = Biome.FOLIAGE_NOISE.noise(blockPos.getX() / 200.0, blockPos.getZ() / 200.0);
        int i = d < lvt5.field_19089 ? lvt5.field_19090 : lvt5.field_19091;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            int m = iWorld.method_16373(class_3804.class_3805.MOTION_BLOCKING, blockPos.add(k, 0, l)).getY() + 32;
            if (m > 0) {
                int n = random.nextInt(m);
                lvt6.method_17343(iWorld, chunkGenerator, random, blockPos.add(k, n, l), lvt7);
            }
        }

        return true;
    }
}

