package net.minecraft;

import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;

public class class_3960 extends class_3945<class_3940> {
    public <C extends class_3845> boolean method_17550(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3940 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        int i = random.nextInt(lvt5.field_19327 - lvt5.field_19326) + lvt5.field_19326;

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            int m = iWorld.method_16372(class_3804.class_3805.OCEAN_FLOOR_WG, blockPos.getX() + k, blockPos.getZ() + l);
            lvt6.method_17343(iWorld, chunkGenerator, random, new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l), lvt7);
        }

        return false;
    }
}

