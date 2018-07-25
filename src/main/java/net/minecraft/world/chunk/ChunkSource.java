package net.minecraft.world.chunk;

import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;

public interface ChunkSource extends AutoCloseable {
    @Nullable
    WorldChunk getChunk(int i, int j, boolean bl, boolean bl2);

    @Nullable
    default ChunkAccess getChunkForWorldGen(int i, int j, boolean bl) {
        WorldChunk worldChunk = this.getChunk(i, j, true, false);
        if (worldChunk == null && bl) {
            throw new UnsupportedOperationException("Could not create an empty chunk");
        } else {
            return worldChunk;
        }
    }

    boolean tick(BooleanSupplier booleanSupplier);

    String getDebugInfo();

    ChunkGenerator<?> getGenerator();

    @Override
    default void close() {
    }
}

