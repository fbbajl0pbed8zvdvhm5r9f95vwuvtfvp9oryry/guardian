package net.minecraft.world.level.chunk.storage;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.util.ExceptionCollector;
import net.minecraft.world.level.ChunkPos;

public final class RegionFileStorage implements AutoCloseable {
    public static final String ANVIL_EXTENSION = ".mca";
    private static final int MAX_CACHE_SIZE = 256;
    private final Long2ObjectLinkedOpenHashMap<RegionFile> regionCache = new Long2ObjectLinkedOpenHashMap();
    private final Path folder;
    private final boolean sync;

    RegionFileStorage(Path path, boolean bl) {
        this.folder = path;
        this.sync = bl;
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

            FileUtil.createDirectoriesSafe(this.folder);
            Path var10000 = this.folder;
            int var10001 = chunkPos.getRegionX();
            Path path = var10000.resolve("r." + var10001 + "." + chunkPos.getRegionZ() + ".mca");
            RegionFile regionFile2 = new RegionFile(path, this.folder, this.sync);
            this.regionCache.putAndMoveToFirst(l, regionFile2);
            return regionFile2;
        }
    }

    @Nullable
    public CompoundTag read(ChunkPos chunkPos) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);
        DataInputStream dataInputStream = regionFile.getChunkDataInputStream(chunkPos);

        CompoundTag var4;
        label43: {
            try {
                if (dataInputStream == null) {
                    var4 = null;
                    break label43;
                }

                var4 = NbtIo.read((DataInput)dataInputStream);
            } catch (Throwable var7) {
                if (dataInputStream != null) {
                    try {
                        dataInputStream.close();
                    } catch (Throwable var6) {
                        var7.addSuppressed(var6);
                    }
                }

                throw var7;
            }

            if (dataInputStream != null) {
                dataInputStream.close();
            }

            return var4;
        }

        if (dataInputStream != null) {
            dataInputStream.close();
        }

        return var4;
    }

    public void scanChunk(ChunkPos chunkPos, StreamTagVisitor streamTagVisitor) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);
        DataInputStream dataInputStream = regionFile.getChunkDataInputStream(chunkPos);

        try {
            if (dataInputStream != null) {
                NbtIo.parse(dataInputStream, streamTagVisitor, NbtAccounter.unlimitedHeap());
            }
        } catch (Throwable var8) {
            if (dataInputStream != null) {
                try {
                    dataInputStream.close();
                } catch (Throwable var7) {
                    var8.addSuppressed(var7);
                }
            }

            throw var8;
        }

        if (dataInputStream != null) {
            dataInputStream.close();
        }

    }

    protected void write(ChunkPos chunkPos, @Nullable CompoundTag compoundTag) throws IOException {
        RegionFile regionFile = this.getRegionFile(chunkPos);
        if (compoundTag == null) {
            regionFile.clear(chunkPos);
        } else {
            DataOutputStream dataOutputStream = regionFile.getChunkDataOutputStream(chunkPos);

            try {
                NbtIo.write(compoundTag, (DataOutput)dataOutputStream);
            } catch (Throwable var8) {
                if (dataOutputStream != null) {
                    try {
                        dataOutputStream.close();
                    } catch (Throwable var7) {
                        var8.addSuppressed(var7);
                    }
                }

                throw var8;
            }

            if (dataOutputStream != null) {
                dataOutputStream.close();
            }
        }

    }

    public void close() throws IOException {
        ExceptionCollector<IOException> exceptionCollector = new ExceptionCollector();
        ObjectIterator var2 = this.regionCache.values().iterator();

        while(var2.hasNext()) {
            RegionFile regionFile = (RegionFile)var2.next();

            try {
                regionFile.close();
            } catch (IOException var5) {
                exceptionCollector.add(var5);
            }
        }

        exceptionCollector.throwIfPresent();
    }

    public void flush() throws IOException {
        ObjectIterator var1 = this.regionCache.values().iterator();

        while(var1.hasNext()) {
            RegionFile regionFile = (RegionFile)var1.next();
            regionFile.flush();
        }

    }
}

