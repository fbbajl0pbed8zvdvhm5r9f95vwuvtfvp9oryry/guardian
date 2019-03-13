package net.minecraft.world.chunk.storage;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.math.ChunkPos;

public abstract class RegionIo implements AutoCloseable {
    protected final Long2ObjectLinkedOpenHashMap<RegionFile> f_4219770 = new Long2ObjectLinkedOpenHashMap<>();
    private final File f_9023216;

    protected RegionIo(File file) {
        this.f_9023216 = file;
    }

    private RegionFile getRegionFile(ChunkPos chunkPos) throws IOException {
        long l = ChunkPos.toLong(chunkPos.getRegionX(), chunkPos.getRegionZ());
        RegionFile regionFile = this.f_4219770.getAndMoveToFirst(l);
        if (regionFile != null) {
            return regionFile;
        }

        if (this.f_4219770.size() >= 256) {
            this.f_4219770.removeLast();
        }

        if (!this.f_9023216.exists()) {
            this.f_9023216.mkdirs();
        }

        File file = new File(this.f_9023216, "r." + chunkPos.getRegionX() + "." + chunkPos.getRegionZ() + ".mca");
        RegionFile regionFile2 = new RegionFile(file);
        this.f_4219770.putAndMoveToFirst(l, regionFile2);
        return regionFile2;
    }

    @Nullable
    public NbtCompound m_3127405(ChunkPos chunkPos) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);

        NbtCompound nbtCompound;
        try (DataInputStream dataInputStream = regionFile.getChunkInputStream(chunkPos)) {
            if (dataInputStream == null) {
                return null;
            }

            nbtCompound = NbtIo.read(dataInputStream);
        }

        return nbtCompound;
    }

    protected void m_2859614(ChunkPos chunkPos, NbtCompound nbtCompound) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);

        try (DataOutputStream dataOutputStream = regionFile.getChunkOutputStream(chunkPos)) {
            NbtIo.write(nbtCompound, dataOutputStream);
        }
    }

    @Override
    public void close() throws IOException {
        for (RegionFile regionFile : this.f_4219770.values()) {
            regionFile.close();
        }
    }
}

