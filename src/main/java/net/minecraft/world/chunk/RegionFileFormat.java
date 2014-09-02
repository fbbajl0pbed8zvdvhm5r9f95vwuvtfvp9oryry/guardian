package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.server.MinecraftServer;

public class RegionFileFormat {
    private static final byte[] BYTES = new byte[4096];
    private final File file;
    private RandomAccessFile fileBuffer;
    private final int[] sectorData = new int[1024];
    private final int[] saveTimes = new int[1024];
    private List field_9956;
    private int field_4773;
    private long lastModified;

    public RegionFileFormat(File var1) {
        this.file = var1;
        this.field_4773 = 0;

        try {
            if (var1.exists()) {
                this.lastModified = var1.lastModified();
            }

            this.fileBuffer = new RandomAccessFile(var1, "rw");
            if (this.fileBuffer.length() < 4096L) {
                for (int var2 = 0; var2 < 1024; var2++) {
                    this.fileBuffer.writeInt(0);
                }

                for (int var7 = 0; var7 < 1024; var7++) {
                    this.fileBuffer.writeInt(0);
                }

                this.field_4773 += 8192;
            }

            if ((this.fileBuffer.length() & 4095L) != 0L) {
                for (int var8 = 0; var8 < (this.fileBuffer.length() & 4095L); var8++) {
                    this.fileBuffer.write(0);
                }
            }

            int var9 = (int)this.fileBuffer.length() / 4096;
            this.field_9956 = Lists.newArrayListWithCapacity(var9);

            for (int var3 = 0; var3 < var9; var3++) {
                this.field_9956.add(true);
            }

            this.field_9956.set(0, false);
            this.field_9956.set(1, false);
            this.fileBuffer.seek(0L);

            for (int var10 = 0; var10 < 1024; var10++) {
                int var4 = this.fileBuffer.readInt();
                this.sectorData[var10] = var4;
                if (var4 != 0 && (var4 >> 8) + (var4 & 0xFF) <= this.field_9956.size()) {
                    for (int var5 = 0; var5 < (var4 & 0xFF); var5++) {
                        this.field_9956.set((var4 >> 8) + var5, false);
                    }
                }
            }

            for (int var11 = 0; var11 < 1024; var11++) {
                int var12 = this.fileBuffer.readInt();
                this.saveTimes[var11] = var12;
            }
        } catch (IOException var6) {
            var6.printStackTrace();
        }
    }

    public synchronized DataInputStream getChunkInputStream(int var1, int var2) {
        if (this.isOutsideRange(var1, var2)) {
            return null;
        }

        try {
            int var3 = this.getSectorData(var1, var2);
            if (var3 == 0) {
                return null;
            } else {
                int var4 = var3 >> 8;
                int var5 = var3 & 0xFF;
                if (var4 + var5 > this.field_9956.size()) {
                    return null;
                } else {
                    this.fileBuffer.seek(var4 * 4096);
                    int var6 = this.fileBuffer.readInt();
                    if (var6 > 4096 * var5) {
                        return null;
                    } else if (var6 <= 0) {
                        return null;
                    } else {
                        byte var7 = this.fileBuffer.readByte();
                        if (var7 == 1) {
                            byte[] var10 = new byte[var6 - 1];
                            this.fileBuffer.read(var10);
                            return new DataInputStream(new BufferedInputStream(new GZIPInputStream(new ByteArrayInputStream(var10))));
                        } else if (var7 == 2) {
                            byte[] var8 = new byte[var6 - 1];
                            this.fileBuffer.read(var8);
                            return new DataInputStream(new BufferedInputStream(new InflaterInputStream(new ByteArrayInputStream(var8))));
                        } else {
                            return null;
                        }
                    }
                }
            }
        } catch (IOException var9) {
            return null;
        }
    }

    public DataOutputStream getChunkOutputStream(int var1, int var2) {
        return this.isOutsideRange(var1, var2) ? null : new DataOutputStream(new DeflaterOutputStream(new class_1203(this, var1, var2)));
    }

    protected synchronized void writeChunk(int var1, int var2, byte[] var3, int var4) {
        try {
            int var5 = this.getSectorData(var1, var2);
            int var6 = var5 >> 8;
            int var7 = var5 & 0xFF;
            int var8 = (var4 + 5) / 4096 + 1;
            if (var8 >= 256) {
                return;
            }

            if (var6 != 0 && var7 == var8) {
                this.writeChunk(var6, var3, var4);
            } else {
                for (int var9 = 0; var9 < var7; var9++) {
                    this.field_9956.set(var6 + var9, true);
                }

                int var15 = this.field_9956.indexOf(true);
                int var10 = 0;
                if (var15 != -1) {
                    for (int var11 = var15; var11 < this.field_9956.size(); var11++) {
                        if (var10 != 0) {
                            if ((Boolean)this.field_9956.get(var11)) {
                                var10++;
                            } else {
                                var10 = 0;
                            }
                        } else if ((Boolean)this.field_9956.get(var11)) {
                            var15 = var11;
                            var10 = 1;
                        }

                        if (var10 >= var8) {
                            break;
                        }
                    }
                }

                if (var10 >= var8) {
                    var6 = var15;
                    this.writeSectorData(var1, var2, var6 << 8 | var8);

                    for (int var17 = 0; var17 < var8; var17++) {
                        this.field_9956.set(var6 + var17, false);
                    }

                    this.writeChunk(var6, var3, var4);
                } else {
                    this.fileBuffer.seek(this.fileBuffer.length());
                    var6 = this.field_9956.size();

                    for (int var16 = 0; var16 < var8; var16++) {
                        this.fileBuffer.write(BYTES);
                        this.field_9956.add(false);
                    }

                    this.field_4773 += 4096 * var8;
                    this.writeChunk(var6, var3, var4);
                    this.writeSectorData(var1, var2, var6 << 8 | var8);
                }
            }

            this.writeSaveTime(var1, var2, (int)(MinecraftServer.getTimeMillis() / 1000L));
        } catch (IOException var12) {
            var12.printStackTrace();
        }
    }

    private void writeChunk(int var1, byte[] var2, int var3) {
        this.fileBuffer.seek(var1 * 4096);
        this.fileBuffer.writeInt(var3 + 1);
        this.fileBuffer.writeByte(2);
        this.fileBuffer.write(var2, 0, var3);
    }

    private boolean isOutsideRange(int var1, int var2) {
        return var1 < 0 || var1 >= 32 || var2 < 0 || var2 >= 32;
    }

    private int getSectorData(int var1, int var2) {
        return this.sectorData[var1 + var2 * 32];
    }

    public boolean chunkExists(int var1, int var2) {
        return this.getSectorData(var1, var2) != 0;
    }

    private void writeSectorData(int var1, int var2, int var3) {
        this.sectorData[var1 + var2 * 32] = var3;
        this.fileBuffer.seek((var1 + var2 * 32) * 4);
        this.fileBuffer.writeInt(var3);
    }

    private void writeSaveTime(int var1, int var2, int var3) {
        this.saveTimes[var1 + var2 * 32] = var3;
        this.fileBuffer.seek(4096 + (var1 + var2 * 32) * 4);
        this.fileBuffer.writeInt(var3);
    }

    public void close() {
        if (this.fileBuffer != null) {
            this.fileBuffer.close();
        }
    }
}

