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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;

public class RegionFile {
    private static final byte[] BLOCK_BUFFER = new byte[4096];
    private final File file;
    private RandomAccessFile randomAccessFile;
    private final int[] chunkBlockInfo = new int[1024];
    private final int[] chunkSaveTimes = new int[1024];
    private List<Boolean> blockEmptyFlags;
    private int bytesWritten;
    private long lastModifiedTime;

    public RegionFile(File file) {
        this.file = file;
        this.bytesWritten = 0;

        try {
            if (file.exists()) {
                this.lastModifiedTime = file.lastModified();
            }

            this.randomAccessFile = new RandomAccessFile(file, "rw");
            if (this.randomAccessFile.length() < 4096L) {
                this.randomAccessFile.write(BLOCK_BUFFER);
                this.randomAccessFile.write(BLOCK_BUFFER);
                this.bytesWritten += 8192;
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
        } catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    @Nullable
    public synchronized DataInputStream getChunkInputStream(int i, int j) {
        if (this.isOutsideRegion(i, j)) {
            return null;
        }

        try {
            int k = this.getChunkBlockInfo(i, j);
            if (k == 0) {
                return null;
            } else {
                int l = k >> 8;
                int m = k & 0xFF;
                if (l + m > this.blockEmptyFlags.size()) {
                    return null;
                } else {
                    this.randomAccessFile.seek(l * 4096);
                    int n = this.randomAccessFile.readInt();
                    if (n > 4096 * m) {
                        return null;
                    } else if (n <= 0) {
                        return null;
                    } else {
                        byte b = this.randomAccessFile.readByte();
                        if (b == 1) {
                            byte[] bs = new byte[n - 1];
                            this.randomAccessFile.read(bs);
                            return new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(bs))));
                        } else if (b == 2) {
                            byte[] cs = new byte[n - 1];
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

    @Environment(EnvType.CLIENT)
    public boolean doesChunkExist(int i, int j) {
        if (this.isOutsideRegion(i, j)) {
            return false;
        }

        int k = this.getChunkBlockInfo(i, j);
        if (k == 0) {
            return false;
        }

        int l = k >> 8;
        int m = k & 0xFF;
        if (l + m > this.blockEmptyFlags.size()) {
            return false;
        }

        try {
            this.randomAccessFile.seek(l * 4096);
            int n = this.randomAccessFile.readInt();
            return n > 4096 * m ? false : n > 0;
        } catch (IOException iOException) {
            return false;
        }
    }

    @Nullable
    public DataOutputStream getChunkOutputStream(int i, int j) {
        return this.isOutsideRegion(i, j)
            ? null
            : new DataOutputStream(new BufferedOutputStream(new DeflaterOutputStream(new RegionFile.ChunkOutputStream(i, j))));
    }

    protected synchronized void writeChunkData(int i, int j, byte[] bs, int k) {
        try {
            int l = this.getChunkBlockInfo(i, j);
            int m = l >> 8;
            int n = l & 0xFF;
            int o = (k + 5) / 4096 + 1;
            if (o >= 256) {
                return;
            }

            if (m != 0 && n == o) {
                this.writeChunkData(m, bs, k);
            } else {
                for (int p = 0; p < n; p++) {
                    this.blockEmptyFlags.set(m + p, true);
                }

                int q = this.blockEmptyFlags.indexOf(true);
                int r = 0;
                if (q != -1) {
                    for (int s = q; s < this.blockEmptyFlags.size(); s++) {
                        if (r != 0) {
                            if (this.blockEmptyFlags.get(s)) {
                                r++;
                            } else {
                                r = 0;
                            }
                        } else if (this.blockEmptyFlags.get(s)) {
                            q = s;
                            r = 1;
                        }

                        if (r >= o) {
                            break;
                        }
                    }
                }

                if (r >= o) {
                    m = q;
                    this.writeChunkBlockInfo(i, j, m << 8 | o);

                    for (int t = 0; t < o; t++) {
                        this.blockEmptyFlags.set(m + t, false);
                    }

                    this.writeChunkData(m, bs, k);
                } else {
                    this.randomAccessFile.seek(this.randomAccessFile.length());
                    m = this.blockEmptyFlags.size();

                    for (int u = 0; u < o; u++) {
                        this.randomAccessFile.write(BLOCK_BUFFER);
                        this.blockEmptyFlags.add(false);
                    }

                    this.bytesWritten += 4096 * o;
                    this.writeChunkData(m, bs, k);
                    this.writeChunkBlockInfo(i, j, m << 8 | o);
                }
            }

            this.writeChunkSaveTime(i, j, (int)(Utils.getEpochMillis() / 1000L));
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

    private boolean isOutsideRegion(int i, int j) {
        return i < 0 || i >= 32 || j < 0 || j >= 32;
    }

    private int getChunkBlockInfo(int i, int j) {
        return this.chunkBlockInfo[i + j * 32];
    }

    public boolean hasChunkData(int i, int j) {
        return this.getChunkBlockInfo(i, j) != 0;
    }

    private void writeChunkBlockInfo(int i, int j, int k) throws IOException {
        this.chunkBlockInfo[i + j * 32] = k;
        this.randomAccessFile.seek((i + j * 32) * 4);
        this.randomAccessFile.writeInt(k);
    }

    private void writeChunkSaveTime(int i, int j, int k) throws IOException {
        this.chunkSaveTimes[i + j * 32] = k;
        this.randomAccessFile.seek(4096 + (i + j * 32) * 4);
        this.randomAccessFile.writeInt(k);
    }

    public void close() throws IOException {
        if (this.randomAccessFile != null) {
            this.randomAccessFile.close();
        }
    }

    class ChunkOutputStream extends ByteArrayOutputStream {
        private final int chunkX;
        private final int chunkZ;

        public ChunkOutputStream(int i, int j) {
            super(8096);
            this.chunkX = i;
            this.chunkZ = j;
        }

        @Override
        public void close() {
            RegionFile.this.writeChunkData(this.chunkX, this.chunkZ, this.buf, this.count);
        }
    }
}

