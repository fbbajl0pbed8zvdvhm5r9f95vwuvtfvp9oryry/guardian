package net.minecraft.network;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import io.netty.util.ByteProcessor;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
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
import java.util.BitSet;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class FriendlyByteBuf extends ByteBuf {
    private static final int MAX_VARINT_SIZE = 5;
    private static final int MAX_VARLONG_SIZE = 10;
    private static final int DEFAULT_NBT_QUOTA = 2097152;
    private final ByteBuf source;
    public static final short MAX_STRING_LENGTH = 32767;
    public static final int MAX_COMPONENT_STRING_LENGTH = 262144;

    public FriendlyByteBuf(ByteBuf byteBuf) {
        this.source = byteBuf;
    }

    /**
     * Calculates the number of bytes ({@code [1-5]}) required to fit the supplied int if it were to be read/written using readVarInt/writeVarInt
     */
    public static int getVarIntSize(int input) {
        for (int i = 1; i < 5; i++) {
            if ((input & -1 << i * 7) == 0) {
                return i;
            }
        }

        return 5;
    }

    /**
     * Calculates the number of bytes ({@code [1-10]} required to fit the supplied long if it were to be read/written using readVarLong / writeVarLong
     */
    public static int getVarLongSize(long l) {
        for (int i = 1; i < 10; i++) {
            if ((l & -1L << i * 7) == 0L) {
                return i;
            }
        }

        return 10;
    }

    /**
     * Read a value of type {@code T} from this buffer using the given Codec.
     * NBT is used under the hood to read the data.
     * 
     * @see #writeWithCodec
     */
    public <T> T readWithCodec(Codec<T> codec) {
        CompoundTag compoundTag = this.readAnySizeNbt();
        DataResult<T> dataResult = codec.parse(NbtOps.INSTANCE, compoundTag);
        dataResult.error().ifPresent(partialResult -> {
            throw new EncoderException("Failed to decode: " + partialResult.message() + " " + compoundTag);
        });
        return dataResult.result().get();
    }

    /**
     * Write a value of type {@code T} to this buffer using the given Codec.
     * NBT is used under the hood to write the data.
     * 
     * @see #readWithCodec
     */
    public <T> void writeWithCodec(Codec<T> codec, T object) {
        DataResult<Tag> dataResult = codec.encodeStart(NbtOps.INSTANCE, object);
        dataResult.error().ifPresent(partialResult -> {
            throw new EncoderException("Failed to encode: " + partialResult.message() + " " + object);
        });
        this.writeNbt((CompoundTag)dataResult.result().get());
    }

    public static <T> IntFunction<T> limitValue(IntFunction<T> intFunction, int i) {
        return j -> {
            if (j > i) {
                throw new DecoderException("Value " + j + " is larger than limit " + i);
            } else {
                return intFunction.apply(j);
            }
        };
    }

    /**
     * Read a collection from this buffer. First a new collection is created given the number of elements using {@code collectionFactory}.
     * Then every element is read using {@code elementReader}.
     * 
     * @see #writeCollection
     */
    public <T, C extends Collection<T>> C readCollection(IntFunction<C> collectionFactory, Function<FriendlyByteBuf, T> elementReader) {
        int i = this.readVarInt();
        C collection = (C)collectionFactory.apply(i);

        for (int j = 0; j < i; j++) {
            collection.add(elementReader.apply(this));
        }

        return collection;
    }

    /**
     * Write a collection to this buffer. Every element is encoded in order using {@code elementWriter}.
     * 
     * @see #readCollection
     */
    public <T> void writeCollection(Collection<T> collection, BiConsumer<FriendlyByteBuf, T> elementWriter) {
        this.writeVarInt(collection.size());

        for (T object : collection) {
            elementWriter.accept(this, object);
        }
    }

    /**
     * Read a List from this buffer. First a new list is created given the number of elements.
     * Then every element is read using {@code elementReader}.
     * 
     * @see #writeCollection
     */
    public <T> List<T> readList(Function<FriendlyByteBuf, T> elementReader) {
        return this.readCollection(Lists::newArrayListWithCapacity, elementReader);
    }

    /**
     * Read an IntList of VarInts from this buffer.
     * 
     * @see #writeIntIdList
     */
    public IntList readIntIdList() {
        int i = this.readVarInt();
        IntList intList = new IntArrayList();

        for (int j = 0; j < i; j++) {
            intList.add(this.readVarInt());
        }

        return intList;
    }

    /**
     * Write an IntList to this buffer. Every element is encoded as a VarInt.
     * 
     * @see #readIntIdList
     */
    public void writeIntIdList(IntList intList) {
        this.writeVarInt(intList.size());
        intList.forEach(this::writeVarInt);
    }

    /**
     * Read a Map from this buffer. First a new Map is created given the number of elements using {@code mapFactory}.
     * Then all keys and values are read using the given {@code keyReader} and {@code valueReader}.
     * 
     * @see #writeMap
     */
    public <K, V, M extends Map<K, V>> M readMap(IntFunction<M> mapFactory, Function<FriendlyByteBuf, K> keyReader, Function<FriendlyByteBuf, V> valueReader) {
        int i = this.readVarInt();
        M map = (M)mapFactory.apply(i);

        for (int j = 0; j < i; j++) {
            K object = keyReader.apply(this);
            V object2 = valueReader.apply(this);
            map.put(object, object2);
        }

        return map;
    }

    /**
     * Read a Map from this buffer. First a new HashMap is created.
     * Then all keys and values are read using the given {@code keyReader} and {@code valueReader}.
     * 
     * @see #writeMap
     */
    public <K, V> Map<K, V> readMap(Function<FriendlyByteBuf, K> keyReader, Function<FriendlyByteBuf, V> valueReader) {
        return this.readMap(Maps::newHashMapWithExpectedSize, keyReader, valueReader);
    }

    /**
     * Write a Map to this buffer. First the size of the map is written as a VarInt.
     * Then all keys and values are written using the given {@code keyWriter} and {@code valueWriter}.
     * 
     * @see #readMap
     */
    public <K, V> void writeMap(Map<K, V> map, BiConsumer<FriendlyByteBuf, K> keyWriter, BiConsumer<FriendlyByteBuf, V> valueWriter) {
        this.writeVarInt(map.size());
        map.forEach((object, object2) -> {
            keyWriter.accept(this, (K)object);
            valueWriter.accept(this, (V)object2);
        });
    }

    /**
     * Read a VarInt N from this buffer, then reads N values by calling {@code reader}.
     */
    public void readWithCount(Consumer<FriendlyByteBuf> reader) {
        int i = this.readVarInt();

        for (int j = 0; j < i; j++) {
            reader.accept(this);
        }
    }

    public <T> void writeOptional(Optional<T> optional, BiConsumer<FriendlyByteBuf, T> biConsumer) {
        if (optional.isPresent()) {
            this.writeBoolean(true);
            biConsumer.accept(this, optional.get());
        } else {
            this.writeBoolean(false);
        }
    }

    public <T> Optional<T> readOptional(Function<FriendlyByteBuf, T> function) {
        return this.readBoolean() ? Optional.of(function.apply(this)) : Optional.empty();
    }

    public byte[] readByteArray() {
        return this.readByteArray(this.readableBytes());
    }

    public FriendlyByteBuf writeByteArray(byte[] array) {
        this.writeVarInt(array.length);
        this.writeBytes(array);
        return this;
    }

    public byte[] readByteArray(int maxLength) {
        int i = this.readVarInt();
        if (i > maxLength) {
            throw new DecoderException("ByteArray with size " + i + " is bigger than allowed " + maxLength);
        }

        byte[] bs = new byte[i];
        this.readBytes(bs);
        return bs;
    }

    /**
     * Writes an array of VarInts to the buffer, prefixed by the length of the array (as a VarInt).
     * 
     * @see #readVarIntArray
     */
    public FriendlyByteBuf writeVarIntArray(int[] array) {
        this.writeVarInt(array.length);

        for (int i : array) {
            this.writeVarInt(i);
        }

        return this;
    }

    /**
     * Reads an array of VarInts from this buffer.
     * 
     * @see #writeVarIntArray
     */
    public int[] readVarIntArray() {
        return this.readVarIntArray(this.readableBytes());
    }

    /**
     * Reads an array of VarInts with a maximum length from this buffer.
     * 
     * @see #writeVarIntArray
     */
    public int[] readVarIntArray(int maxLength) {
        int i = this.readVarInt();
        if (i > maxLength) {
            throw new DecoderException("VarIntArray with size " + i + " is bigger than allowed " + maxLength);
        }

        int[] is = new int[i];

        for (int j = 0; j < is.length; j++) {
            is[j] = this.readVarInt();
        }

        return is;
    }

    /**
     * Writes an array of longs to the buffer, prefixed by the length of the array (as a VarInt).
     * 
     * @see #readLongArray
     */
    public FriendlyByteBuf writeLongArray(long[] array) {
        this.writeVarInt(array.length);

        for (long l : array) {
            this.writeLong(l);
        }

        return this;
    }

    /**
     * Reads a length-prefixed array of longs from the buffer.
     */
    public long[] readLongArray() {
        return this.readLongArray(null);
    }

    /**
     * Reads a length-prefixed array of longs from the buffer.
     * Will try to use the given long[] if possible. Note that if an array with the correct size is given, maxLength is ignored.
     */
    public long[] readLongArray(@Nullable long[] array) {
        return this.readLongArray(array, this.readableBytes() / 8);
    }

    /**
     * Reads a length-prefixed array of longs with a maximum length from the buffer.
     * Will try to use the given long[] if possible. Note that if an array with the correct size is given, maxLength is ignored.
     */
    public long[] readLongArray(@Nullable long[] array, int maxLength) {
        int i = this.readVarInt();
        if (array == null || array.length != i) {
            if (i > maxLength) {
                throw new DecoderException("LongArray with size " + i + " is bigger than allowed " + maxLength);
            }

            array = new long[i];
        }

        for (int j = 0; j < array.length; j++) {
            array[j] = this.readLong();
        }

        return array;
    }

    @VisibleForTesting
    public byte[] accessByteBufWithCorrectSize() {
        int i = this.writerIndex();
        byte[] bs = new byte[i];
        this.getBytes(0, bs);
        return bs;
    }

    /**
     * Reads a BlockPos encoded as a long from the buffer.
     * 
     * @see #writeBlockPos
     */
    public BlockPos readBlockPos() {
        return BlockPos.of(this.readLong());
    }

    /**
     * Writes a BlockPos encoded as a long to the buffer.
     * 
     * @see #readBlockPos
     */
    public FriendlyByteBuf writeBlockPos(BlockPos pos) {
        this.writeLong(pos.asLong());
        return this;
    }

    /**
     * Reads a ChunkPos encoded as a long from the buffer.
     * 
     * @see #writeChunkPos
     */
    public ChunkPos readChunkPos() {
        return new ChunkPos(this.readLong());
    }

    /**
     * Writes a ChunkPos encoded as a long to the buffer.
     * 
     * @see #readChunkPos
     */
    public FriendlyByteBuf writeChunkPos(ChunkPos chunkPos) {
        this.writeLong(chunkPos.toLong());
        return this;
    }

    /**
     * Reads a SectionPos encoded as a long from the buffer.
     * 
     * @see #writeSectionPos
     */
    public SectionPos readSectionPos() {
        return SectionPos.of(this.readLong());
    }

    /**
     * Writes a SectionPos encoded as a long to the buffer.
     * 
     * @see #readSectionPos
     */
    public FriendlyByteBuf writeSectionPos(SectionPos sectionPos) {
        this.writeLong(sectionPos.asLong());
        return this;
    }

    /**
     * Reads a Component encoded as a JSON string from the buffer.
     * 
     * @see #writeComponent
     */
    public Component readComponent() {
        return Component.Serializer.fromJson(this.readUtf(262144));
    }

    /**
     * Writes a Component encoded as a JSON string to the buffer.
     * 
     * @see #readComponent
     */
    public FriendlyByteBuf writeComponent(Component component) {
        return this.writeUtf(Component.Serializer.toJson(component), 262144);
    }

    /**
     * Reads an enum of the given type T using the ordinal encoded as a VarInt from the buffer.
     * 
     * @see #writeEnum
     */
    public <T extends Enum<T>> T readEnum(Class<T> enumClass) {
        return enumClass.getEnumConstants()[this.readVarInt()];
    }

    /**
     * Writes an enum of the given type T using the ordinal encoded as a VarInt to the buffer.
     * 
     * @see #readEnum
     */
    public FriendlyByteBuf writeEnum(Enum<?> value) {
        return this.writeVarInt(value.ordinal());
    }

    /**
     * Reads a compressed int from the buffer. To do so it maximally reads 5 byte-sized chunks whose most significant bit dictates whether another byte should be read.
     * 
     * @see #writeVarInt
     */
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

    /**
     * Reads a compressed long from the buffer. To do so it maximally reads 10 byte-sized chunks whose most significant bit dictates whether another byte should be read.
     * 
     * @see #writeVarLong
     */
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

    /**
     * Writes a UUID encoded as two longs to this buffer.
     * 
     * @see #readUUID
     */
    public FriendlyByteBuf writeUUID(UUID uuid) {
        this.writeLong(uuid.getMostSignificantBits());
        this.writeLong(uuid.getLeastSignificantBits());
        return this;
    }

    /**
     * Reads a UUID encoded as two longs from this buffer.
     * 
     * @see #writeUUID
     */
    public UUID readUUID() {
        return new UUID(this.readLong(), this.readLong());
    }

    /**
     * Writes a compressed int to the buffer. The smallest number of bytes to fit the passed int will be written. Of each such byte only 7 bits will be used to describe the actual value since its most significant bit dictates whether the next byte is part of that same int. Micro-optimization for int values that are usually small.
     */
    public FriendlyByteBuf writeVarInt(int input) {
        while ((input & -128) != 0) {
            this.writeByte(input & 127 | 128);
            input >>>= 7;
        }

        this.writeByte(input);
        return this;
    }

    /**
     * Writes a compressed long to the buffer. The smallest number of bytes to fit the passed long will be written. Of each such byte only 7 bits will be used to describe the actual value since its most significant bit dictates whether the next byte is part of that same long. Micro-optimization for long values that are usually small.
     */
    public FriendlyByteBuf writeVarLong(long value) {
        while ((value & -128L) != 0L) {
            this.writeByte((int)(value & 127L) | 128);
            value >>>= 7;
        }

        this.writeByte((int)value);
        return this;
    }

    /**
     * Writes the given NBT CompoundTag to this buffer.
     * {@code null} is a valid value and can be encoded by this method.
     * 
     * @see #readNbt()
     * @see #readAnySizeNbt
     * @see #readNbt(NbtAccounter)
     */
    public FriendlyByteBuf writeNbt(@Nullable CompoundTag nbt) {
        if (nbt == null) {
            this.writeByte(0);
        } else {
            try {
                NbtIo.write(nbt, new ByteBufOutputStream(this));
            } catch (IOException iOException) {
                throw new EncoderException(iOException);
            }
        }

        return this;
    }

    /**
     * Reads a NBT CompoundTag from this buffer.
     * {@code null} is a valid value and may be returned.
     * 
     * This method will read a maximum of 0x200000 bytes.
     * 
     * @see #writeNbt
     * @see #readAnySizeNbt
     * @see #readNbt(NbtAccounter)
     */
    @Nullable
    public CompoundTag readNbt() {
        return this.readNbt(new NbtAccounter(2097152L));
    }

    /**
     * Reads a NBT CompoundTag from this buffer.
     * {@code null} is a valid value and may be returned.
     * 
     * This method has no size limit on the NBT data.
     * 
     * @see #writeNbt
     * @see #readNbt()
     * @see #readNbt(NbtAccounter)
     */
    @Nullable
    public CompoundTag readAnySizeNbt() {
        return this.readNbt(NbtAccounter.UNLIMITED);
    }

    /**
     * Reads a NBT CompoundTag from this buffer.
     * {@code null} is a valid value and may be returned.
     * 
     * This method limits the size of the data using the given {@code NbtAccounter}.
     * 
     * @see #writeNbt
     * @see #readNbt()
     * @see #readAnySizeNbt
     */
    @Nullable
    public CompoundTag readNbt(NbtAccounter nbtAccounter) {
        int i = this.readerIndex();
        byte b = this.readByte();
        if (b == 0) {
            return null;
        }

        this.readerIndex(i);

        try {
            return NbtIo.read(new ByteBufInputStream(this), nbtAccounter);
        } catch (IOException iOException) {
            throw new EncoderException(iOException);
        }
    }

    /**
     * Writes an ItemStack to this buffer.
     * 
     * @see #readItem
     */
    public FriendlyByteBuf writeItem(ItemStack stack) {
        if (stack.isEmpty()) {
            this.writeBoolean(false);
        } else {
            this.writeBoolean(true);
            Item item = stack.getItem();
            this.writeVarInt(Item.getId(item));
            this.writeByte(stack.getCount());
            CompoundTag compoundTag = null;
            if (item.canBeDepleted() || item.shouldOverrideMultiplayerNbt()) {
                compoundTag = stack.getTag();
            }

            this.writeNbt(compoundTag);
        }

        return this;
    }

    /**
     * Reads an ItemStack from this buffer.
     * 
     * @see #writeItem
     */
    public ItemStack readItem() {
        if (!this.readBoolean()) {
            return ItemStack.EMPTY;
        }

        int i = this.readVarInt();
        int j = this.readByte();
        ItemStack itemStack = new ItemStack(Item.byId(i), j);
        itemStack.setTag(this.readNbt());
        return itemStack;
    }

    /**
     * Reads a String with a maximum length of {@code Short.MAX_VALUE}.
     * 
     * @see #readUtf(int)
     * @see #writeUtf
     */
    public String readUtf() {
        return this.readUtf(32767);
    }

    /**
     * Reads a string with a maximum length from this buffer.
     * 
     * @see #writeUtf
     */
    public String readUtf(int maxLength) {
        int i = this.readVarInt();
        if (i > maxLength * 4) {
            throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + i + " > " + maxLength * 4 + ")");
        } else if (i < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        } else {
            String string = this.toString(this.readerIndex(), i, StandardCharsets.UTF_8);
            this.readerIndex(this.readerIndex() + i);
            if (string.length() > maxLength) {
                throw new DecoderException("The received string length is longer than maximum allowed (" + i + " > " + maxLength + ")");
            } else {
                return string;
            }
        }
    }

    /**
     * Writes a String with a maximum length of {@code Short.MAX_VALUE}.
     * 
     * @see #readUtf
     */
    public FriendlyByteBuf writeUtf(String string) {
        return this.writeUtf(string, 32767);
    }

    /**
     * Writes a String with a maximum length.
     * 
     * @see #readUtf
     */
    public FriendlyByteBuf writeUtf(String string, int maxLength) {
        byte[] bs = string.getBytes(StandardCharsets.UTF_8);
        if (bs.length > maxLength) {
            throw new EncoderException("String too big (was " + bs.length + " bytes encoded, max " + maxLength + ")");
        }

        this.writeVarInt(bs.length);
        this.writeBytes(bs);
        return this;
    }

    /**
     * Read a ResourceLocation using its String representation.
     * 
     * @see #writeResourceLocation
     */
    public ResourceLocation readResourceLocation() {
        return new ResourceLocation(this.readUtf(32767));
    }

    /**
     * Write a ResourceLocation using its String representation.
     * 
     * @see #readResourceLocation
     */
    public FriendlyByteBuf writeResourceLocation(ResourceLocation resourceLocation) {
        this.writeUtf(resourceLocation.toString());
        return this;
    }

    /**
     * Read a timestamp as milliseconds since the unix epoch.
     * 
     * @see #writeDate
     */
    public Date readDate() {
        return new Date(this.readLong());
    }

    /**
     * Write a timestamp as milliseconds since the unix epoch.
     * 
     * @see #readDate
     */
    public FriendlyByteBuf writeDate(Date time) {
        this.writeLong(time.getTime());
        return this;
    }

    /**
     * Read a BlockHitResult.
     * 
     * @see #writeBlockHitResult
     */
    public BlockHitResult readBlockHitResult() {
        BlockPos blockPos = this.readBlockPos();
        Direction direction = this.readEnum(Direction.class);
        float f = this.readFloat();
        float g = this.readFloat();
        float h = this.readFloat();
        boolean bl = this.readBoolean();
        return new BlockHitResult(new Vec3((double)blockPos.getX() + f, (double)blockPos.getY() + g, (double)blockPos.getZ() + h), direction, blockPos, bl);
    }

    /**
     * Write a BlockHitResult.
     * 
     * @see #readBlockHitResult
     */
    public void writeBlockHitResult(BlockHitResult result) {
        BlockPos blockPos = result.getBlockPos();
        this.writeBlockPos(blockPos);
        this.writeEnum(result.getDirection());
        Vec3 vec3 = result.getLocation();
        this.writeFloat((float)(vec3.x - blockPos.getX()));
        this.writeFloat((float)(vec3.y - blockPos.getY()));
        this.writeFloat((float)(vec3.z - blockPos.getZ()));
        this.writeBoolean(result.isInside());
    }

    /**
     * Read a BitSet as a long[].
     * 
     * @see #writeBitSet
     */
    public BitSet readBitSet() {
        return BitSet.valueOf(this.readLongArray());
    }

    /**
     * Write a BitSet as a long[].
     * 
     * @see #readBitSet
     */
    public void writeBitSet(BitSet bitSet) {
        this.writeLongArray(bitSet.toLongArray());
    }

    @Override
    public int capacity() {
        return this.source.capacity();
    }

    @Override
    public ByteBuf capacity(int i) {
        return this.source.capacity(i);
    }

    @Override
    public int maxCapacity() {
        return this.source.maxCapacity();
    }

    @Override
    public ByteBufAllocator alloc() {
        return this.source.alloc();
    }

    @Override
    public ByteOrder order() {
        return this.source.order();
    }

    @Override
    public ByteBuf order(ByteOrder byteOrder) {
        return this.source.order(byteOrder);
    }

    @Override
    public ByteBuf unwrap() {
        return this.source.unwrap();
    }

    @Override
    public boolean isDirect() {
        return this.source.isDirect();
    }

    @Override
    public boolean isReadOnly() {
        return this.source.isReadOnly();
    }

    @Override
    public ByteBuf asReadOnly() {
        return this.source.asReadOnly();
    }

    @Override
    public int readerIndex() {
        return this.source.readerIndex();
    }

    @Override
    public ByteBuf readerIndex(int i) {
        return this.source.readerIndex(i);
    }

    @Override
    public int writerIndex() {
        return this.source.writerIndex();
    }

    @Override
    public ByteBuf writerIndex(int i) {
        return this.source.writerIndex(i);
    }

    @Override
    public ByteBuf setIndex(int i, int j) {
        return this.source.setIndex(i, j);
    }

    @Override
    public int readableBytes() {
        return this.source.readableBytes();
    }

    @Override
    public int writableBytes() {
        return this.source.writableBytes();
    }

    @Override
    public int maxWritableBytes() {
        return this.source.maxWritableBytes();
    }

    @Override
    public boolean isReadable() {
        return this.source.isReadable();
    }

    @Override
    public boolean isReadable(int i) {
        return this.source.isReadable(i);
    }

    @Override
    public boolean isWritable() {
        return this.source.isWritable();
    }

    @Override
    public boolean isWritable(int i) {
        return this.source.isWritable(i);
    }

    @Override
    public ByteBuf clear() {
        return this.source.clear();
    }

    @Override
    public ByteBuf markReaderIndex() {
        return this.source.markReaderIndex();
    }

    @Override
    public ByteBuf resetReaderIndex() {
        return this.source.resetReaderIndex();
    }

    @Override
    public ByteBuf markWriterIndex() {
        return this.source.markWriterIndex();
    }

    @Override
    public ByteBuf resetWriterIndex() {
        return this.source.resetWriterIndex();
    }

    @Override
    public ByteBuf discardReadBytes() {
        return this.source.discardReadBytes();
    }

    @Override
    public ByteBuf discardSomeReadBytes() {
        return this.source.discardSomeReadBytes();
    }

    @Override
    public ByteBuf ensureWritable(int i) {
        return this.source.ensureWritable(i);
    }

    @Override
    public int ensureWritable(int i, boolean bl) {
        return this.source.ensureWritable(i, bl);
    }

    @Override
    public boolean getBoolean(int i) {
        return this.source.getBoolean(i);
    }

    @Override
    public byte getByte(int i) {
        return this.source.getByte(i);
    }

    @Override
    public short getUnsignedByte(int i) {
        return this.source.getUnsignedByte(i);
    }

    @Override
    public short getShort(int i) {
        return this.source.getShort(i);
    }

    @Override
    public short getShortLE(int i) {
        return this.source.getShortLE(i);
    }

    @Override
    public int getUnsignedShort(int i) {
        return this.source.getUnsignedShort(i);
    }

    @Override
    public int getUnsignedShortLE(int i) {
        return this.source.getUnsignedShortLE(i);
    }

    @Override
    public int getMedium(int i) {
        return this.source.getMedium(i);
    }

    @Override
    public int getMediumLE(int i) {
        return this.source.getMediumLE(i);
    }

    @Override
    public int getUnsignedMedium(int i) {
        return this.source.getUnsignedMedium(i);
    }

    @Override
    public int getUnsignedMediumLE(int i) {
        return this.source.getUnsignedMediumLE(i);
    }

    @Override
    public int getInt(int i) {
        return this.source.getInt(i);
    }

    @Override
    public int getIntLE(int i) {
        return this.source.getIntLE(i);
    }

    @Override
    public long getUnsignedInt(int i) {
        return this.source.getUnsignedInt(i);
    }

    @Override
    public long getUnsignedIntLE(int i) {
        return this.source.getUnsignedIntLE(i);
    }

    @Override
    public long getLong(int i) {
        return this.source.getLong(i);
    }

    @Override
    public long getLongLE(int i) {
        return this.source.getLongLE(i);
    }

    @Override
    public char getChar(int i) {
        return this.source.getChar(i);
    }

    @Override
    public float getFloat(int i) {
        return this.source.getFloat(i);
    }

    @Override
    public double getDouble(int i) {
        return this.source.getDouble(i);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf) {
        return this.source.getBytes(i, byteBuf);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf, int j) {
        return this.source.getBytes(i, byteBuf, j);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuf byteBuf, int j, int k) {
        return this.source.getBytes(i, byteBuf, j, k);
    }

    @Override
    public ByteBuf getBytes(int i, byte[] bs) {
        return this.source.getBytes(i, bs);
    }

    @Override
    public ByteBuf getBytes(int i, byte[] bs, int j, int k) {
        return this.source.getBytes(i, bs, j, k);
    }

    @Override
    public ByteBuf getBytes(int i, ByteBuffer byteBuffer) {
        return this.source.getBytes(i, byteBuffer);
    }

    @Override
    public ByteBuf getBytes(int i, OutputStream outputStream, int j) throws IOException {
        return this.source.getBytes(i, outputStream, j);
    }

    @Override
    public int getBytes(int i, GatheringByteChannel gatheringByteChannel, int j) throws IOException {
        return this.source.getBytes(i, gatheringByteChannel, j);
    }

    @Override
    public int getBytes(int i, FileChannel fileChannel, long l, int j) throws IOException {
        return this.source.getBytes(i, fileChannel, l, j);
    }

    @Override
    public CharSequence getCharSequence(int i, int j, Charset charset) {
        return this.source.getCharSequence(i, j, charset);
    }

    @Override
    public ByteBuf setBoolean(int i, boolean bl) {
        return this.source.setBoolean(i, bl);
    }

    @Override
    public ByteBuf setByte(int i, int j) {
        return this.source.setByte(i, j);
    }

    @Override
    public ByteBuf setShort(int i, int j) {
        return this.source.setShort(i, j);
    }

    @Override
    public ByteBuf setShortLE(int i, int j) {
        return this.source.setShortLE(i, j);
    }

    @Override
    public ByteBuf setMedium(int i, int j) {
        return this.source.setMedium(i, j);
    }

    @Override
    public ByteBuf setMediumLE(int i, int j) {
        return this.source.setMediumLE(i, j);
    }

    @Override
    public ByteBuf setInt(int i, int j) {
        return this.source.setInt(i, j);
    }

    @Override
    public ByteBuf setIntLE(int i, int j) {
        return this.source.setIntLE(i, j);
    }

    @Override
    public ByteBuf setLong(int i, long l) {
        return this.source.setLong(i, l);
    }

    @Override
    public ByteBuf setLongLE(int i, long l) {
        return this.source.setLongLE(i, l);
    }

    @Override
    public ByteBuf setChar(int i, int j) {
        return this.source.setChar(i, j);
    }

    @Override
    public ByteBuf setFloat(int i, float f) {
        return this.source.setFloat(i, f);
    }

    @Override
    public ByteBuf setDouble(int i, double d) {
        return this.source.setDouble(i, d);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf) {
        return this.source.setBytes(i, byteBuf);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf, int j) {
        return this.source.setBytes(i, byteBuf, j);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuf byteBuf, int j, int k) {
        return this.source.setBytes(i, byteBuf, j, k);
    }

    @Override
    public ByteBuf setBytes(int i, byte[] bs) {
        return this.source.setBytes(i, bs);
    }

    @Override
    public ByteBuf setBytes(int i, byte[] bs, int j, int k) {
        return this.source.setBytes(i, bs, j, k);
    }

    @Override
    public ByteBuf setBytes(int i, ByteBuffer byteBuffer) {
        return this.source.setBytes(i, byteBuffer);
    }

    @Override
    public int setBytes(int i, InputStream inputStream, int j) throws IOException {
        return this.source.setBytes(i, inputStream, j);
    }

    @Override
    public int setBytes(int i, ScatteringByteChannel scatteringByteChannel, int j) throws IOException {
        return this.source.setBytes(i, scatteringByteChannel, j);
    }

    @Override
    public int setBytes(int i, FileChannel fileChannel, long l, int j) throws IOException {
        return this.source.setBytes(i, fileChannel, l, j);
    }

    @Override
    public ByteBuf setZero(int i, int j) {
        return this.source.setZero(i, j);
    }

    @Override
    public int setCharSequence(int i, CharSequence charSequence, Charset charset) {
        return this.source.setCharSequence(i, charSequence, charset);
    }

    @Override
    public boolean readBoolean() {
        return this.source.readBoolean();
    }

    @Override
    public byte readByte() {
        return this.source.readByte();
    }

    @Override
    public short readUnsignedByte() {
        return this.source.readUnsignedByte();
    }

    @Override
    public short readShort() {
        return this.source.readShort();
    }

    @Override
    public short readShortLE() {
        return this.source.readShortLE();
    }

    @Override
    public int readUnsignedShort() {
        return this.source.readUnsignedShort();
    }

    @Override
    public int readUnsignedShortLE() {
        return this.source.readUnsignedShortLE();
    }

    @Override
    public int readMedium() {
        return this.source.readMedium();
    }

    @Override
    public int readMediumLE() {
        return this.source.readMediumLE();
    }

    @Override
    public int readUnsignedMedium() {
        return this.source.readUnsignedMedium();
    }

    @Override
    public int readUnsignedMediumLE() {
        return this.source.readUnsignedMediumLE();
    }

    @Override
    public int readInt() {
        return this.source.readInt();
    }

    @Override
    public int readIntLE() {
        return this.source.readIntLE();
    }

    @Override
    public long readUnsignedInt() {
        return this.source.readUnsignedInt();
    }

    @Override
    public long readUnsignedIntLE() {
        return this.source.readUnsignedIntLE();
    }

    @Override
    public long readLong() {
        return this.source.readLong();
    }

    @Override
    public long readLongLE() {
        return this.source.readLongLE();
    }

    @Override
    public char readChar() {
        return this.source.readChar();
    }

    @Override
    public float readFloat() {
        return this.source.readFloat();
    }

    @Override
    public double readDouble() {
        return this.source.readDouble();
    }

    @Override
    public ByteBuf readBytes(int i) {
        return this.source.readBytes(i);
    }

    @Override
    public ByteBuf readSlice(int i) {
        return this.source.readSlice(i);
    }

    @Override
    public ByteBuf readRetainedSlice(int i) {
        return this.source.readRetainedSlice(i);
    }

    @Override
    public ByteBuf readBytes(ByteBuf byteBuf) {
        return this.source.readBytes(byteBuf);
    }

    @Override
    public ByteBuf readBytes(ByteBuf byteBuf, int i) {
        return this.source.readBytes(byteBuf, i);
    }

    @Override
    public ByteBuf readBytes(ByteBuf byteBuf, int i, int j) {
        return this.source.readBytes(byteBuf, i, j);
    }

    @Override
    public ByteBuf readBytes(byte[] bs) {
        return this.source.readBytes(bs);
    }

    @Override
    public ByteBuf readBytes(byte[] bs, int i, int j) {
        return this.source.readBytes(bs, i, j);
    }

    @Override
    public ByteBuf readBytes(ByteBuffer byteBuffer) {
        return this.source.readBytes(byteBuffer);
    }

    @Override
    public ByteBuf readBytes(OutputStream outputStream, int i) throws IOException {
        return this.source.readBytes(outputStream, i);
    }

    @Override
    public int readBytes(GatheringByteChannel gatheringByteChannel, int i) throws IOException {
        return this.source.readBytes(gatheringByteChannel, i);
    }

    @Override
    public CharSequence readCharSequence(int i, Charset charset) {
        return this.source.readCharSequence(i, charset);
    }

    @Override
    public int readBytes(FileChannel fileChannel, long l, int i) throws IOException {
        return this.source.readBytes(fileChannel, l, i);
    }

    @Override
    public ByteBuf skipBytes(int i) {
        return this.source.skipBytes(i);
    }

    @Override
    public ByteBuf writeBoolean(boolean bl) {
        return this.source.writeBoolean(bl);
    }

    @Override
    public ByteBuf writeByte(int i) {
        return this.source.writeByte(i);
    }

    @Override
    public ByteBuf writeShort(int i) {
        return this.source.writeShort(i);
    }

    @Override
    public ByteBuf writeShortLE(int i) {
        return this.source.writeShortLE(i);
    }

    @Override
    public ByteBuf writeMedium(int i) {
        return this.source.writeMedium(i);
    }

    @Override
    public ByteBuf writeMediumLE(int i) {
        return this.source.writeMediumLE(i);
    }

    @Override
    public ByteBuf writeInt(int i) {
        return this.source.writeInt(i);
    }

    @Override
    public ByteBuf writeIntLE(int i) {
        return this.source.writeIntLE(i);
    }

    @Override
    public ByteBuf writeLong(long l) {
        return this.source.writeLong(l);
    }

    @Override
    public ByteBuf writeLongLE(long l) {
        return this.source.writeLongLE(l);
    }

    @Override
    public ByteBuf writeChar(int i) {
        return this.source.writeChar(i);
    }

    @Override
    public ByteBuf writeFloat(float f) {
        return this.source.writeFloat(f);
    }

    @Override
    public ByteBuf writeDouble(double d) {
        return this.source.writeDouble(d);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf byteBuf) {
        return this.source.writeBytes(byteBuf);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf byteBuf, int i) {
        return this.source.writeBytes(byteBuf, i);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf byteBuf, int i, int j) {
        return this.source.writeBytes(byteBuf, i, j);
    }

    @Override
    public ByteBuf writeBytes(byte[] bs) {
        return this.source.writeBytes(bs);
    }

    @Override
    public ByteBuf writeBytes(byte[] bs, int i, int j) {
        return this.source.writeBytes(bs, i, j);
    }

    @Override
    public ByteBuf writeBytes(ByteBuffer byteBuffer) {
        return this.source.writeBytes(byteBuffer);
    }

    @Override
    public int writeBytes(InputStream inputStream, int i) throws IOException {
        return this.source.writeBytes(inputStream, i);
    }

    @Override
    public int writeBytes(ScatteringByteChannel scatteringByteChannel, int i) throws IOException {
        return this.source.writeBytes(scatteringByteChannel, i);
    }

    @Override
    public int writeBytes(FileChannel fileChannel, long l, int i) throws IOException {
        return this.source.writeBytes(fileChannel, l, i);
    }

    @Override
    public ByteBuf writeZero(int i) {
        return this.source.writeZero(i);
    }

    @Override
    public int writeCharSequence(CharSequence charSequence, Charset charset) {
        return this.source.writeCharSequence(charSequence, charset);
    }

    @Override
    public int indexOf(int i, int j, byte b) {
        return this.source.indexOf(i, j, b);
    }

    @Override
    public int bytesBefore(byte b) {
        return this.source.bytesBefore(b);
    }

    @Override
    public int bytesBefore(int i, byte b) {
        return this.source.bytesBefore(i, b);
    }

    @Override
    public int bytesBefore(int i, int j, byte b) {
        return this.source.bytesBefore(i, j, b);
    }

    @Override
    public int forEachByte(ByteProcessor byteProcessor) {
        return this.source.forEachByte(byteProcessor);
    }

    @Override
    public int forEachByte(int i, int j, ByteProcessor byteProcessor) {
        return this.source.forEachByte(i, j, byteProcessor);
    }

    @Override
    public int forEachByteDesc(ByteProcessor byteProcessor) {
        return this.source.forEachByteDesc(byteProcessor);
    }

    @Override
    public int forEachByteDesc(int i, int j, ByteProcessor byteProcessor) {
        return this.source.forEachByteDesc(i, j, byteProcessor);
    }

    @Override
    public ByteBuf copy() {
        return this.source.copy();
    }

    @Override
    public ByteBuf copy(int i, int j) {
        return this.source.copy(i, j);
    }

    @Override
    public ByteBuf slice() {
        return this.source.slice();
    }

    @Override
    public ByteBuf retainedSlice() {
        return this.source.retainedSlice();
    }

    @Override
    public ByteBuf slice(int i, int j) {
        return this.source.slice(i, j);
    }

    @Override
    public ByteBuf retainedSlice(int i, int j) {
        return this.source.retainedSlice(i, j);
    }

    @Override
    public ByteBuf duplicate() {
        return this.source.duplicate();
    }

    @Override
    public ByteBuf retainedDuplicate() {
        return this.source.retainedDuplicate();
    }

    @Override
    public int nioBufferCount() {
        return this.source.nioBufferCount();
    }

    @Override
    public ByteBuffer nioBuffer() {
        return this.source.nioBuffer();
    }

    @Override
    public ByteBuffer nioBuffer(int i, int j) {
        return this.source.nioBuffer(i, j);
    }

    @Override
    public ByteBuffer internalNioBuffer(int i, int j) {
        return this.source.internalNioBuffer(i, j);
    }

    @Override
    public ByteBuffer[] nioBuffers() {
        return this.source.nioBuffers();
    }

    @Override
    public ByteBuffer[] nioBuffers(int i, int j) {
        return this.source.nioBuffers(i, j);
    }

    @Override
    public boolean hasArray() {
        return this.source.hasArray();
    }

    @Override
    public byte[] array() {
        return this.source.array();
    }

    @Override
    public int arrayOffset() {
        return this.source.arrayOffset();
    }

    @Override
    public boolean hasMemoryAddress() {
        return this.source.hasMemoryAddress();
    }

    @Override
    public long memoryAddress() {
        return this.source.memoryAddress();
    }

    @Override
    public String toString(Charset charset) {
        return this.source.toString(charset);
    }

    @Override
    public String toString(int i, int j, Charset charset) {
        return this.source.toString(i, j, charset);
    }

    @Override
    public int hashCode() {
        return this.source.hashCode();
    }

    @Override
    public boolean equals(Object object) {
        return this.source.equals(object);
    }

    @Override
    public int compareTo(ByteBuf byteBuf) {
        return this.source.compareTo(byteBuf);
    }

    @Override
    public String toString() {
        return this.source.toString();
    }

    @Override
    public ByteBuf retain(int i) {
        return this.source.retain(i);
    }

    @Override
    public ByteBuf retain() {
        return this.source.retain();
    }

    @Override
    public ByteBuf touch() {
        return this.source.touch();
    }

    @Override
    public ByteBuf touch(Object object) {
        return this.source.touch(object);
    }

    @Override
    public int refCnt() {
        return this.source.refCnt();
    }

    @Override
    public boolean release() {
        return this.source.release();
    }

    @Override
    public boolean release(int i) {
        return this.source.release(i);
    }
}

