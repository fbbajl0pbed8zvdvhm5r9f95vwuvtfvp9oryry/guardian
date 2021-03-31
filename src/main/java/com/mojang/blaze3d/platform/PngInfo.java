package com.mojang.blaze3d.platform;

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.SeekableByteChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.stb.STBIEOFCallback;
import org.lwjgl.stb.STBIIOCallbacks;
import org.lwjgl.stb.STBIReadCallback;
import org.lwjgl.stb.STBISkipCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class PngInfo {
    public final int width;
    public final int height;

    public PngInfo(String string, InputStream inputStream) throws IOException {
        MemoryStack memoryStack = MemoryStack.stackPush();
        Throwable var4 = null;

        try {
            StbReader stbReader = createCallbacks(inputStream);
            Throwable var6 = null;

            try {
                stbReader.getClass();
                STBIReadCallback sTBIReadCallback = STBIReadCallback.create(stbReader::read);
                Throwable var8 = null;

                try {
                    stbReader.getClass();
                    STBISkipCallback sTBISkipCallback = STBISkipCallback.create(stbReader::skip);
                    Throwable var10 = null;

                    try {
                        stbReader.getClass();
                        STBIEOFCallback sTBIEOFCallback = STBIEOFCallback.create(stbReader::eof);
                        Throwable var12 = null;

                        try {
                            STBIIOCallbacks sTBIIOCallbacks = STBIIOCallbacks.mallocStack(memoryStack);
                            sTBIIOCallbacks.read(sTBIReadCallback);
                            sTBIIOCallbacks.skip(sTBISkipCallback);
                            sTBIIOCallbacks.eof(sTBIEOFCallback);
                            IntBuffer intBuffer = memoryStack.mallocInt(1);
                            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
                            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
                            if (!STBImage.stbi_info_from_callbacks(sTBIIOCallbacks, 0L, intBuffer, intBuffer2, intBuffer3)) {
                                throw new IOException("Could not read info from the PNG file " + string + " " + STBImage.stbi_failure_reason());
                            }

                            this.width = intBuffer.get(0);
                            this.height = intBuffer2.get(0);
                        } catch (Throwable var122) {
                            var12 = var122;
                            throw var122;
                        } finally {
                            if (sTBIEOFCallback != null) {
                                if (var12 != null) {
                                    try {
                                        sTBIEOFCallback.close();
                                    } catch (Throwable var121) {
                                        var12.addSuppressed(var121);
                                    }
                                } else {
                                    sTBIEOFCallback.close();
                                }
                            }

                        }
                    } catch (Throwable var124) {
                        var10 = var124;
                        throw var124;
                    } finally {
                        if (sTBISkipCallback != null) {
                            if (var10 != null) {
                                try {
                                    sTBISkipCallback.close();
                                } catch (Throwable var120) {
                                    var10.addSuppressed(var120);
                                }
                            } else {
                                sTBISkipCallback.close();
                            }
                        }

                    }
                } catch (Throwable var126) {
                    var8 = var126;
                    throw var126;
                } finally {
                    if (sTBIReadCallback != null) {
                        if (var8 != null) {
                            try {
                                sTBIReadCallback.close();
                            } catch (Throwable var119) {
                                var8.addSuppressed(var119);
                            }
                        } else {
                            sTBIReadCallback.close();
                        }
                    }

                }
            } catch (Throwable var128) {
                var6 = var128;
                throw var128;
            } finally {
                if (stbReader != null) {
                    if (var6 != null) {
                        try {
                            stbReader.close();
                        } catch (Throwable var118) {
                            var6.addSuppressed(var118);
                        }
                    } else {
                        stbReader.close();
                    }
                }

            }
        } catch (Throwable var130) {
            var4 = var130;
            throw var130;
        } finally {
            if (memoryStack != null) {
                if (var4 != null) {
                    try {
                        memoryStack.close();
                    } catch (Throwable var117) {
                        var4.addSuppressed(var117);
                    }
                } else {
                    memoryStack.close();
                }
            }

        }

    }

    private static StbReader createCallbacks(InputStream inputStream) {
        return (StbReader)(inputStream instanceof FileInputStream ? new StbReaderSeekableByteChannel(((FileInputStream)inputStream).getChannel()) : new StbReaderBufferedChannel(Channels.newChannel(inputStream)));
    }

    @Environment(EnvType.CLIENT)
    static class StbReaderBufferedChannel extends StbReader {
        private static final int START_BUFFER_SIZE = 128;
        private final ReadableByteChannel channel;
        private long readBufferAddress;
        private int bufferSize;
        private int read;
        private int consumed;

        private StbReaderBufferedChannel(ReadableByteChannel readableByteChannel) {
            super(null);
            this.readBufferAddress = MemoryUtil.nmemAlloc(128L);
            this.bufferSize = 128;
            this.channel = readableByteChannel;
        }

        private void fillReadBuffer(int i) throws IOException {
            ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(this.readBufferAddress, this.bufferSize);
            if (i + this.consumed > this.bufferSize) {
                this.bufferSize = i + this.consumed;
                byteBuffer = MemoryUtil.memRealloc(byteBuffer, this.bufferSize);
                this.readBufferAddress = MemoryUtil.memAddress(byteBuffer);
            }

            byteBuffer.position(this.read);

            while(i + this.consumed > this.read) {
                try {
                    int j = this.channel.read(byteBuffer);
                    if (j == -1) {
                        break;
                    }
                } finally {
                    this.read = byteBuffer.position();
                }
            }

        }

        public int read(long l, int i) throws IOException {
            this.fillReadBuffer(i);
            if (i + this.consumed > this.read) {
                i = this.read - this.consumed;
            }

            MemoryUtil.memCopy(this.readBufferAddress + (long)this.consumed, l, (long)i);
            this.consumed += i;
            return i;
        }

        public void skip(int i) throws IOException {
            if (i > 0) {
                this.fillReadBuffer(i);
                if (i + this.consumed > this.read) {
                    throw new EOFException("Can't skip past the EOF.");
                }
            }

            if (this.consumed + i < 0) {
                throw new IOException("Can't seek before the beginning: " + (this.consumed + i));
            } else {
                this.consumed += i;
            }
        }

        public void close() throws IOException {
            MemoryUtil.nmemFree(this.readBufferAddress);
            this.channel.close();
        }
    }

    @Environment(EnvType.CLIENT)
    static class StbReaderSeekableByteChannel extends StbReader {
        private final SeekableByteChannel channel;

        private StbReaderSeekableByteChannel(SeekableByteChannel seekableByteChannel) {
            super(null);
            this.channel = seekableByteChannel;
        }

        public int read(long l, int i) throws IOException {
            ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(l, i);
            return this.channel.read(byteBuffer);
        }

        public void skip(int i) throws IOException {
            this.channel.position(this.channel.position() + (long)i);
        }

        public int eof(long l) {
            return super.eof(l) != 0 && this.channel.isOpen() ? 1 : 0;
        }

        public void close() throws IOException {
            this.channel.close();
        }
    }

    @Environment(EnvType.CLIENT)
    abstract static class StbReader implements AutoCloseable {
        protected boolean closed;

        private StbReader() {
        }

        int read(long l, long m, int i) {
            try {
                return this.read(m, i);
            } catch (IOException var7) {
                this.closed = true;
                return 0;
            }
        }

        void skip(long l, int i) {
            try {
                this.skip(i);
            } catch (IOException var5) {
                this.closed = true;
            }

        }

        int eof(long l) {
            return this.closed ? 1 : 0;
        }

        protected abstract int read(long var1, int var3) throws IOException;

        protected abstract void skip(int var1) throws IOException;

        public abstract void close() throws IOException;
    }
}

