package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.ChunkPos;

class AnvilChunkStorage__ChunkNbt {
    public final ChunkPos pos;
    public final NbtCompound data;

    public AnvilChunkStorage__ChunkNbt(ChunkPos var1, NbtCompound var2) {
        this.pos = var1;
        this.data = var2;
    }
}

