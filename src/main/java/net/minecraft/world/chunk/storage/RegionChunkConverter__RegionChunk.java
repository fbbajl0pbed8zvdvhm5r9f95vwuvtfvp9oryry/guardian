package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NbtList;

public class RegionChunkConverter__RegionChunk {
    public long lastUpdate;
    public boolean terrainPopulated;
    public byte[] heightMap;
    public AlphaChunkDataArray blockLight;
    public AlphaChunkDataArray skyLight;
    public AlphaChunkDataArray data;
    public byte[] blocks;
    public NbtList entities;
    public NbtList blockEntities;
    public NbtList scheduledTicks;
    public final int chunkX;
    public final int chunkZ;

    public RegionChunkConverter__RegionChunk(int var1, int var2) {
        this.chunkX = var1;
        this.chunkZ = var2;
    }
}

