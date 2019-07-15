package net.minecraft.world.chunk;

import java.io.IOException;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_4983465;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.BlockView;

public abstract class ChunkSource implements C_4983465, AutoCloseable {
    @Nullable
    public WorldChunk m_0495449(int i, int j, boolean bl) {
        return (WorldChunk)this.getChunk(i, j, ChunkStatus.FULL_CHUNK, bl);
    }

    @Nullable
    public WorldChunk m_6628034(int i, int j) {
        return this.m_0495449(i, j, false);
    }

    @Nullable
    @Override
    public BlockView m_6525570(int i, int j) {
        return this.getChunk(i, j, ChunkStatus.EMPTY, false);
    }

    public boolean m_1631706(int i, int j) {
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

    public abstract C_5079592 m_4366730();

    public void m_2520307(boolean bl, boolean bl2) {
    }

    public void m_5359146(ChunkPos chunkPos, boolean bl) {
    }

    public boolean m_9814056(Entity entity) {
        return true;
    }

    public boolean m_2278037(ChunkPos chunkPos) {
        return true;
    }

    public boolean m_1740465(BlockPos blockPos) {
        return true;
    }
}

