package net.minecraft.world.chunk;

import net.minecraft.world.World;

public interface ChunkStorage {
    Chunk loadChunk(World world, int x, int z);

    void writeChunk(World world, Chunk chunk);

    void writeEntities(World world, Chunk chunk);

    void method_3950();

    void save();
}

