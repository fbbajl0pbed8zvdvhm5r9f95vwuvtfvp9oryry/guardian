package net.minecraft.world.storage;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.math.ChunkPos;

public abstract class RegionBasedStorage implements AutoCloseable {
    protected final Long2ObjectLinkedOpenHashMap<RegionFile> cachedRegionFiles = new Long2ObjectLinkedOpenHashMap<>();
    private final File directory;

    protected RegionBasedStorage(File directory) {
        this.directory = directory;
    }

    private RegionFile getRegionFile(ChunkPos pos) throws IOException {
        long l = ChunkPos.toLong(pos.getRegionX(), pos.getRegionZ());
        RegionFile regionFile = this.cachedRegionFiles.getAndMoveToFirst(l);
        if (regionFile != null) {
            return regionFile;
        }

        if (this.cachedRegionFiles.size() >= 256) {
            this.cachedRegionFiles.removeLast().close();
        }

        if (!this.directory.exists()) {
            this.directory.mkdirs();
        }

        File file = new File(this.directory, "r." + pos.getRegionX() + "." + pos.getRegionZ() + ".mca");
        RegionFile regionFile2 = new RegionFile(file);
        this.cachedRegionFiles.putAndMoveToFirst(l, regionFile2);
        return regionFile2;
    }

    @Nullable
    public CompoundTag getTagAt(ChunkPos pos) throws IOException {
        RegionFile regionFile = this.getRegionFile(pos);

        try (DataInputStream dataInputStream = regionFile.getChunkDataInputStream(pos)) {
            return dataInputStream == null ? null : NbtIo.read(dataInputStream);
        }
    }

    protected void setTagAt(ChunkPos pos, CompoundTag tag) throws IOException {
        RegionFile regionFile = this.getRegionFile(pos);

        try (DataOutputStream dataOutputStream = regionFile.getChunkDataOutputStream(pos)) {
            NbtIo.write(tag, dataOutputStream);
        }
    }

    @Override
    public void close() throws IOException {
        for (RegionFile regionFile : this.cachedRegionFiles.values()) {
            regionFile.close();
        }
    }
}

