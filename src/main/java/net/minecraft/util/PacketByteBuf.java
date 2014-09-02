package net.minecraft.util;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.ByteBufProcessor;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.util.UUID;
import net.minecraft.class_1983;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.PositionTracker;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class PacketByteBuf extends ByteBuf {
    private final ByteBuf parent;

    public PacketByteBuf(ByteBuf var1) {
        this.parent = var1;
    }

    public static int getVarIntSizeBytes(int var0) {
        for (int var1 = 1; var1 < 5; var1++) {
            if ((var0 & -1 << var1 * 7) == 0) {
                return var1;
            }
        }

        return 5;
    }

    public void writeByteArray(byte[] var1) {
        this.writeVarInt(var1.length);
        this.writeBytes(var1);
    }

    public byte[] readByteArray() {
        byte[] var1 = new byte[this.readVarInt()];
        this.readBytes(var1);
        return var1;
    }

    public BlockPos readBlockPos() {
        return BlockPos.fromLong(this.readLong());
    }

    public void writeBlockPos(BlockPos var1) {
        this.writeLong(var1.asLong());
    }

    public Text readText() {
        return class_1983.method_7479(this.readString(32767));
    }

    public void writeText(Text var1) {
        this.writeString(class_1983.method_7476(var1));
    }

    public Enum readEnumConstant(Class var1) {
        return ((Enum[])var1.getEnumConstants())[this.readVarInt()];
    }

    public void writeEnum(Enum var1) {
        this.writeVarInt(var1.ordinal());
    }

    public int readVarInt() {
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

    public long readVarLong() {
        long var1 = 0L;
        int var3 = 0;

        byte var4;
        do {
            var4 = this.readByte();
            var1 |= (long)(var4 & 127) << var3++ * 7;
            if (var3 > 10) {
                throw new RuntimeException("VarLong too big");
            }
        } while ((var4 & 128) == 128);

        return var1;
    }

    public void writeUUID(UUID var1) {
        this.writeLong(var1.getMostSignificantBits());
        this.writeLong(var1.getLeastSignificantBits());
    }

    public UUID readUuid() {
        return new UUID(this.readLong(), this.readLong());
    }

    public void writeVarInt(int var1) {
        while ((var1 & -128) != 0) {
            this.writeByte(var1 & 127 | 128);
            var1 >>>= 7;
        }

        this.writeByte(var1);
    }

    public void writeVarLong(long var1) {
        while ((var1 & -128L) != 0L) {
            this.writeByte((int)(var1 & 127L) | 128);
            var1 >>>= 7;
        }

        this.writeByte((int)var1);
    }

    public void writeNbtCompound(NbtCompound var1) {
        if (var1 == null) {
            this.writeByte(0);
        } else {
            try {
                NbtIo.write(var1, new ByteBufOutputStream(this));
            } catch (IOException var3) {
                throw new EncoderException(var3);
            }
        }
    }

    public NbtCompound readNbtCompound() {
        int var1 = this.readerIndex();
        byte var2 = this.readByte();
        if (var2 == 0) {
            return null;
        }

        this.readerIndex(var1);
        return NbtIo.read(new ByteBufInputStream(this), new PositionTracker(2097152L));
    }

    public void writeItemStack(ItemStack var1) {
        if (var1 == null) {
            this.writeShort(-1);
        } else {
            this.writeShort(Item.getRawId(var1.getItem()));
            this.writeByte(var1.count);
            this.writeShort(var1.getData());
            NbtCompound var2 = null;
            if (var1.getItem().isDamageable() || var1.getItem().shouldSyncNbtToClient()) {
                var2 = var1.getNbt();
            }

            this.writeNbtCompound(var2);
        }
    }

    public ItemStack readItemStack() {
        ItemStack var1 = null;
        short var2 = this.readShort();
        if (var2 >= 0) {
            byte var3 = this.readByte();
            short var4 = this.readShort();
            var1 = new ItemStack(Item.byRawId(var2), var3, var4);
            var1.setNbt(this.readNbtCompound());
        }

        return var1;
    }

    public String readString(int var1) {
        int var2 = this.readVarInt();
        if (var2 > var1 * 4) {
            throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + var2 + " > " + var1 * 4 + ")");
        } else if (var2 < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        } else {
            String var3 = new String(this.readBytes(var2).array(), Charsets.UTF_8);
            if (var3.length() > var1) {
                throw new DecoderException("The received string length is longer than maximum allowed (" + var2 + " > " + var1 + ")");
            } else {
                return var3;
            }
        }
    }

    public PacketByteBuf writeString(String var1) {
        byte[] var2 = var1.getBytes(Charsets.UTF_8);
        if (var2.length > 32767) {
            throw new EncoderException("String too big (was " + var1.length() + " bytes encoded, max " + 32767 + ")");
        }

        this.writeVarInt(var2.length);
        this.writeBytes(var2);
        return this;
    }

    @Override
    public int capacity() {
        return this.parent.capacity();
    }

    @Override
    public ByteBuf capacity(int var1) {
        return this.parent.capacity(var1);
    }

    @Override
    public int maxCapacity() {
        return this.parent.maxCapacity();
    }

    @Override
    public ByteBufAllocator alloc() {
        return this.parent.alloc();
    }

    @Override
    public ByteOrder order() {
        return this.parent.order();
    }

    @Override
    public ByteBuf order(ByteOrder var1) {
        return this.parent.order(var1);
    }

    @Override
    public ByteBuf unwrap() {
        return this.parent.unwrap();
    }

    @Override
    public boolean isDirect() {
        return this.parent.isDirect();
    }

    @Override
    public int readerIndex() {
        return this.parent.readerIndex();
    }

    @Override
    public ByteBuf readerIndex(int var1) {
        return this.parent.readerIndex(var1);
    }

    @Override
    public int writerIndex() {
        return this.parent.writerIndex();
    }

    @Override
    public ByteBuf writerIndex(int var1) {
        return this.parent.writerIndex(var1);
    }

    @Override
    public ByteBuf setIndex(int var1, int var2) {
        return this.parent.setIndex(var1, var2);
    }

    @Override
    public int readableBytes() {
        return this.parent.readableBytes();
    }

    @Override
    public int writableBytes() {
        return this.parent.writableBytes();
    }

    @Override
    public int maxWritableBytes() {
        return this.parent.maxWritableBytes();
    }

    @Override
    public boolean isReadable() {
        return this.parent.isReadable();
    }

    @Override
    public boolean isReadable(int var1) {
        return this.parent.isReadable(var1);
    }

    @Override
    public boolean isWritable() {
        return this.parent.isWritable();
    }

    @Override
    public boolean isWritable(int var1) {
        return this.parent.isWritable(var1);
    }

    @Override
    public ByteBuf clear() {
        return this.parent.clear();
    }

    @Override
    public ByteBuf markReaderIndex() {
        return this.parent.markReaderIndex();
    }

    @Override
    public ByteBuf resetReaderIndex() {
        return this.parent.resetReaderIndex();
    }

    @Override
    public ByteBuf markWriterIndex() {
        return this.parent.markWriterIndex();
    }

    @Override
    public ByteBuf resetWriterIndex() {
        return this.parent.resetWriterIndex();
    }

    @Override
    public ByteBuf discardReadBytes() {
        return this.parent.discardReadBytes();
    }

    @Override
    public ByteBuf discardSomeReadBytes() {
        return this.parent.discardSomeReadBytes();
    }

    @Override
    public ByteBuf ensureWritable(int var1) {
        return this.parent.ensureWritable(var1);
    }

    @Override
    public int ensureWritable(int var1, boolean var2) {
        return this.parent.ensureWritable(var1, var2);
    }

    @Override
    public boolean getBoolean(int var1) {
        return this.parent.getBoolean(var1);
    }

    @Override
    public byte getByte(int var1) {
        return this.parent.getByte(var1);
    }

    @Override
    public short getUnsignedByte(int var1) {
        return this.parent.getUnsignedByte(var1);
    }

    @Override
    public short getShort(int var1) {
        return this.parent.getShort(var1);
    }

    @Override
    public int getUnsignedShort(int var1) {
        return this.parent.getUnsignedShort(var1);
    }

    @Override
    public int getMedium(int var1) {
        return this.parent.getMedium(var1);
    }

    @Override
    public int getUnsignedMedium(int var1) {
        return this.parent.getUnsignedMedium(var1);
    }

    @Override
    public int getInt(int var1) {
        return this.parent.getInt(var1);
    }

    @Override
    public long getUnsignedInt(int var1) {
        return this.parent.getUnsignedInt(var1);
    }

    @Override
    public long getLong(int var1) {
        return this.parent.getLong(var1);
    }

    @Override
    public char getChar(int var1) {
        return this.parent.getChar(var1);
    }

    @Override
    public float getFloat(int var1) {
        return this.parent.getFloat(var1);
    }

    @Override
    public double getDouble(int var1) {
        return this.parent.getDouble(var1);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuf var2) {
        return this.parent.getBytes(var1, var2);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuf var2, int var3) {
        return this.parent.getBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuf var2, int var3, int var4) {
        return this.parent.getBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf getBytes(int var1, byte[] var2) {
        return this.parent.getBytes(var1, var2);
    }

    @Override
    public ByteBuf getBytes(int var1, byte[] var2, int var3, int var4) {
        return this.parent.getBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf getBytes(int var1, ByteBuffer var2) {
        return this.parent.getBytes(var1, var2);
    }

    @Override
    public ByteBuf getBytes(int var1, OutputStream var2, int var3) {
        return this.parent.getBytes(var1, var2, var3);
    }

    @Override
    public int getBytes(int var1, GatheringByteChannel var2, int var3) {
        return this.parent.getBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf setBoolean(int var1, boolean var2) {
        return this.parent.setBoolean(var1, var2);
    }

    @Override
    public ByteBuf setByte(int var1, int var2) {
        return this.parent.setByte(var1, var2);
    }

    @Override
    public ByteBuf setShort(int var1, int var2) {
        return this.parent.setShort(var1, var2);
    }

    @Override
    public ByteBuf setMedium(int var1, int var2) {
        return this.parent.setMedium(var1, var2);
    }

    @Override
    public ByteBuf setInt(int var1, int var2) {
        return this.parent.setInt(var1, var2);
    }

    @Override
    public ByteBuf setLong(int var1, long var2) {
        return this.parent.setLong(var1, var2);
    }

    @Override
    public ByteBuf setChar(int var1, int var2) {
        return this.parent.setChar(var1, var2);
    }

    @Override
    public ByteBuf setFloat(int var1, float var2) {
        return this.parent.setFloat(var1, var2);
    }

    @Override
    public ByteBuf setDouble(int var1, double var2) {
        return this.parent.setDouble(var1, var2);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuf var2) {
        return this.parent.setBytes(var1, var2);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuf var2, int var3) {
        return this.parent.setBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuf var2, int var3, int var4) {
        return this.parent.setBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf setBytes(int var1, byte[] var2) {
        return this.parent.setBytes(var1, var2);
    }

    @Override
    public ByteBuf setBytes(int var1, byte[] var2, int var3, int var4) {
        return this.parent.setBytes(var1, var2, var3, var4);
    }

    @Override
    public ByteBuf setBytes(int var1, ByteBuffer var2) {
        return this.parent.setBytes(var1, var2);
    }

    @Override
    public int setBytes(int var1, InputStream var2, int var3) {
        return this.parent.setBytes(var1, var2, var3);
    }

    @Override
    public int setBytes(int var1, ScatteringByteChannel var2, int var3) {
        return this.parent.setBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf setZero(int var1, int var2) {
        return this.parent.setZero(var1, var2);
    }

    @Override
    public boolean readBoolean() {
        return this.parent.readBoolean();
    }

    @Override
    public byte readByte() {
        return this.parent.readByte();
    }

    @Override
    public short readUnsignedByte() {
        return this.parent.readUnsignedByte();
    }

    @Override
    public short readShort() {
        return this.parent.readShort();
    }

    @Override
    public int readUnsignedShort() {
        return this.parent.readUnsignedShort();
    }

    @Override
    public int readMedium() {
        return this.parent.readMedium();
    }

    @Override
    public int readUnsignedMedium() {
        return this.parent.readUnsignedMedium();
    }

    @Override
    public int readInt() {
        return this.parent.readInt();
    }

    @Override
    public long readUnsignedInt() {
        return this.parent.readUnsignedInt();
    }

    @Override
    public long readLong() {
        return this.parent.readLong();
    }

    @Override
    public char readChar() {
        return this.parent.readChar();
    }

    @Override
    public float readFloat() {
        return this.parent.readFloat();
    }

    @Override
    public double readDouble() {
        return this.parent.readDouble();
    }

    @Override
    public ByteBuf readBytes(int var1) {
        return this.parent.readBytes(var1);
    }

    @Override
    public ByteBuf readSlice(int var1) {
        return this.parent.readSlice(var1);
    }

    @Override
    public ByteBuf readBytes(ByteBuf var1) {
        return this.parent.readBytes(var1);
    }

    @Override
    public ByteBuf readBytes(ByteBuf var1, int var2) {
        return this.parent.readBytes(var1, var2);
    }

    @Override
    public ByteBuf readBytes(ByteBuf var1, int var2, int var3) {
        return this.parent.readBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf readBytes(byte[] var1) {
        return this.parent.readBytes(var1);
    }

    @Override
    public ByteBuf readBytes(byte[] var1, int var2, int var3) {
        return this.parent.readBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf readBytes(ByteBuffer var1) {
        return this.parent.readBytes(var1);
    }

    @Override
    public ByteBuf readBytes(OutputStream var1, int var2) {
        return this.parent.readBytes(var1, var2);
    }

    @Override
    public int readBytes(GatheringByteChannel var1, int var2) {
        return this.parent.readBytes(var1, var2);
    }

    @Override
    public ByteBuf skipBytes(int var1) {
        return this.parent.skipBytes(var1);
    }

    @Override
    public ByteBuf writeBoolean(boolean var1) {
        return this.parent.writeBoolean(var1);
    }

    @Override
    public ByteBuf writeByte(int var1) {
        return this.parent.writeByte(var1);
    }

    @Override
    public ByteBuf writeShort(int var1) {
        return this.parent.writeShort(var1);
    }

    @Override
    public ByteBuf writeMedium(int var1) {
        return this.parent.writeMedium(var1);
    }

    @Override
    public ByteBuf writeInt(int var1) {
        return this.parent.writeInt(var1);
    }

    @Override
    public ByteBuf writeLong(long var1) {
        return this.parent.writeLong(var1);
    }

    @Override
    public ByteBuf writeChar(int var1) {
        return this.parent.writeChar(var1);
    }

    @Override
    public ByteBuf writeFloat(float var1) {
        return this.parent.writeFloat(var1);
    }

    @Override
    public ByteBuf writeDouble(double var1) {
        return this.parent.writeDouble(var1);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf var1) {
        return this.parent.writeBytes(var1);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf var1, int var2) {
        return this.parent.writeBytes(var1, var2);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf var1, int var2, int var3) {
        return this.parent.writeBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf writeBytes(byte[] var1) {
        return this.parent.writeBytes(var1);
    }

    @Override
    public ByteBuf writeBytes(byte[] var1, int var2, int var3) {
        return this.parent.writeBytes(var1, var2, var3);
    }

    @Override
    public ByteBuf writeBytes(ByteBuffer var1) {
        return this.parent.writeBytes(var1);
    }

    @Override
    public int writeBytes(InputStream var1, int var2) {
        return this.parent.writeBytes(var1, var2);
    }

    @Override
    public int writeBytes(ScatteringByteChannel var1, int var2) {
        return this.parent.writeBytes(var1, var2);
    }

    @Override
    public ByteBuf writeZero(int var1) {
        return this.parent.writeZero(var1);
    }

    @Override
    public int indexOf(int var1, int var2, byte var3) {
        return this.parent.indexOf(var1, var2, var3);
    }

    @Override
    public int bytesBefore(byte var1) {
        return this.parent.bytesBefore(var1);
    }

    @Override
    public int bytesBefore(int var1, byte var2) {
        return this.parent.bytesBefore(var1, var2);
    }

    @Override
    public int bytesBefore(int var1, int var2, byte var3) {
        return this.parent.bytesBefore(var1, var2, var3);
    }

    @Override
    public int forEachByte(ByteBufProcessor var1) {
        return this.parent.forEachByte(var1);
    }

    @Override
    public int forEachByte(int var1, int var2, ByteBufProcessor var3) {
        return this.parent.forEachByte(var1, var2, var3);
    }

    @Override
    public int forEachByteDesc(ByteBufProcessor var1) {
        return this.parent.forEachByteDesc(var1);
    }

    @Override
    public int forEachByteDesc(int var1, int var2, ByteBufProcessor var3) {
        return this.parent.forEachByteDesc(var1, var2, var3);
    }

    @Override
    public ByteBuf copy() {
        return this.parent.copy();
    }

    @Override
    public ByteBuf copy(int var1, int var2) {
        return this.parent.copy(var1, var2);
    }

    @Override
    public ByteBuf slice() {
        return this.parent.slice();
    }

    @Override
    public ByteBuf slice(int var1, int var2) {
        return this.parent.slice(var1, var2);
    }

    @Override
    public ByteBuf duplicate() {
        return this.parent.duplicate();
    }

    @Override
    public int nioBufferCount() {
        return this.parent.nioBufferCount();
    }

    @Override
    public ByteBuffer nioBuffer() {
        return this.parent.nioBuffer();
    }

    @Override
    public ByteBuffer nioBuffer(int var1, int var2) {
        return this.parent.nioBuffer(var1, var2);
    }

    @Override
    public ByteBuffer internalNioBuffer(int var1, int var2) {
        return this.parent.internalNioBuffer(var1, var2);
    }

    @Override
    public ByteBuffer[] nioBuffers() {
        return this.parent.nioBuffers();
    }

    @Override
    public ByteBuffer[] nioBuffers(int var1, int var2) {
        return this.parent.nioBuffers(var1, var2);
    }

    @Override
    public boolean hasArray() {
        return this.parent.hasArray();
    }

    @Override
    public byte[] array() {
        return this.parent.array();
    }

    @Override
    public int arrayOffset() {
        return this.parent.arrayOffset();
    }

    @Override
    public boolean hasMemoryAddress() {
        return this.parent.hasMemoryAddress();
    }

    @Override
    public long memoryAddress() {
        return this.parent.memoryAddress();
    }

    @Override
    public String toString(Charset var1) {
        return this.parent.toString(var1);
    }

    @Override
    public String toString(int var1, int var2, Charset var3) {
        return this.parent.toString(var1, var2, var3);
    }

    @Override
    public int hashCode() {
        return this.parent.hashCode();
    }

    @Override
    public boolean equals(Object var1) {
        return this.parent.equals(var1);
    }

    @Override
    public int compareTo(ByteBuf var1) {
        return this.parent.compareTo(var1);
    }

    @Override
    public String toString() {
        return this.parent.toString();
    }

    @Override
    public ByteBuf retain(int var1) {
        return this.parent.retain(var1);
    }

    @Override
    public ByteBuf retain() {
        return this.parent.retain();
    }

    @Override
    public int refCnt() {
        return this.parent.refCnt();
    }

    @Override
    public boolean release() {
        return this.parent.release();
    }

    @Override
    public boolean release(int var1) {
        return this.parent.release(var1);
    }
}

