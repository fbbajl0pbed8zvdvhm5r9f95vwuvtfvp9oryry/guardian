import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufProcessor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.util.UUID;

public class fk extends ByteBuf {
    private final ByteBuf a;

    public fk(ByteBuf var1) {
        this.a = var1;
    }

    public static int a(int var0) {
        if ((var0 & -128) == 0) {
            return 1;
        } else if ((var0 & -16384) == 0) {
            return 2;
        } else if ((var0 & -2097152) == 0) {
            return 3;
        } else {
            return (var0 & -268435456) == 0 ? 4 : 5;
        }
    }

    public cw a() {
        return cw.a(this.readLong());
    }

    public void a(cw var1) {
        this.writeLong(var1.g());
    }

    public int b() {
        int var1 = 0;
        int var2 = 0;

        byte var3;
        do {
            var3 = this.readByte();
            var1 |= (var3 & 127) << var2++ * 7;
            if (var2 > 5) {
                throw new RuntimeException("VarInt too big");
            }
        } while ((var3 & 128) == 128);

        return var1;
    }

    public void a(UUID var1) {
        this.writeLong(var1.getMostSignificantBits());
        this.writeLong(var1.getLeastSignificantBits());
    }

    public UUID c() {
        return new UUID(this.readLong(), this.readLong());
    }

    public void b(int var1) {
        while ((var1 & -128) != 0) {
            this.writeByte(var1 & 127 | 128);
            var1 >>>= 7;
        }

        this.writeByte(var1);
    }

    public void a(ea var1) {
        if (var1 == null) {
            this.writeShort(-1);
        } else {
            byte[] var2 = em.a(var1);
            this.writeShort((short)var2.length);
            this.writeBytes(var2);
        }
    }

    public ea d() {
        short var1 = this.readShort();
        if (var1 < 0) {
            return null;
        }

        byte[] var2 = new byte[var1];
        this.readBytes(var2);
        return em.a(var2, new ek(2097152));
    }

    public void a(ado var1) {
        if (var1 == null) {
            this.writeShort(-1);
        } else {
            this.writeShort(adm.b(var1.b()));
            this.writeByte(var1.b);
            this.writeShort(var1.k());
            ea var2 = null;
            if (var1.b().p() || var1.b().s()) {
                var2 = var1.d;
            }

            this.a(var2);
        }
    }

    public ado e() {
        ado var1 = null;
        short var2 = this.readShort();
        if (var2 >= 0) {
            byte var3 = this.readByte();
            short var4 = this.readShort();
            var1 = new ado(adm.d(var2), var3, var4);
            var1.d = this.d();
        }

        return var1;
    }

    public String c(int var1) {
        int var2 = this.b();
        if (var2 > var1 * 4) {
            throw new IOException("The received encoded string buffer length is longer than maximum allowed (" + var2 + " > " + var1 * 4 + ")");
        } else if (var2 < 0) {
            throw new IOException("The received encoded string buffer length is less than zero! Weird string!");
        } else {
            String var3 = new String(this.readBytes(var2).array(), Charsets.UTF_8);
            if (var3.length() > var1) {
                throw new IOException("The received string length is longer than maximum allowed (" + var2 + " > " + var1 + ")");
            } else {
                return var3;
            }
        }
    }

    public void a(String var1) {
        byte[] var2 = var1.getBytes(Charsets.UTF_8);
        if (var2.length > 32767) {
            throw new IOException("String too big (was " + var1.length() + " bytes encoded, max " + 32767 + ")");
        }

        this.b(var2.length);
        this.writeBytes(var2);
    }

    @Override
    public int capacity() {
        return this.a.capacity();
    }

    @Override
    public ByteBuf capacity(int var1) {
        return this.a.capacity(var1);
    }

    @Override
    public int maxCapacity() {
        return this.a.maxCapacity();
    }

    @Override
    public ByteBufAllocator alloc() {
        return this.a.alloc();
    }

    @Override
    public ByteOrder order() {
        return this.a.order();
    }

    @Override
    public ByteBuf order(ByteOrder var1) {
        return this.a.order(var1);
    }

    @Override
    public ByteBuf unwrap() {
        return this.a.unwrap();
    }

    @Override
    public boolean isDirect() {
        return this.a.isDirect();
    }

    @Override
    public int readerIndex() {
        return this.a.readerIndex();
    }

    @Override
    public ByteBuf readerIndex(int var1) {
        return this.a.readerIndex(var1);
    }

    @Override
    public int writerIndex() {
        return this.a.writerIndex();
    }

    @Override
    public ByteBuf writerIndex(int var1) {
        return this.a.writerIndex(var1);
    }

    @Override
    public ByteBuf setIndex(int var1, int var2) {
        return this.a.setIndex(var1, var2);
    }

    @Override
    public int readableBytes() {
        return this.a.readableBytes();
    }

    @Override
    public int writableBytes() {
        return this.a.writableBytes();
    }

    @Override
    public int maxWritableBytes() {
        return this.a.maxWritableBytes();
    }

    @Override
    public boolean isReadable() {
        return this.a.isReadable();
    }

    @Override
    public boolean isReadable(int var1) {
        return this.a.isReadable(var1);
    }

    @Override
    public boolean isWritable() {
        return this.a.isWritable();
    }

    @Override
    public boolean isWritable(int var1) {
        return this.a.isWritable(var1);
    }

    @Override
    public ByteBuf clear() {
        return this.a.clear();
    }

    @Override
    public ByteBuf markReaderIndex() {
        return this.a.markReaderIndex();
    }

    @Override
    public ByteBuf resetReaderIndex() {
        return this.a.resetReaderIndex();
    }

    @Override
    public ByteBuf markWriterIndex() {
        return this.a.markWriterIndex();
    }

    @Override
    public ByteBuf resetWriterIndex() {
        return this.a.resetWriterIndex();
    }

    @Override
    public ByteBuf discardReadBytes() {
        return this.a.discardReadBytes();
    }

    @Override
    public ByteBuf discardSomeReadBytes() {
        return this.a.discardSomeReadBytes();
    }

    @Override
    public ByteBuf ensureWritable(int var1) {
        return this.a.ensureWritable(var1);
    }

    @Override
    public int ensureWritable(int var1, boolean var2) {
        return this.a.ensureWritable(var1, var2);
    }

    @Override
    public boolean getBoolean(int var1) {
        return this.a.getBoolean(var1);
    }

    @Override
    public byte getByte(int var1) {
        return this.a.getByte(var1);
    }

    @Override
    public short getUnsignedByte(int var1) {
        return this.a.getUnsignedByte(var1);
    }

    @Override
    public short getShort(int var1) {
        return this.a.getShort(var1);
    }

    @Override
    public int getUnsignedShort(int var1) {
        return this.a.getUnsignedShort(var1);
    }

    @Override
    public int getMedium(int var1) {
        return this.a.getMedium(var1);
    }

    @Override
    public int getUnsignedMedium(int var1) {
        return this.a.getUnsignedMedium(var1);
    }

    @Override
    public int getInt(int var1) {
        return this.a.getInt(var1);
    }

    @Override
    public long getUnsignedInt(int var1) {
        return this.a.getUnsignedInt(var1);
    }

    @Override
    public long getLong(int var1) {
        return this.a.getLong(var1);
    }

    @Override
    public char getChar(int var1) {
        return this.a.getChar(var1);
    }

    @Override
    public float getFloat(int var1) {
        return this.a.getFloat(var1);
    }

    @Override
    public double getDouble(int var1) {
        return this.a.getDouble(var1);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuf var2) {
        return this.a.getBytes(var1, var2);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuf var2, int var3) {
        return this.a.getBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuf var2, int var3, int var4) {
        return this.a.getBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf getBytes(int var1, byte[] var2) {
        return this.a.getBytes(var1, var2);
    }

    @Override
    public ByteBuf getBytes(int var1, byte[] var2, int var3, int var4) {
        return this.a.getBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuffer var2) {
        return this.a.getBytes(var1, var2);
    }

    @Override
    public ByteBuf getBytes(int var1, OutputStream var2, int var3) {
        return this.a.getBytes(var1, var2, var3);
    }

    @Override
    public int getBytes(int var1, GatheringByteChannel var2, int var3) {
        return this.a.getBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf setBoolean(int var1, boolean var2) {
        return this.a.setBoolean(var1, var2);
    }

    @Override
    public ByteBuf setByte(int var1, int var2) {
        return this.a.setByte(var1, var2);
    }

    @Override
    public ByteBuf setShort(int var1, int var2) {
        return this.a.setShort(var1, var2);
    }

    @Override
    public ByteBuf setMedium(int var1, int var2) {
        return this.a.setMedium(var1, var2);
    }

    @Override
    public ByteBuf setInt(int var1, int var2) {
        return this.a.setInt(var1, var2);
    }

    @Override
    public ByteBuf setLong(int var1, long var2) {
        return this.a.setLong(var1, var2);
    }

    @Override
    public ByteBuf setChar(int var1, int var2) {
        return this.a.setChar(var1, var2);
    }

    @Override
    public ByteBuf setFloat(int var1, float var2) {
        return this.a.setFloat(var1, var2);
    }

    @Override
    public ByteBuf setDouble(int var1, double var2) {
        return this.a.setDouble(var1, var2);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuf var2) {
        return this.a.setBytes(var1, var2);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuf var2, int var3) {
        return this.a.setBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuf var2, int var3, int var4) {
        return this.a.setBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf setBytes(int var1, byte[] var2) {
        return this.a.setBytes(var1, var2);
    }

    @Override
    public ByteBuf setBytes(int var1, byte[] var2, int var3, int var4) {
        return this.a.setBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuffer var2) {
        return this.a.setBytes(var1, var2);
    }

    @Override
    public int setBytes(int var1, InputStream var2, int var3) {
        return this.a.setBytes(var1, var2, var3);
    }

    @Override
    public int setBytes(int var1, ScatteringByteChannel var2, int var3) {
        return this.a.setBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf setZero(int var1, int var2) {
        return this.a.setZero(var1, var2);
    }

    @Override
    public boolean readBoolean() {
        return this.a.readBoolean();
    }

    @Override
    public byte readByte() {
        return this.a.readByte();
    }

    @Override
    public short readUnsignedByte() {
        return this.a.readUnsignedByte();
    }

    @Override
    public short readShort() {
        return this.a.readShort();
    }

    @Override
    public int readUnsignedShort() {
        return this.a.readUnsignedShort();
    }

    @Override
    public int readMedium() {
        return this.a.readMedium();
    }

    @Override
    public int readUnsignedMedium() {
        return this.a.readUnsignedMedium();
    }

    @Override
    public int readInt() {
        return this.a.readInt();
    }

    @Override
    public long readUnsignedInt() {
        return this.a.readUnsignedInt();
    }

    @Override
    public long readLong() {
        return this.a.readLong();
    }

    @Override
    public char readChar() {
        return this.a.readChar();
    }

    @Override
    public float readFloat() {
        return this.a.readFloat();
    }

    @Override
    public double readDouble() {
        return this.a.readDouble();
    }

    @Override
    public ByteBuf readBytes(int var1) {
        return this.a.readBytes(var1);
    }

    @Override
    public ByteBuf readSlice(int var1) {
        return this.a.readSlice(var1);
    }

    @Override
    public ByteBuf readBytes(ByteBuf var1) {
        return this.a.readBytes(var1);
    }

    @Override
    public ByteBuf readBytes(ByteBuf var1, int var2) {
        return this.a.readBytes(var1, var2);
    }

    @Override
    public ByteBuf readBytes(ByteBuf var1, int var2, int var3) {
        return this.a.readBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf readBytes(byte[] var1) {
        return this.a.readBytes(var1);
    }

    @Override
    public ByteBuf readBytes(byte[] var1, int var2, int var3) {
        return this.a.readBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf readBytes(ByteBuffer var1) {
        return this.a.readBytes(var1);
    }

    @Override
    public ByteBuf readBytes(OutputStream var1, int var2) {
        return this.a.readBytes(var1, var2);
    }

    @Override
    public int readBytes(GatheringByteChannel var1, int var2) {
        return this.a.readBytes(var1, var2);
    }

    @Override
    public ByteBuf skipBytes(int var1) {
        return this.a.skipBytes(var1);
    }

    @Override
    public ByteBuf writeBoolean(boolean var1) {
        return this.a.writeBoolean(var1);
    }

    @Override
    public ByteBuf writeByte(int var1) {
        return this.a.writeByte(var1);
    }

    @Override
    public ByteBuf writeShort(int var1) {
        return this.a.writeShort(var1);
    }

    @Override
    public ByteBuf writeMedium(int var1) {
        return this.a.writeMedium(var1);
    }

    @Override
    public ByteBuf writeInt(int var1) {
        return this.a.writeInt(var1);
    }

    @Override
    public ByteBuf writeLong(long var1) {
        return this.a.writeLong(var1);
    }

    @Override
    public ByteBuf writeChar(int var1) {
        return this.a.writeChar(var1);
    }

    @Override
    public ByteBuf writeFloat(float var1) {
        return this.a.writeFloat(var1);
    }

    @Override
    public ByteBuf writeDouble(double var1) {
        return this.a.writeDouble(var1);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf var1) {
        return this.a.writeBytes(var1);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf var1, int var2) {
        return this.a.writeBytes(var1, var2);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf var1, int var2, int var3) {
        return this.a.writeBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf writeBytes(byte[] var1) {
        return this.a.writeBytes(var1);
    }

    @Override
    public ByteBuf writeBytes(byte[] var1, int var2, int var3) {
        return this.a.writeBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf writeBytes(ByteBuffer var1) {
        return this.a.writeBytes(var1);
    }

    @Override
    public int writeBytes(InputStream var1, int var2) {
        return this.a.writeBytes(var1, var2);
    }

    @Override
    public int writeBytes(ScatteringByteChannel var1, int var2) {
        return this.a.writeBytes(var1, var2);
    }

    @Override
    public ByteBuf writeZero(int var1) {
        return this.a.writeZero(var1);
    }

    @Override
    public int indexOf(int var1, int var2, byte var3) {
        return this.a.indexOf(var1, var2, var3);
    }

    @Override
    public int bytesBefore(byte var1) {
        return this.a.bytesBefore(var1);
    }

    @Override
    public int bytesBefore(int var1, byte var2) {
        return this.a.bytesBefore(var1, var2);
    }

    @Override
    public int bytesBefore(int var1, int var2, byte var3) {
        return this.a.bytesBefore(var1, var2, var3);
    }

    @Override
    public int forEachByte(ByteBufProcessor var1) {
        return this.a.forEachByte(var1);
    }

    @Override
    public int forEachByte(int var1, int var2, ByteBufProcessor var3) {
        return this.a.forEachByte(var1, var2, var3);
    }

    @Override
    public int forEachByteDesc(ByteBufProcessor var1) {
        return this.a.forEachByteDesc(var1);
    }

    @Override
    public int forEachByteDesc(int var1, int var2, ByteBufProcessor var3) {
        return this.a.forEachByteDesc(var1, var2, var3);
    }

    @Override
    public ByteBuf copy() {
        return this.a.copy();
    }

    @Override
    public ByteBuf copy(int var1, int var2) {
        return this.a.copy(var1, var2);
    }

    @Override
    public ByteBuf slice() {
        return this.a.slice();
    }

    @Override
    public ByteBuf slice(int var1, int var2) {
        return this.a.slice(var1, var2);
    }

    @Override
    public ByteBuf duplicate() {
        return this.a.duplicate();
    }

    @Override
    public int nioBufferCount() {
        return this.a.nioBufferCount();
    }

    @Override
    public ByteBuffer nioBuffer() {
        return this.a.nioBuffer();
    }

    @Override
    public ByteBuffer nioBuffer(int var1, int var2) {
        return this.a.nioBuffer(var1, var2);
    }

    @Override
    public ByteBuffer internalNioBuffer(int var1, int var2) {
        return this.a.internalNioBuffer(var1, var2);
    }

    @Override
    public ByteBuffer[] nioBuffers() {
        return this.a.nioBuffers();
    }

    @Override
    public ByteBuffer[] nioBuffers(int var1, int var2) {
        return this.a.nioBuffers(var1, var2);
    }

    @Override
    public boolean hasArray() {
        return this.a.hasArray();
    }

    @Override
    public byte[] array() {
        return this.a.array();
    }

    @Override
    public int arrayOffset() {
        return this.a.arrayOffset();
    }

    @Override
    public boolean hasMemoryAddress() {
        return this.a.hasMemoryAddress();
    }

    @Override
    public long memoryAddress() {
        return this.a.memoryAddress();
    }

    @Override
    public String toString(Charset var1) {
        return this.a.toString(var1);
    }

    @Override
    public String toString(int var1, int var2, Charset var3) {
        return this.a.toString(var1, var2, var3);
    }

    @Override
    public int hashCode() {
        return this.a.hashCode();
    }

    @Override
    public boolean equals(Object var1) {
        return this.a.equals(var1);
    }

    @Override
    public int compareTo(ByteBuf var1) {
        return this.a.compareTo(var1);
    }

    @Override
    public String toString() {
        return this.a.toString();
    }

    @Override
    public ByteBuf retain(int var1) {
        return this.a.retain(var1);
    }

    @Override
    public ByteBuf retain() {
        return this.a.retain();
    }

    @Override
    public int refCnt() {
        return this.a.refCnt();
    }

    @Override
    public boolean release() {
        return this.a.release();
    }

    @Override
    public boolean release(int var1) {
        return this.a.release(var1);
    }
}

