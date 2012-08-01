package net.minecraft.world.chunk.storage;

import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;

public interface ChunkStorage {
    WorldChunk loadChunk(World world, int i, int j);

    void saveChunk(World world, WorldChunk worldChunk);

    void saveEntities(World world, WorldChunk worldChunk);

    void tick();

    void flush();
}

