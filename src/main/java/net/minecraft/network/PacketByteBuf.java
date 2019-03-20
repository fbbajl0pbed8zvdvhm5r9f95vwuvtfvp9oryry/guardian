package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import io.netty.util.ByteProcessor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.channels.GatheringByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtReadLimiter;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;

public class PacketByteBuf extends ByteBuf {
    private final ByteBuf delegate;

    public PacketByteBuf(ByteBuf byteBuf) {
        this.delegate = byteBuf;
    }

    public static int getVarIntSizeBytes(int i) {
        for (int j = 1; j < 5; j++) {
            if ((i & -1 << j * 7) == 0) {
                return j;
            }
        }

        return 5;
    }

    public PacketByteBuf writeByteArray(byte[] bs) {
        this.writeVarInt(bs.length);
        this.writeBytes(bs);
        return this;
    }

    public byte[] readByteArray() {
        return this.readByteArray(this.readableBytes());
    }

    public byte[] readByteArray(int i) {
        int j = this.readVarInt();
        if (j > i) {
            throw new DecoderException("ByteArray with size " + j + " is bigger than allowed " + i);
        }

        byte[] bs = new byte[j];
        this.readBytes(bs);
        return bs;
    }

    public PacketByteBuf writeIntArray(int[] is) {
        this.writeVarInt(is.length);

        for (int i : is) {
            this.writeVarInt(i);
        }

        return this;
    }

    public int[] readIntArray() {
        return this.readIntArray(this.readableBytes());
    }

    public int[] readIntArray(int i) {
        int j = this.readVarInt();
        if (j > i) {
            throw new DecoderException("VarIntArray with size " + j + " is bigger than allowed " + i);
        }

        int[] is = new int[j];

        for (int k = 0; k < is.length; k++) {
            is[k] = this.readVarInt();
        }

        return is;
    }

    public PacketByteBuf writeLongArray(long[] ls) {
        this.writeVarInt(ls.length);

        for (long l : ls) {
            this.writeLong(l);
        }

        return this;
    }

    @Environment(EnvType.CLIENT)
    public long[] readLongArray(@Nullable long[] ls) {
        return this.readLongArray(ls, this.readableBytes() / 8);
    }

    @Environment(EnvType.CLIENT)
    public long[] readLongArray(@Nullable long[] ls, int i) {
        int j = this.readVarInt();
        if (ls == null || ls.length != j) {
            if (j > i) {
                throw new DecoderException("LongArray with size " + j + " is bigger than allowed " + i);
            }

            ls = new long[j];
        }

        for (int k = 0; k < ls.length; k++) {
            ls[k] = this.readLong();
        }

        return ls;
    }

    public BlockPos readBlockPos() {
        return BlockPos.fromLong(this.readLong());
    }

    public PacketByteBuf writeBlockPos(BlockPos blockPos) {
        this.writeLong(blockPos.toLong());
        return this;
    }

    @Environment(EnvType.CLIENT)
    public SectionPos readSectionPos() {
        return SectionPos.fromLong(this.readLong());
    }

    public Text readText() {
        return Text.Serializer.fromJson(this.readString(262144));
    }

    public PacketByteBuf writeText(Text text) {
        return this.writeString(Text.Serializer.toJson(text), 262144);
    }

    public <T extends Enum<T>> T readEnum(Class<T> class_) {
        return class_.getEnumConstants()[this.readVarInt()];
    }

    public PacketByteBuf writeEnum(Enum<?> enum_) {
        return this.writeVarInt(enum_.ordinal());
    }

    public int readVarInt() {
        int i = 0;
        int j = 0;

        byte b;
        do {
            b = this.readByte();
            i |= (b & 127) << j++ * 7;
            if (j > 5) {
                throw new RuntimeException("VarInt too big");
            }
        } while ((b & 128) == 128);

        return i;
    }

    public long readVarLong() {
        long l = 0L;
        int i = 0;

        byte b;
        do {
            b = this.readByte();
            l |= (long)(b & 127) << i++ * 7;
            if (i > 10) {
                throw new RuntimeException("VarLong too big");
            }
        } while ((b & 128) == 128);

        return l;
    }

    public PacketByteBuf writeUuid(UUID uUID) {
        this.writeLong(uUID.getMostSignificantBits());
        this.writeLong(uUID.getLeastSignificantBits());
        return this;
    }

    public UUID readUuid() {
        return new UUID(this.readLong(), this.readLong());
    }

    public PacketByteBuf writeVarInt(int i) {
        while ((i & -128) != 0) {
            this.writeByte(i & 127 | 128);
            i >>>= 7;
        }

        this.writeByte(i);
        return this;
    }

    public PacketByteBuf writeVarLong(long l) {
        while ((l & -128L) != 0L) {
            this.writeByte((int)(l & 127L) | 128);
            l >>>= 7;
        }

        this.writeByte((int)l);
        return this;
    }

    public PacketByteBuf writeNbtCompound(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound == null) {
            this.writeByte(0);
        } else {
            try {
                NbtIo.write(nbtCompound, new ByteBufOutputStream(this));
            } catch (IOException iOException) {
                throw new EncoderException(iOException);
            }
        }

        return this;
    }

    @Nullable
    public NbtCompound readNbtCompound() {
        int i = this.readerIndex();
        byte b = this.readByte();
        if (b == 0) {
            return null;
        }

        this.readerIndex(i);

        try {
            return NbtIo.read(new ByteBufInputStream(this), new NbtReadLimiter(2097152L));
        } catch (IOException iOException) {
            throw new EncoderException(iOException);
        }
    }

    public PacketByteBuf writeItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            this.writeBoolean(false);
        } else {
            this.writeBoolean(true);
            Item item = itemStack.getItem();
            this.writeVarInt(Item.getId(item));
            this.writeByte(itemStack.getSize());
            NbtCompound nbtCompound = null;
            if (item.isDamageable() || item.shouldSyncNbt()) {
                nbtCompound = itemStack.getNbt();
            }

            this.writeNbtCompound(nbtCompound);
        }

        return this;
    }

    public ItemStack readItem() {
        if (!this.readBoolean()) {
            return ItemStack.EMPTY;
        }

        int i = this.readVarInt();
        int j = this.readByte();
        ItemStack itemStack = new ItemStack(Item.byId(i), j);
        itemStack.setNbt(this.readNbtCompound());
        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    public String readString() {
        return this.readString(32767);
    }

    public String readString(int i) {
        int j = this.readVarInt();
        if (j > i * 4) {
            throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + j + " > " + i * 4 + ")");
        } else if (j < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        } else {
            String string = this.toString(this.readerIndex(), j, StandardCharsets.UTF_8);
            this.readerIndex(this.readerIndex() + j);
            if (string.length() > i) {
                throw new DecoderException("The received string length is longer than maximum allowed (" + j + " > " + i + ")");
            } else {
                return string;
            }
        }
    }

    public PacketByteBuf writeString(String string) {
        return this.writeString(string, 32767);
    }

    public PacketByteBuf writeString(String string, int i) {
        byte[] bs = string.getBytes(StandardCharsets.UTF_8);
        if (bs.length > i) {
            throw new EncoderException("String too big (was " + bs.length + " bytes encoded, max " + i + ")");
        }

        this.writeVarInt(bs.length);
        this.writeBytes(bs);
        return this;
    }

    public Identifier readIdentifier() {
        return new Identifier(this.readString(32767));
    }

    public PacketByteBuf writeIdentifier(Identifier identifier) {
        this.writeString(identifier.toString());
        return this;
    }

    public Date readDate() {
        return new Date(this.readLong());
    }

    public PacketByteBuf writeDate(Date date) {
        this.writeLong(date.getTime());
        return this;
    }

    public BlockHitResult readBlockHitResult() {
        BlockPos blockPos = this.readBlockPos();
        Direction direction = this.readEnum(Direction.class);
        float f = this.readFloat();
        float g = this.readFloat();
        float h = this.readFloat();
        boolean bl = this.readBoolean();
        return new BlockHitResult(new Vec3d(blockPos.getX() + f, blockPos.getY() + g, blockPos.getZ() + h), direction, blockPos, bl);
    }

    public void writeBlockHitResult(BlockHitResult blockHitResult) {
        BlockPos blockPos = blockHitResult.getPos();
        this.writeBlockPos(blockPos);
        this.writeEnum(blockHitResult.getFace());
        Vec3d vec3d = blockHitResult.getFacePos();
        this.writeFloat((float)(vec3d.x - blockPos.getX()));
        this.writeFloat((float)(vec3d.y - blockPos.getY()));
        this.writeFloat((float)(vec3d.z - blockPos.getZ()));
        this.writeBoolean(blockHitResult.isInside());
    }

    @Override
    public int capacity() {
        return this.delegate.capacity();
    }

    @Override
    public ByteBuf capacity(int i) {
        return this.delegate.capacity(i);
    }

    @Override
    public int maxCapacity() {
        return this.delegate.maxCapacity();
    }

    @Override
    public ByteBufAllocator alloc() {
        return this.delegate.alloc();
    }

    @Override
    public ByteOrder order() {
        return this.delegate.order();
    }

    @Override
    public ByteBuf order(ByteOrder byteOrder) {
        return this.delegate.order(byteOrder);
    }

    @Override
    public ByteBuf unwrap() {
        return this.delegate.unwrap();
    }

    @Override
    public boolean isDirect() {
        return this.delegate.isDirect();
    }

    @Override
    public boolean isReadOnly() {
        return this.delegate.isReadOnly();
    }

    @Override
    public ByteBuf asReadOnly() {
        return this.delegate.asReadOnly();
    }

    @Override
    public int readerIndex() {
        return this.delegate.readerIndex();
    }

    @Override
    public ByteBuf readerIndex(int i) {
        return this.delegate.readerIndex(i);
    }

    @Override
    public int writerIndex() {
        return this.delegate.writerIndex();
    }

    @Override
    public ByteBuf writerIndex(int i) {
        return this.delegate.writerIndex(i);
    }

    @Override
    public ByteBuf setIndex(int i, int j) {
        return this.delegate.setIndex(i, j);
    }

    @Override
    public int readableBytes() {
        return this.delegate.readableBytes();
    }

    @Override
    public int writableBytes() {
        return this.delegate.writableBytes();
    }

    @Override
    public int maxWritableBytes() {
        return this.delegate.maxWritableBytes();
    }

    @Override
    public boolean isReadable() {
        return this.delegate.isReadable();
    }

    @Override
    public boolean isReadable(int i) {
        return this.delegate.isReadable(i);
    }

    @Override
    public boolean isWritable() {
        return this.delegate.isWritable();
    }

    @Override
    public boolean isWritable(int i) {
        return this.delegate.isWritable(i);
    }

    @Override
    public ByteBuf clear() {
        return this.delegate.clear();
    }

    @Override
    public ByteBuf markReaderIndex() {
        return this.delegate.markReaderIndex();
    }

    @Override
    public ByteBuf resetReaderIndex() {
        return this.delegate.resetReaderIndex();
    }

    @Override
    public ByteBuf markWriterIndex() {
        return this.delegate.markWriterIndex();
    }

    @Override
    public ByteBuf resetWriterIndex() {
        return this.delegate.resetWriterIndex();
    }

    @Override
    public ByteBuf discardReadBytes() {
        return this.delegate.discardReadBytes();
    }

    @Override
    public ByteBuf discardSomeReadBytes() {
        return this.delegate.discardSomeReadBytes();
    }

    @Override
    public ByteBuf ensureWritable(int i) {
        return this.delegate.ensureWritable(i);
    }

    @Override
    public int ensureWritable(int i, boolean bl) {
        return this.delegate.ensureWritable(i, bl);
    }

    @Override
    public boolean getBoolean(int i) {
        return this.delegate.getBoolean(i);
    }

    @Override
    public byte getByte(int i) {
        return this.delegate.getByte(i);
    }

    @Override
    public short getUnsignedByte(int i) {
        return this.delegate.getUnsignedByte(i);
    }

    @Override
    public short getShort(int i) {
        return this.delegate.getShort(i);
    }

    @Override
    public short getShortLE(int i) {
        return this.delegate.getShortLE(i);
    }

    @Override
    public int getUnsignedShort(int i) {
        return this.delegate.getUnsignedShort(i);
    }

    @Override
    public int getUnsignedShortLE(int i) {
        return this.delegate.getUnsignedShortLE(i);
    }

    @Override
    public int getMedium(int i) {
        return this.delegate.getMedium(i);
    }

    @Override
    public int getMediumLE(int i) {
        return this.delegate.getMediumLE(i);
    }

    @Override
    public int getUnsignedMedium(int i) {
        return this.delegate.getUnsignedMedium(i);
    }

    @Override
    public int getUnsignedMediumLE(int i) {
        return this.delegate.getUnsignedMediumLE(i);
    }

    @Override
    public int getInt(int i) {
        return this.delegate.getInt(i);
    }

    @Override
    public int getIntLE(int i) {
        return this.delegate.getIntLE(i);
    }

    @Override
    public long getUnsignedInt(int i) {
        return this.delegate.getUnsignedInt(i);
    }

    @Override
    public long getUnsignedIntLE(int i) {
        return this.delegate.getUnsignedIntLE(i);
    }

    @Override
    public long getLong(int i) {
        return this.delegate.getLong(i);
    }

    @Override
    public long getLongLE(int i) {
        return this.delegate.getLongLE(i);
    }

    @Override
    public char getChar(int i) {
        return this.delegate.getChar(i);
    }

    @Override
    public float getFloat(int i) {
        return this.delegate.getFloat(i);
    }

    @Override
    public double getDouble(int i) {
        return this.delegate.getDouble(i);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf) {
        return this.delegate.getBytes(i, byteBuf);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf, int j) {
        return this.delegate.getBytes(i, byteBuf, j);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf, int j, int k) {
        return this.delegate.getBytes(i, byteBuf, j, k);
    }

    @Override
    public ByteBuf getBytes(int i, byte[] bs) {
        return this.delegate.getBytes(i, bs);
    }

    @Override
    public ByteBuf getBytes(int i, byte[] bs, int j, int k) {
        return this.delegate.getBytes(i, bs, j, k);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuffer byteBuffer) {
        return this.delegate.getBytes(i, byteBuffer);
    }

    @Override
    public ByteBuf getBytes(int i, OutputStream outputStream, int j) throws IOException {
        return this.delegate.getBytes(i, outputStream, j);
    }

    @Override
    public int getBytes(int i, GatheringByteChannel gatheringByteChannel, int j) throws IOException {
        return this.delegate.getBytes(i, gatheringByteChannel, j);
    }

    @Override
    public int getBytes(int i, FileChannel fileChannel, long l, int j) throws IOException {
        return this.delegate.getBytes(i, fileChannel, l, j);
    }

    @Override
    public CharSequence getCharSequence(int i, int j, Charset charset) {
        return this.delegate.getCharSequence(i, j, charset);
    }

    @Override
    public ByteBuf setBoolean(int i, boolean bl) {
        return this.delegate.setBoolean(i, bl);
    }

    @Override
    public ByteBuf setByte(int i, int j) {
        return this.delegate.setByte(i, j);
    }

    @Override
    public ByteBuf setShort(int i, int j) {
        return this.delegate.setShort(i, j);
    }

    @Override
    public ByteBuf setShortLE(int i, int j) {
        return this.delegate.setShortLE(i, j);
    }

    @Override
    public ByteBuf setMedium(int i, int j) {
        return this.delegate.setMedium(i, j);
    }

    @Override
    public ByteBuf setMediumLE(int i, int j) {
        return this.delegate.setMediumLE(i, j);
    }

    @Override
    public ByteBuf setInt(int i, int j) {
        return this.delegate.setInt(i, j);
    }

    @Override
    public ByteBuf setIntLE(int i, int j) {
        return this.delegate.setIntLE(i, j);
    }

    @Override
    public ByteBuf setLong(int i, long l) {
        return this.delegate.setLong(i, l);
    }

    @Override
    public ByteBuf setLongLE(int i, long l) {
        return this.delegate.setLongLE(i, l);
    }

    @Override
    public ByteBuf setChar(int i, int j) {
        return this.delegate.setChar(i, j);
    }

    @Override
    public ByteBuf setFloat(int i, float f) {
        return this.delegate.setFloat(i, f);
    }

    @Override
    public ByteBuf setDouble(int i, double d) {
        return this.delegate.setDouble(i, d);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf) {
        return this.delegate.setBytes(i, byteBuf);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf, int j) {
        return this.delegate.setBytes(i, byteBuf, j);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf, int j, int k) {
        return this.delegate.setBytes(i, byteBuf, j, k);
    }

    @Override
    public ByteBuf setBytes(int i, byte[] bs) {
        return this.delegate.setBytes(i, bs);
    }

    @Override
    public ByteBuf setBytes(int i, byte[] bs, int j, int k) {
        return this.delegate.setBytes(i, bs, j, k);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuffer byteBuffer) {
        return this.delegate.setBytes(i, byteBuffer);
    }

    @Override
    public int setBytes(int i, InputStream inputStream, int j) throws IOException {
        return this.delegate.setBytes(i, inputStream, j);
    }

    @Override
    public int setBytes(int i, ScatteringByteChannel scatteringByteChannel, int j) throws IOException {
        return this.delegate.setBytes(i, scatteringByteChannel, j);
    }

    @Override
    public int setBytes(int i, FileChannel fileChannel, long l, int j) throws IOException {
        return this.delegate.setBytes(i, fileChannel, l, j);
    }

    @Override
    public ByteBuf setZero(int i, int j) {
        return this.delegate.setZero(i, j);
    }

    @Override
    public int setCharSequence(int i, CharSequence charSequence, Charset charset) {
        return this.delegate.setCharSequence(i, charSequence, charset);
    }

    @Override
    public boolean readBoolean() {
        return this.delegate.readBoolean();
    }

    @Override
    public byte readByte() {
        return this.delegate.readByte();
    }

    @Override
    public short readUnsignedByte() {
        return this.delegate.readUnsignedByte();
    }

    @Override
    public short readShort() {
        return this.delegate.readShort();
    }

    @Override
    public short readShortLE() {
        return this.delegate.readShortLE();
    }

    @Override
    public int readUnsignedShort() {
        return this.delegate.readUnsignedShort();
    }

    @Override
    public int readUnsignedShortLE() {
        return this.delegate.readUnsignedShortLE();
    }

    @Override
    public int readMedium() {
        return this.delegate.readMedium();
    }

    @Override
    public int readMediumLE() {
        return this.delegate.readMediumLE();
    }

    @Override
    public int readUnsignedMedium() {
        return this.delegate.readUnsignedMedium();
    }

    @Override
    public int readUnsignedMediumLE() {
        return this.delegate.readUnsignedMediumLE();
    }

    @Override
    public int readInt() {
        return this.delegate.readInt();
    }

    @Override
    public int readIntLE() {
        return this.delegate.readIntLE();
    }

    @Override
    public long readUnsignedInt() {
        return this.delegate.readUnsignedInt();
    }

    @Override
    public long readUnsignedIntLE() {
        return this.delegate.readUnsignedIntLE();
    }

    @Override
    public long readLong() {
        return this.delegate.readLong();
    }

    @Override
    public long readLongLE() {
        return this.delegate.readLongLE();
    }

    @Override
    public char readChar() {
        return this.delegate.readChar();
    }

    @Override
    public float readFloat() {
        return this.delegate.readFloat();
    }

    @Override
    public double readDouble() {
        return this.delegate.readDouble();
    }

    @Override
    public ByteBuf readBytes(int i) {
        return this.delegate.readBytes(i);
    }

    @Override
    public ByteBuf readSlice(int i) {
        return this.delegate.readSlice(i);
    }

    @Override
    public ByteBuf readRetainedSlice(int i) {
        return this.delegate.readRetainedSlice(i);
    }

    @Override
    public ByteBuf readBytes(ByteBuf byteBuf) {
        return this.delegate.readBytes(byteBuf);
    }

    @Override
    public ByteBuf readBytes(ByteBuf byteBuf, int i) {
        return this.delegate.readBytes(byteBuf, i);
    }

    @Override
    public ByteBuf readBytes(ByteBuf byteBuf, int i, int j) {
        return this.delegate.readBytes(byteBuf, i, j);
    }

    @Override
    public ByteBuf readBytes(byte[] bs) {
        return this.delegate.readBytes(bs);
    }

    @Override
    public ByteBuf readBytes(byte[] bs, int i, int j) {
        return this.delegate.readBytes(bs, i, j);
    }

    @Override
    public ByteBuf readBytes(ByteBuffer byteBuffer) {
        return this.delegate.readBytes(byteBuffer);
    }

    @Override
    public ByteBuf readBytes(OutputStream outputStream, int i) throws IOException {
        return this.delegate.readBytes(outputStream, i);
    }

    @Override
    public int readBytes(GatheringByteChannel gatheringByteChannel, int i) throws IOException {
        return this.delegate.readBytes(gatheringByteChannel, i);
    }

    @Override
    public CharSequence readCharSequence(int i, Charset charset) {
        return this.delegate.readCharSequence(i, charset);
    }

    @Override
    public int readBytes(FileChannel fileChannel, long l, int i) throws IOException {
        return this.delegate.readBytes(fileChannel, l, i);
    }

    @Override
    public ByteBuf skipBytes(int i) {
        return this.delegate.skipBytes(i);
    }

    @Override
    public ByteBuf writeBoolean(boolean bl) {
        return this.delegate.writeBoolean(bl);
    }

    @Override
    public ByteBuf writeByte(int i) {
        return this.delegate.writeByte(i);
    }

    @Override
    public ByteBuf writeShort(int i) {
        return this.delegate.writeShort(i);
    }

    @Override
    public ByteBuf writeShortLE(int i) {
        return this.delegate.writeShortLE(i);
    }

    @Override
    public ByteBuf writeMedium(int i) {
        return this.delegate.writeMedium(i);
    }

    @Override
    public ByteBuf writeMediumLE(int i) {
        return this.delegate.writeMediumLE(i);
    }

    @Override
    public ByteBuf writeInt(int i) {
        return this.delegate.writeInt(i);
    }

    @Override
    public ByteBuf writeIntLE(int i) {
        return this.delegate.writeIntLE(i);
    }

    @Override
    public ByteBuf writeLong(long l) {
        return this.delegate.writeLong(l);
    }

    @Override
    public ByteBuf writeLongLE(long l) {
        return this.delegate.writeLongLE(l);
    }

    @Override
    public ByteBuf writeChar(int i) {
        return this.delegate.writeChar(i);
    }

    @Override
    public ByteBuf writeFloat(float f) {
        return this.delegate.writeFloat(f);
    }

    @Override
    public ByteBuf writeDouble(double d) {
        return this.delegate.writeDouble(d);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf byteBuf) {
        return this.delegate.writeBytes(byteBuf);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf byteBuf, int i) {
        return this.delegate.writeBytes(byteBuf, i);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf byteBuf, int i, int j) {
        return this.delegate.writeBytes(byteBuf, i, j);
    }

    @Override
    public ByteBuf writeBytes(byte[] bs) {
        return this.delegate.writeBytes(bs);
    }

    @Override
    public ByteBuf writeBytes(byte[] bs, int i, int j) {
        return this.delegate.writeBytes(bs, i, j);
    }

    @Override
    public ByteBuf writeBytes(ByteBuffer byteBuffer) {
        return this.delegate.writeBytes(byteBuffer);
    }

    @Override
    public int writeBytes(InputStream inputStream, int i) throws IOException {
        return this.delegate.writeBytes(inputStream, i);
    }

    @Override
    public int writeBytes(ScatteringByteChannel scatteringByteChannel, int i) throws IOException {
        return this.delegate.writeBytes(scatteringByteChannel, i);
    }

    @Override
    public int writeBytes(FileChannel fileChannel, long l, int i) throws IOException {
        return this.delegate.writeBytes(fileChannel, l, i);
    }

    @Override
    public ByteBuf writeZero(int i) {
        return this.delegate.writeZero(i);
    }

    @Override
    public int writeCharSequence(CharSequence charSequence, Charset charset) {
        return this.delegate.writeCharSequence(charSequence, charset);
    }

    @Override
    public int indexOf(int i, int j, byte b) {
        return this.delegate.indexOf(i, j, b);
    }

    @Override
    public int bytesBefore(byte b) {
        return this.delegate.bytesBefore(b);
    }

    @Override
    public int bytesBefore(int i, byte b) {
        return this.delegate.bytesBefore(i, b);
    }

    @Override
    public int bytesBefore(int i, int j, byte b) {
        return this.delegate.bytesBefore(i, j, b);
    }

    @Override
    public int forEachByte(ByteProcessor byteProcessor) {
        return this.delegate.forEachByte(byteProcessor);
    }

    @Override
    public int forEachByte(int i, int j, ByteProcessor byteProcessor) {
        return this.delegate.forEachByte(i, j, byteProcessor);
    }

    @Override
    public int forEachByteDesc(ByteProcessor byteProcessor) {
        return this.delegate.forEachByteDesc(byteProcessor);
    }

    @Override
    public int forEachByteDesc(int i, int j, ByteProcessor byteProcessor) {
        return this.delegate.forEachByteDesc(i, j, byteProcessor);
    }

    @Override
    public ByteBuf copy() {
        return this.delegate.copy();
    }

    @Override
    public ByteBuf copy(int i, int j) {
        return this.delegate.copy(i, j);
    }

    @Override
    public ByteBuf slice() {
        return this.delegate.slice();
    }

    @Override
    public ByteBuf retainedSlice() {
        return this.delegate.retainedSlice();
    }

    @Override
    public ByteBuf slice(int i, int j) {
        return this.delegate.slice(i, j);
    }

    @Override
    public ByteBuf retainedSlice(int i, int j) {
        return this.delegate.retainedSlice(i, j);
    }

    @Override
    public ByteBuf duplicate() {
        return this.delegate.duplicate();
    }

    @Override
    public ByteBuf retainedDuplicate() {
        return this.delegate.retainedDuplicate();
    }

    @Override
    public int nioBufferCount() {
        return this.delegate.nioBufferCount();
    }

    @Override
    public ByteBuffer nioBuffer() {
        return this.delegate.nioBuffer();
    }

    @Override
    public ByteBuffer nioBuffer(int i, int j) {
        return this.delegate.nioBuffer(i, j);
    }

    @Override
    public ByteBuffer internalNioBuffer(int i, int j) {
        return this.delegate.internalNioBuffer(i, j);
    }

    @Override
    public ByteBuffer[] nioBuffers() {
        return this.delegate.nioBuffers();
    }

    @Override
    public ByteBuffer[] nioBuffers(int i, int j) {
        return this.delegate.nioBuffers(i, j);
    }

    @Override
    public boolean hasArray() {
        return this.delegate.hasArray();
    }

    @Override
    public byte[] array() {
        return this.delegate.array();
    }

    @Override
    public int arrayOffset() {
        return this.delegate.arrayOffset();
    }

    @Override
    public boolean hasMemoryAddress() {
        return this.delegate.hasMemoryAddress();
    }

    @Override
    public long memoryAddress() {
        return this.delegate.memoryAddress();
    }

    @Override
    public String toString(Charset charset) {
        return this.delegate.toString(charset);
    }

    @Override
    public String toString(int i, int j, Charset charset) {
        return this.delegate.toString(i, j, charset);
    }

    @Override
    public int hashCode() {
        return this.delegate.hashCode();
    }

    @Override
    public boolean equals(Object object) {
        return this.delegate.equals(object);
    }

    @Override
    public int compareTo(ByteBuf byteBuf) {
        return this.delegate.compareTo(byteBuf);
    }

    @Override
    public String toString() {
        return this.delegate.toString();
    }

    @Override
    public ByteBuf retain(int i) {
        return this.delegate.retain(i);
    }

    @Override
    public ByteBuf retain() {
        return this.delegate.retain();
    }

    @Override
    public ByteBuf touch() {
        return this.delegate.touch();
    }

    @Override
    public ByteBuf touch(Object object) {
        return this.delegate.touch(object);
    }

    @Override
    public int refCnt() {
        return this.delegate.refCnt();
    }

    @Override
    public boolean release() {
        return this.delegate.release();
    }

    @Override
    public boolean release(int i) {
        return this.delegate.release(i);
    }
}

