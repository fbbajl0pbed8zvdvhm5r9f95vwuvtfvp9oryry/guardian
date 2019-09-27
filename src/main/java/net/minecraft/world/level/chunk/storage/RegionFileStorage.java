package net.minecraft.world.level.chunk.storage;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.ChunkPos;

public abstract class RegionFileStorage implements AutoCloseable {
    protected final Long2ObjectLinkedOpenHashMap<RegionFile> regionCache = new Long2ObjectLinkedOpenHashMap();
    private final File folder;

    protected RegionFileStorage(File file) {
        this.folder = file;
    }

    private RegionFile getRegionFile(ChunkPos chunkPos) throws IOException {
        long l = ChunkPos.asLong(chunkPos.getRegionX(), chunkPos.getRegionZ());
        RegionFile regionFile = (RegionFile)this.regionCache.getAndMoveToFirst(l);
        if (regionFile != null) {
            return regionFile;
        } else {
            if (this.regionCache.size() >= 256) {
                ((RegionFile)this.regionCache.removeLast()).close();
            }

            if (!this.folder.exists()) {
                this.folder.mkdirs();
            }

            File file = new File(this.folder, "r." + chunkPos.getRegionX() + "." + chunkPos.getRegionZ() + ".mca");
            RegionFile regionFile2 = new RegionFile(file, this.folder);
            this.regionCache.putAndMoveToFirst(l, regionFile2);
            return regionFile2;
        }
    }

    @Nullable
    public CompoundTag read(ChunkPos chunkPos) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);
        DataInputStream dataInputStream = regionFile.getChunkDataInputStream(chunkPos);
        Throwable var4 = null;

        CompoundTag var5;
        try {
            if (dataInputStream == null) {
                var5 = null;
                return var5;
            }

            var5 = NbtIo.read(dataInputStream);
        } catch (Throwable var15) {
            var4 = var15;
            throw var15;
        } finally {
            if (dataInputStream != null) {
                if (var4 != null) {
                    try {
                        dataInputStream.close();
                    } catch (Throwable var14) {
                        var4.addSuppressed(var14);
                    }
                } else {
                    dataInputStream.close();
                }
            }

        }

        return var5;
    }

    protected void write(ChunkPos chunkPos, CompoundTag compoundTag) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);
        DataOutputStream dataOutputStream = regionFile.getChunkDataOutputStream(chunkPos);
        Throwable var5 = null;

        try {
            NbtIo.write(compoundTag, (DataOutput)dataOutputStream);
        } catch (Throwable var14) {
            var5 = var14;
            throw var14;
        } finally {
            if (dataOutputStream != null) {
                if (var5 != null) {
                    try {
                        dataOutputStream.close();
                    } catch (Throwable var13) {
                        var5.addSuppressed(var13);
                    }
                } else {
                    dataOutputStream.close();
                }
            }

        }

    }

    public void close() throws IOException {
        ObjectIterator var1 = this.regionCache.values().iterator();

        while(var1.hasNext()) {
            RegionFile regionFile = (RegionFile)var1.next();
            regionFile.close();
        }

    }
}

