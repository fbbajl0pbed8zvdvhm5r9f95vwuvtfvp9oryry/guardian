package net.minecraft.world.chunk.storage;

import java.io.IOException;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.storage.exception.SessionLockException;

public interface ChunkStorage {
    @Nullable
    WorldChunk loadChunk(WorldAccess worldAccess, int i, int j, Consumer<WorldChunk> consumer) throws IOException;

    @Nullable
    ProtoChunk loadProtoChunk(WorldAccess worldAccess, int i, int j, Consumer<ChunkAccess> consumer) throws IOException;

    void saveChunk(World world, ChunkAccess chunkAccess) throws IOException, SessionLockException;

    void saveEntities(BlockView blockView, WorldChunk worldChunk) throws IOException;

    void tick();

    void flush();

    boolean doesChunkExist(int i, int j);
}

