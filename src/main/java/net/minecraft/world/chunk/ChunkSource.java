package net.minecraft.world.chunk;

import java.io.IOException;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_23010493;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;

public abstract class ChunkSource implements C_23010493, AutoCloseable {
    @Nullable
    public WorldChunk m_67323892(int i, int j, boolean bl) {
        return (WorldChunk)this.getChunk(i, j, ChunkStatus.FULL_CHUNK, bl);
    }

    @Nullable
    public WorldChunk m_52120779(int i, int j) {
        return this.m_67323892(i, j, false);
    }

    @Nullable
    @Override
    public BlockView m_16648713(int i, int j) {
        return this.getChunk(i, j, ChunkStatus.EMPTY, false);
    }

    public boolean m_78010890(int i, int j) {
        return this.getChunk(i, j, ChunkStatus.FULL_CHUNK, false) != null;
    }

    @Nullable
    public abstract ChunkAccess getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl);

    @Environment(EnvType.CLIENT)
    public abstract void tick(BooleanSupplier booleanSupplier);

    public abstract String getDebugInfo();

    public abstract AbstractChunkGenerator<?> getGenerator();

    @Override
    public void close() throws IOException {
    }

    public abstract C_04050123 m_42492483();

    public void m_31486492(boolean bl, boolean bl2) {
    }

    public void m_51642709(ChunkPos chunkPos, boolean bl) {
    }

    public boolean m_58065033(Entity entity) {
        return true;
    }

    public boolean m_15297547(ChunkPos chunkPos) {
        return true;
    }

    public boolean m_08795432(BlockPos blockPos) {
        return true;
    }
}

