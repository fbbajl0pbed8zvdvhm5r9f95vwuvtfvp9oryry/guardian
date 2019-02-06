package net.minecraft.world.chunk.storage;

import com.google.common.collect.Lists;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import javax.annotation.Nullable;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;

public class RegionFile implements AutoCloseable {
    private static final byte[] BLOCK_BUFFER = new byte[4096];
    private final RandomAccessFile randomAccessFile;
    private final int[] chunkBlockInfo = new int[1024];
    private final int[] chunkSaveTimes = new int[1024];
    private final List<Boolean> blockEmptyFlags;

    public RegionFile(File file) throws IOException {
        this.randomAccessFile = new RandomAccessFile(file, "rw");
        if (this.randomAccessFile.length() < 4096L) {
            this.randomAccessFile.write(BLOCK_BUFFER);
            this.randomAccessFile.write(BLOCK_BUFFER);
        }

        if ((this.randomAccessFile.length() & 4095L) != 0L) {
            for (int i = 0; i < (this.randomAccessFile.length() & 4095L); i++) {
                this.randomAccessFile.write(0);
            }
        }

        int j = (int)this.randomAccessFile.length() / 4096;
        this.blockEmptyFlags = Lists.newArrayListWithCapacity(j);

        for (int k = 0; k < j; k++) {
            this.blockEmptyFlags.add(true);
        }

        this.blockEmptyFlags.set(0, false);
        this.blockEmptyFlags.set(1, false);
        this.randomAccessFile.seek(0L);

        for (int l = 0; l < 1024; l++) {
            int m = this.randomAccessFile.readInt();
            this.chunkBlockInfo[l] = m;
            if (m != 0 && (m >> 8) + (m & 0xFF) <= this.blockEmptyFlags.size()) {
                for (int n = 0; n < (m & 0xFF); n++) {
                    this.blockEmptyFlags.set((m >> 8) + n, false);
                }
            }
        }

        for (int o = 0; o < 1024; o++) {
            int p = this.randomAccessFile.readInt();
            this.chunkSaveTimes[o] = p;
        }
    }

    @Nullable
    public synchronized DataInputStream getChunkInputStream(ChunkPos chunkPos) {
        try {
            int i = this.getChunkBlockInfo(chunkPos);
            if (i == 0) {
                return null;
            } else {
                int j = i >> 8;
                int k = i & 0xFF;
                if (j + k > this.blockEmptyFlags.size()) {
                    return null;
                } else {
                    this.randomAccessFile.seek(j * 4096);
                    int l = this.randomAccessFile.readInt();
                    if (l > 4096 * k) {
                        return null;
                    } else if (l <= 0) {
                        return null;
                    } else {
                        byte b = this.randomAccessFile.readByte();
                        if (b == 1) {
                            byte[] bs = new byte[l - 1];
                            this.randomAccessFile.read(bs);
                            return new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(bs))));
                        } else if (b == 2) {
                            byte[] cs = new byte[l - 1];
                            this.randomAccessFile.read(cs);
                            return new DataInputStream(new BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(cs))));
                        } else {
                            return null;
                        }
                    }
                }
            }
        } catch (IOException iOException) {
            return null;
        }
    }

    public boolean doesChunkExist(ChunkPos chunkPos) {
        int i = this.getChunkBlockInfo(chunkPos);
        if (i == 0) {
            return false;
        }

        int j = i >> 8;
        int k = i & 0xFF;
        if (j + k > this.blockEmptyFlags.size()) {
            return false;
        }

        try {
            this.randomAccessFile.seek(j * 4096);
            int l = this.randomAccessFile.readInt();
            return l > 4096 * k ? false : l > 0;
        } catch (IOException iOException) {
            return false;
        }
    }

    public DataOutputStream getChunkOutputStream(ChunkPos chunkPos) {
        return new DataOutputStream(new BufferedOutputStream(new DeflaterOutputStream(new RegionFile.ChunkOutputStream(chunkPos))));
    }

    protected synchronized void writeChunkData(ChunkPos chunkPos, byte[] bs, int i) {
        try {
            int j = this.getChunkBlockInfo(chunkPos);
            int k = j >> 8;
            int l = j & 0xFF;
            int m = (i + 5) / 4096 + 1;
            if (m >= 256) {
                throw new RuntimeException(String.format("Too big to save, %d > 1048576", i));
            }

            if (k != 0 && l == m) {
                this.writeChunkData(k, bs, i);
            } else {
                for (int n = 0; n < l; n++) {
                    this.blockEmptyFlags.set(k + n, true);
                }

                int o = this.blockEmptyFlags.indexOf(true);
                int p = 0;
                if (o != -1) {
                    for (int q = o; q < this.blockEmptyFlags.size(); q++) {
                        if (p != 0) {
                            if (this.blockEmptyFlags.get(q)) {
                                p++;
                            } else {
                                p = 0;
                            }
                        } else if (this.blockEmptyFlags.get(q)) {
                            o = q;
                            p = 1;
                        }

                        if (p >= m) {
                            break;
                        }
                    }
                }

                if (p >= m) {
                    k = o;
                    this.writeChunkBlockInfo(chunkPos, k << 8 | m);

                    for (int r = 0; r < m; r++) {
                        this.blockEmptyFlags.set(k + r, false);
                    }

                    this.writeChunkData(k, bs, i);
                } else {
                    this.randomAccessFile.seek(this.randomAccessFile.length());
                    k = this.blockEmptyFlags.size();

                    for (int s = 0; s < m; s++) {
                        this.randomAccessFile.write(BLOCK_BUFFER);
                        this.blockEmptyFlags.add(false);
                    }

                    this.writeChunkData(k, bs, i);
                    this.writeChunkBlockInfo(chunkPos, k << 8 | m);
                }
            }

            this.writeChunkSaveTime(chunkPos, (int)(Utils.getEpochMillis() / 1000L));
        } catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    private void writeChunkData(int i, byte[] bs, int j) throws IOException {
        this.randomAccessFile.seek(i * 4096);
        this.randomAccessFile.writeInt(j + 1);
        this.randomAccessFile.writeByte(2);
        this.randomAccessFile.write(bs, 0, j);
    }

    private int getChunkBlockInfo(ChunkPos chunkPos) {
        return this.chunkBlockInfo[this.m_70852743(chunkPos)];
    }

    public boolean hasChunkData(ChunkPos chunkPos) {
        return this.getChunkBlockInfo(chunkPos) != 0;
    }

    private void writeChunkBlockInfo(ChunkPos chunkPos, int i) throws IOException {
        int j = this.m_70852743(chunkPos);
        this.chunkBlockInfo[j] = i;
        this.randomAccessFile.seek(j * 4);
        this.randomAccessFile.writeInt(i);
    }

    private int m_70852743(ChunkPos chunkPos) {
        return chunkPos.getRegionLocalX() + chunkPos.getRegionLocalZ() * 32;
    }

    private void writeChunkSaveTime(ChunkPos chunkPos, int i) throws IOException {
        int j = this.m_70852743(chunkPos);
        this.chunkSaveTimes[j] = i;
        this.randomAccessFile.seek(4096 + j * 4);
        this.randomAccessFile.writeInt(i);
    }

    @Override
    public void close() throws IOException {
        this.randomAccessFile.close();
    }

    class ChunkOutputStream extends ByteArrayOutputStream {
        private final ChunkPos f_33976652;

        public ChunkOutputStream(ChunkPos chunkPos) {
            super(8096);
            this.f_33976652 = chunkPos;
        }

        @Override
        public void close() {
            RegionFile.this.writeChunkData(this.f_33976652, this.buf, this.count);
        }
    }
}

