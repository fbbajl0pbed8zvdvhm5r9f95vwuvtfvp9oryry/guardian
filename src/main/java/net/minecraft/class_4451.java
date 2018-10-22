package net.minecraft;

import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

public class class_4451 extends class_4445 {
    @Override
    protected ChunkBlockStateStorage method_21302(
        class_3786 enum_, World world, ChunkGenerator<?> chunkGenerator, ChunkBlockStateStorage[] chunkBlockStateStorages, int i, int j
    ) {
        class_4441 iWorld = new class_4441(chunkBlockStateStorages, enum_.method_17053() * 2 + 1, enum_.method_17053() * 2 + 1, i, j, world);
        ChunkBlockStateStorage chunkBlockStateStorage = chunkBlockStateStorages[chunkBlockStateStorages.length / 2];
        chunkGenerator.method_17023(iWorld);
        chunkBlockStateStorage.method_16990(class_3786.MOBS_SPAWNED);
        return chunkBlockStateStorage;
    }
}

