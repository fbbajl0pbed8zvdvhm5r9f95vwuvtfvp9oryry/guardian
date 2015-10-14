package net.minecraft.network;

import io.netty.buffer.AbstractByteBuf;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.util.internal.PlatformDependent;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;

public class ChunkByteBuf extends AbstractByteBuf {
    private byte[] bytes;
    private ByteBuffer delegate;

    public ChunkByteBuf(byte[] bs) {
        super(bs.length);
        this.bytes = bs;
    }

    @Override
    protected byte _getByte(int i) {
        return this.bytes[i];
    }

    @Override
    protected short _getShort(int i) {
        return (short)(this.bytes[i] << 8 | this.bytes[i + 1] & 0xFF);
    }

    @Override
    protected int _getUnsignedMedium(int i) {
        return (this.bytes[i] & 0xFF) << 16 | (this.bytes[i + 1] & 0xFF) << 8 | this.bytes[i + 2] & 0xFF;
    }

    @Override
    protected int _getInt(int i) {
        return (this.bytes[i] & 0xFF) << 24 | (this.bytes[i + 1] & 0xFF) << 16 | (this.bytes[i + 2] & 0xFF) << 8 | this.bytes[i + 3] & 0xFF;
    }

    @Override
    public ByteBuf setShort(int i, int j) {
        return super.setShort(i, j);
    }

    @Override
    protected long _getLong(int i) {
        return (this.bytes[i] & 255L) << 56
            | (this.bytes[i + 1] & 255L) << 48
            | (this.bytes[i + 2] & 255L) << 40
            | (this.bytes[i + 3] & 255L) << 32
            | (this.bytes[i + 4] & 255L) << 24
            | (this.bytes[i + 5] & 255L) << 16
            | (this.bytes[i + 6] & 255L) << 8
            | this.bytes[i + 7] & 255L;
    }

    @Override
    protected void _setByte(int i, int j) {
        this.bytes[i] = (byte)j;
    }

    @Override
    protected void _setShort(int i, int j) {
        this.bytes[i] = (byte)(j >>> 8);
        this.bytes[i + 1] = (byte)j;
    }

    @Override
    protected void _setMedium(int i, int j) {
        this.bytes[i] = (byte)(j >>> 16);
        this.bytes[i + 1] = (byte)(j >>> 8);
        this.bytes[i + 2] = (byte)j;
    }

    @Override
    protected void _setInt(int i, int j) {
        this.bytes[i] = (byte)(j >>> 24);
        this.bytes[i + 1] = (byte)(j >>> 16);
        this.bytes[i + 2] = (byte)(j >>> 8);
        this.bytes[i + 3] = (byte)j;
    }

    @Override
    protected void _setLong(int i, long l) {
        this.bytes[i] = (byte)(l >>> 56);
        this.bytes[i + 1] = (byte)(l >>> 48);
        this.bytes[i + 2] = (byte)(l >>> 40);
        this.bytes[i + 3] = (byte)(l >>> 32);
        this.bytes[i + 4] = (byte)(l >>> 24);
        this.bytes[i + 5] = (byte)(l >>> 16);
        this.bytes[i + 6] = (byte)(l >>> 8);
        this.bytes[i + 7] = (byte)l;
    }

    @Override
    public int capacity() {
        return this.bytes.length;
    }

    @Override
    public ByteBuf capacity(int i) {
        if (i >= 0 && i <= this.maxCapacity()) {
            int j = this.bytes.length;
            if (i > j) {
                byte[] bs = new byte[i];
                System.arraycopy(this.bytes, 0, bs, 0, this.bytes.length);
                this.bytes = bs;
            } else if (i < j) {
                byte[] cs = new byte[i];
                int k = this.readerIndex();
                if (k < i) {
                    int l = this.writerIndex();
                    if (l > i) {
                        l = i;
                        this.writerIndex(i);
                    }

                    System.arraycopy(this.bytes, k, cs, k, l - k);
                } else {
                    this.setIndex(i, i);
                }

                this.bytes = cs;
            }

            return this;
        } else {
            throw new IllegalArgumentException("newCapacity: " + i);
        }
    }

    @Override
    public ByteBufAllocator alloc() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ByteOrder order() {
        return ByteOrder.BIG_ENDIAN;
    }

    @Override
    public ByteBuf unwrap() {
        return null;
    }

    @Override
    public boolean isDirect() {
        return false;
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf, int j, int k) {
        this.checkDstIndex(i, k, j, byteBuf.capacity());
        if (byteBuf.hasMemoryAddress()) {
            PlatformDependent.copyMemory(this.bytes, i, byteBuf.memoryAddress() + j, k);
        } else if (byteBuf.hasArray()) {
            this.getBytes(i, byteBuf.array(), byteBuf.arrayOffset() + j, k);
        } else {
            byteBuf.setBytes(j, this.bytes, i, k);
        }

        return this;
    }

    @Override
    public ByteBuf getBytes(int i, byte[] bs, int j, int k) {
        this.checkDstIndex(i, k, j, bs.length);
        System.arraycopy(this.bytes, i, bs, j, k);
        return this;
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuffer byteBuffer) {
        byteBuffer.put(this.bytes, i, Math.min(this.capacity() - i, byteBuffer.remaining()));
        return this;
    }

    @Override
    public ByteBuf getBytes(int i, OutputStream outputStream, int j) throws IOException {
        outputStream.write(this.bytes, i, j);
        return this;
    }

    @Override
    public int getBytes(int i, GatheringByteChannel gatheringByteChannel, int j) throws IOException {
        return this.m_56384573(i, gatheringByteChannel, j, false);
    }

    private int m_56384573(int i, GatheringByteChannel gatheringByteChannel, int j, boolean bl) throws IOException {
        this.ensureAccessible();
        ByteBuffer byteBuffer;
        if (bl) {
            byteBuffer = this.m_96272695();
        } else {
            byteBuffer = ByteBuffer.wrap(this.bytes);
        }

        return gatheringByteChannel.write((ByteBuffer)((Buffer)byteBuffer).clear().position(i).limit(i + j));
    }

    private ByteBuffer m_96272695() {
        ByteBuffer byteBuffer = this.delegate;
        if (byteBuffer == null) {
            this.delegate = byteBuffer = ByteBuffer.wrap(this.bytes);
        }

        return byteBuffer;
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf, int j, int k) {
        this.checkSrcIndex(i, k, j, byteBuf.capacity());
        if (byteBuf.hasMemoryAddress()) {
            PlatformDependent.copyMemory(byteBuf.memoryAddress() + j, this.bytes, i, k);
        } else if (byteBuf.hasArray()) {
            this.setBytes(i, byteBuf.array(), byteBuf.arrayOffset() + j, k);
        } else {
            byteBuf.getBytes(j, this.bytes, i, k);
        }

        return this;
    }

    @Override
    public ByteBuf setBytes(int i, byte[] bs, int j, int k) {
        this.checkSrcIndex(i, k, j, bs.length);
        System.arraycopy(bs, j, this.bytes, i, k);
        return this;
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuffer byteBuffer) {
        byteBuffer.get(this.bytes, i, byteBuffer.remaining());
        return this;
    }

    @Override
    public int setBytes(int i, InputStream inputStream, int j) throws IOException {
        return inputStream.read(this.bytes, i, j);
    }

    @Override
    public int setBytes(int i, ScatteringByteChannel scatteringByteChannel, int j) throws IOException {
        try {
            return scatteringByteChannel.read((ByteBuffer)((Buffer)this.m_96272695()).clear().position(i).limit(i + j));
        } catch (ClosedChannelException closedChannelException) {
            return -1;
        }
    }

    @Override
    public ByteBuf copy(int i, int j) {
        this.checkIndex(i, j);
        byte[] bs = new byte[j];
        System.arraycopy(this.bytes, i, bs, 0, j);
        return new ChunkByteBuf(bs);
    }

    @Override
    public int nioBufferCount() {
        return 1;
    }

    @Override
    public ByteBuffer nioBuffer(int i, int j) {
        return ByteBuffer.wrap(this.bytes, i, j).slice();
    }

    @Override
    public ByteBuffer internalNioBuffer(int i, int j) {
        this.checkIndex(i, j);
        return (ByteBuffer)((Buffer)this.m_96272695()).clear().position(i).limit(i + j);
    }

    @Override
    public ByteBuffer[] nioBuffers(int i, int j) {
        return new ByteBuffer[]{this.nioBuffer(i, j)};
    }

    @Override
    public boolean hasArray() {
        return true;
    }

    @Override
    public byte[] array() {
        return this.bytes;
    }

    @Override
    public int arrayOffset() {
        return 0;
    }

    @Override
    public boolean hasMemoryAddress() {
        return false;
    }

    @Override
    public long memoryAddress() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ByteBuf retain(int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean release() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean release(int i) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int refCnt() {
        return 1;
    }

    @Override
    public ByteBuf retain() {
        throw new UnsupportedOperationException();
    }
}

