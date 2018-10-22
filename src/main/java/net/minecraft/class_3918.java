package net.minecraft;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.IWorld;

public class class_3918 extends class_3945<class_3933> {
    public <C extends class_3845> boolean method_17503(
        IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3933 lvt5, class_3844<C> lvt6, C lvt7
    ) {
        class_3781 blockView = iWorld.method_16351(blockPos);
        ChunkPos chunkPos = blockView.method_3920();
        BitSet bitSet = blockView.method_16991(lvt5.field_19313);

        for (int i = 0; i < bitSet.length(); i++) {
            if (bitSet.get(i) && random.nextFloat() < lvt5.field_19314) {
                int j = i & 15;
                int k = i >> 4 & 15;
                int l = i >> 8;
                lvt6.method_17343(iWorld, chunkGenerator, random, new BlockPos(chunkPos.getActualX() + j, l, chunkPos.getActualZ() + k), lvt7);
            }
        }

        return true;
    }
}

