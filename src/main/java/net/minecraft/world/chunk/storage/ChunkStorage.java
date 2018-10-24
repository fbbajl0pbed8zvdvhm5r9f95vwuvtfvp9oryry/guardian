package net.minecraft.world.chunk.storage;

import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.storage.exception.SessionLockException;

public interface ChunkStorage extends AutoCloseable {
    @Nullable
    ProtoChunk loadProtoChunk(WorldAccess worldAccess, int i, int j);

    void saveChunk(World world, ChunkAccess chunkAccess) throws IOException, SessionLockException;

    default boolean m_82924037() {
        return false;
    }

    void flush();

    @Override
    default void close() {
    }
}

