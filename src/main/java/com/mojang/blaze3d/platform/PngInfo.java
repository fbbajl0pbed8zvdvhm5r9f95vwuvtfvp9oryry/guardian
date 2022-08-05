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
import java.util.function.Supplier;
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

    public PngInfo(Supplier<String> sourceName, InputStream textureStream) throws IOException {
        try (
            MemoryStack memoryStack = MemoryStack.stackPush();
            PngInfo.StbReader stbReader = createCallbacks(textureStream);
            STBIReadCallback sTBIReadCallback = STBIReadCallback.create(stbReader::read);
            STBISkipCallback sTBISkipCallback = STBISkipCallback.create(stbReader::skip);
            STBIEOFCallback sTBIEOFCallback = STBIEOFCallback.create(stbReader::eof);
        ) {
            STBIIOCallbacks sTBIIOCallbacks = STBIIOCallbacks.mallocStack(memoryStack);
            sTBIIOCallbacks.read(sTBIReadCallback);
            sTBIIOCallbacks.skip(sTBISkipCallback);
            sTBIIOCallbacks.eof(sTBIEOFCallback);
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            if (!STBImage.stbi_info_from_callbacks(sTBIIOCallbacks, 0L, intBuffer, intBuffer2, intBuffer3)) {
                throw new IOException("Could not read info from the PNG file " + sourceName.get() + " " + STBImage.stbi_failure_reason());
            }

            this.width = intBuffer.get(0);
            this.height = intBuffer2.get(0);
        }
    }

    private static PngInfo.StbReader createCallbacks(InputStream textureStream) {
        return textureStream instanceof FileInputStream
            ? new PngInfo.StbReaderSeekableByteChannel(((FileInputStream)textureStream).getChannel())
            : new PngInfo.StbReaderBufferedChannel(Channels.newChannel(textureStream));
    }

    @Environment(EnvType.CLIENT)
    abstract static class StbReader implements AutoCloseable {
        protected boolean closed;

        int read(long functionPointer, long address, int capacity) {
            try {
                return this.read(address, capacity);
            } catch (IOException iOException) {
                this.closed = true;
                return 0;
            }
        }

        void skip(long functionPointer, int offset) {
            try {
                this.skip(offset);
            } catch (IOException iOException) {
                this.closed = true;
            }
        }

        int eof(long functionPointer) {
            return this.closed ? 1 : 0;
        }

        protected abstract int read(long address, int capacity) throws IOException;

        protected abstract void skip(int offset) throws IOException;

        @Override
        public abstract void close() throws IOException;
    }

    @Environment(EnvType.CLIENT)
    static class StbReaderBufferedChannel extends PngInfo.StbReader {
        private static final int START_BUFFER_SIZE = 128;
        private final ReadableByteChannel channel;
        private long readBufferAddress = MemoryUtil.nmemAlloc(128L);
        private int bufferSize = 128;
        private int read;
        private int consumed;

        StbReaderBufferedChannel(ReadableByteChannel channel) {
            this.channel = channel;
        }

        private void fillReadBuffer(int length) throws IOException {
            ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(this.readBufferAddress, this.bufferSize);
            if (length + this.consumed > this.bufferSize) {
                this.bufferSize = length + this.consumed;
                byteBuffer = MemoryUtil.memRealloc(byteBuffer, this.bufferSize);
                this.readBufferAddress = MemoryUtil.memAddress(byteBuffer);
            }

            byteBuffer.position(this.read);

            while (length + this.consumed > this.read) {
                try {
                    int i = this.channel.read(byteBuffer);
                    if (i == -1) {
                        break;
                    }
                } finally {
                    this.read = byteBuffer.position();
                }
            }
        }

        @Override
        public int read(long address, int capacity) throws IOException {
            this.fillReadBuffer(capacity);
            if (capacity + this.consumed > this.read) {
                capacity = this.read - this.consumed;
            }

            MemoryUtil.memCopy(this.readBufferAddress + this.consumed, address, capacity);
            this.consumed += capacity;
            return capacity;
        }

        @Override
        public void skip(int offset) throws IOException {
            if (offset > 0) {
                this.fillReadBuffer(offset);
                if (offset + this.consumed > this.read) {
                    throw new EOFException("Can't skip past the EOF.");
                }
            }

            if (this.consumed + offset < 0) {
                throw new IOException("Can't seek before the beginning: " + (this.consumed + offset));
            }

            this.consumed += offset;
        }

        @Override
        public void close() throws IOException {
            MemoryUtil.nmemFree(this.readBufferAddress);
            this.channel.close();
        }
    }

    @Environment(EnvType.CLIENT)
    static class StbReaderSeekableByteChannel extends PngInfo.StbReader {
        private final SeekableByteChannel channel;

        StbReaderSeekableByteChannel(SeekableByteChannel channel) {
            this.channel = channel;
        }

        @Override
        public int read(long address, int capacity) throws IOException {
            ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(address, capacity);
            return this.channel.read(byteBuffer);
        }

        @Override
        public void skip(int offset) throws IOException {
            this.channel.position(this.channel.position() + offset);
        }

        @Override
        public int eof(long functionPointer) {
            return super.eof(functionPointer) != 0 && this.channel.isOpen() ? 1 : 0;
        }

        @Override
        public void close() throws IOException {
            this.channel.close();
        }
    }
}

