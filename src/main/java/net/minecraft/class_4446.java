package net.minecraft;

import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

public class class_4446 extends class_4445 {
    @Override
    protected ChunkBlockStateStorage method_21302(
        class_3786 enum_, World world, ChunkGenerator<?> chunkGenerator, ChunkBlockStateStorage[] chunkBlockStateStorages, int i, int j
    ) {
        chunkGenerator.method_17018(new class_4441(chunkBlockStateStorages, enum_.method_17053() * 2 + 1, enum_.method_17053() * 2 + 1, i, j, world));
        ChunkBlockStateStorage chunkBlockStateStorage = chunkBlockStateStorages[chunkBlockStateStorages.length / 2];
        chunkBlockStateStorage.method_16990(class_3786.DECORATED);
        return chunkBlockStateStorage;
    }
}

