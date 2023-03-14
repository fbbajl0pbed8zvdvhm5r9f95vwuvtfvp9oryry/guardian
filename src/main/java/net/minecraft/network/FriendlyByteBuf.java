package net.minecraft.network;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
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
import java.security.PublicKey;
import java.time.Instant;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class FriendlyByteBuf extends ByteBuf {
    private static final int MAX_VARINT_SIZE = 5;
    private static final int MAX_VARLONG_SIZE = 10;
    public static final int DEFAULT_NBT_QUOTA = 2097152;
    private final ByteBuf source;
    public static final short MAX_STRING_LENGTH = 32767;
    public static final int MAX_COMPONENT_STRING_LENGTH = 262144;
    private static final int PUBLIC_KEY_SIZE = 256;
    private static final int MAX_PUBLIC_KEY_HEADER_SIZE = 256;
    private static final int MAX_PUBLIC_KEY_LENGTH = 512;
    private static final Gson GSON = new Gson();

    public FriendlyByteBuf(ByteBuf source) {
        this.source = source;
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
    public static int getVarLongSize(long input) {
        for (int i = 1; i < 10; i++) {
            if ((input & -1L << i * 7) == 0L) {
                return i;
            }
        }

        return 10;
    }

    @Deprecated
    public <T> T readWithCodec(DynamicOps<Tag> ops, Codec<T> codec) {
        CompoundTag compoundTag = this.readAnySizeNbt();
        return Util.getOrThrow(codec.parse(ops, compoundTag), string -> new DecoderException("Failed to decode: " + string + " " + compoundTag));
    }

    @Deprecated
    public <T> void writeWithCodec(DynamicOps<Tag> ops, Codec<T> codec, T value) {
        Tag tag = Util.getOrThrow(codec.encodeStart(ops, value), string -> new EncoderException("Failed to encode: " + string + " " + value));
        this.writeNbt((CompoundTag)tag);
    }

    public <T> T readJsonWithCodec(Codec<T> codec) {
        JsonElement jsonElement = GsonHelper.fromJson(GSON, this.readUtf(), JsonElement.class);
        DataResult<T> dataResult = codec.parse(JsonOps.INSTANCE, jsonElement);
        return Util.getOrThrow(dataResult, string -> new DecoderException("Failed to decode json: " + string));
    }

    public <T> void writeJsonWithCodec(Codec<T> codec, T value) {
        DataResult<JsonElement> dataResult = codec.encodeStart(JsonOps.INSTANCE, value);
        this.writeUtf(GSON.toJson(Util.getOrThrow(dataResult, string -> new EncoderException("Failed to encode: " + string + " " + value))));
    }

    public <T> void writeId(IdMap<T> idMap, T value) {
        int i = idMap.getId(value);
        if (i == -1) {
            throw new IllegalArgumentException("Can't find id for '" + value + "' in map " + idMap);
        }

        this.writeVarInt(i);
    }

    public <T> void writeId(IdMap<Holder<T>> idMap, Holder<T> value, FriendlyByteBuf.Writer<T> writer) {
        switch (value.kind()) {
            case REFERENCE:
                int i = idMap.getId(value);
                if (i == -1) {
                    throw new IllegalArgumentException("Can't find id for '" + value.value() + "' in map " + idMap);
                }

                this.writeVarInt(i + 1);
                break;
            case DIRECT:
                this.writeVarInt(0);
                writer.accept(this, value.value());
        }
    }

    @Nullable
    public <T> T readById(IdMap<T> idMap) {
        int i = this.readVarInt();
        return idMap.byId(i);
    }

    public <T> Holder<T> readById(IdMap<Holder<T>> idMap, FriendlyByteBuf.Reader<T> reader) {
        int i = this.readVarInt();
        if (i == 0) {
            return Holder.direct(reader.apply(this));
        } else {
            Holder<T> holder = idMap.byId(i - 1);
            if (holder == null) {
                throw new IllegalArgumentException("Can't find element with id " + i);
            } else {
                return holder;
            }
        }
    }

    public static <T> IntFunction<T> limitValue(IntFunction<T> function, int limit) {
        return j -> {
            if (j > limit) {
                throw new DecoderException("Value " + j + " is larger than limit " + limit);
            } else {
                return function.apply(j);
            }
        };
    }

    /**
     * Read a collection from this buffer. First a new collection is created given the number of elements using {@code collectionFactory}.
     * Then every element is read using {@code elementReader}.
     * 
     * @see #writeCollection
     */
    public <T, C extends Collection<T>> C readCollection(IntFunction<C> collectionFactory, FriendlyByteBuf.Reader<T> elementReader) {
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
    public <T> void writeCollection(Collection<T> collection, FriendlyByteBuf.Writer<T> elementWriter) {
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
    public <T> List<T> readList(FriendlyByteBuf.Reader<T> elementReader) {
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
    public void writeIntIdList(IntList itIdList) {
        this.writeVarInt(itIdList.size());
        itIdList.forEach(this::writeVarInt);
    }

    /**
     * Read a Map from this buffer. First a new Map is created given the number of elements using {@code mapFactory}.
     * Then all keys and values are read using the given {@code keyReader} and {@code valueReader}.
     * 
     * @see #writeMap
     */
    public <K, V, M extends Map<K, V>> M readMap(IntFunction<M> mapFactory, FriendlyByteBuf.Reader<K> keyReader, FriendlyByteBuf.Reader<V> valueReader) {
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
    public <K, V> Map<K, V> readMap(FriendlyByteBuf.Reader<K> keyReader, FriendlyByteBuf.Reader<V> valueReader) {
        return this.readMap(Maps::newHashMapWithExpectedSize, keyReader, valueReader);
    }

    /**
     * Write a Map to this buffer. First the size of the map is written as a VarInt.
     * Then all keys and values are written using the given {@code keyWriter} and {@code valueWriter}.
     * 
     * @see #readMap
     */
    public <K, V> void writeMap(Map<K, V> map, FriendlyByteBuf.Writer<K> keyWriter, FriendlyByteBuf.Writer<V> valueWriter) {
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

    public <E extends Enum<E>> void writeEnumSet(EnumSet<E> enumSet, Class<E> enumClass) {
        E[] enums = (E[])enumClass.getEnumConstants();
        BitSet bitSet = new BitSet(enums.length);

        for (int i = 0; i < enums.length; i++) {
            bitSet.set(i, enumSet.contains(enums[i]));
        }

        this.writeFixedBitSet(bitSet, enums.length);
    }

    public <E extends Enum<E>> EnumSet<E> readEnumSet(Class<E> enumClass) {
        E[] enums = (E[])enumClass.getEnumConstants();
        BitSet bitSet = this.readFixedBitSet(enums.length);
        EnumSet<E> enumSet = EnumSet.noneOf(enumClass);

        for (int i = 0; i < enums.length; i++) {
            if (bitSet.get(i)) {
                enumSet.add(enums[i]);
            }
        }

        return enumSet;
    }

    public <T> void writeOptional(Optional<T> optional, FriendlyByteBuf.Writer<T> writer) {
        if (optional.isPresent()) {
            this.writeBoolean(true);
            writer.accept(this, optional.get());
        } else {
            this.writeBoolean(false);
        }
    }

    public <T> Optional<T> readOptional(FriendlyByteBuf.Reader<T> reader) {
        return this.readBoolean() ? Optional.of(reader.apply(this)) : Optional.empty();
    }

    @Nullable
    public <T> T readNullable(FriendlyByteBuf.Reader<T> reader) {
        return this.readBoolean() ? reader.apply(this) : null;
    }

    public <T> void writeNullable(@Nullable T value, FriendlyByteBuf.Writer<T> writer) {
        if (value != null) {
            this.writeBoolean(true);
            writer.accept(this, value);
        } else {
            this.writeBoolean(false);
        }
    }

    public <L, R> void writeEither(Either<L, R> value, FriendlyByteBuf.Writer<L> leftWriter, FriendlyByteBuf.Writer<R> rightWriter) {
        value.ifLeft(object -> {
            this.writeBoolean(true);
            leftWriter.accept(this, (L)object);
        }).ifRight(object -> {
            this.writeBoolean(false);
            rightWriter.accept(this, (R)object);
        });
    }

    public <L, R> Either<L, R> readEither(FriendlyByteBuf.Reader<L> leftReader, FriendlyByteBuf.Reader<R> rightReader) {
        return this.readBoolean() ? Either.left(leftReader.apply(this)) : Either.right(rightReader.apply(this));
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

    public GlobalPos readGlobalPos() {
        ResourceKey<Level> resourceKey = this.readResourceKey(Registries.DIMENSION);
        BlockPos blockPos = this.readBlockPos();
        return GlobalPos.of(resourceKey, blockPos);
    }

    public void writeGlobalPos(GlobalPos pos) {
        this.writeResourceKey(pos.dimension());
        this.writeBlockPos(pos.pos());
    }

    public Vector3f readVector3f() {
        return new Vector3f(this.readFloat(), this.readFloat(), this.readFloat());
    }

    public void writeVector3f(Vector3f vector3f) {
        this.writeFloat(vector3f.x());
        this.writeFloat(vector3f.y());
        this.writeFloat(vector3f.z());
    }

    public Quaternionf readQuaternion() {
        return new Quaternionf(this.readFloat(), this.readFloat(), this.readFloat(), this.readFloat());
    }

    public void writeQuaternion(Quaternionf quaternion) {
        this.writeFloat(quaternion.x);
        this.writeFloat(quaternion.y);
        this.writeFloat(quaternion.z);
        this.writeFloat(quaternion.w);
    }

    /**
     * Reads a Component encoded as a JSON string from the buffer.
     * 
     * @see #writeComponent
     */
    public Component readComponent() {
        Component component = Component.Serializer.fromJson(this.readUtf(262144));
        if (component == null) {
            throw new DecoderException("Received unexpected null component");
        } else {
            return component;
        }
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
            this.writeId(BuiltInRegistries.ITEM, item);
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

        Item item = this.readById(BuiltInRegistries.ITEM);
        int i = this.readByte();
        ItemStack itemStack = new ItemStack(item, i);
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
        int i = getMaxEncodedUtfLength(maxLength);
        int j = this.readVarInt();
        if (j > i) {
            throw new DecoderException("The received encoded string buffer length is longer than maximum allowed (" + j + " > " + i + ")");
        } else if (j < 0) {
            throw new DecoderException("The received encoded string buffer length is less than zero! Weird string!");
        } else {
            String string = this.toString(this.readerIndex(), j, StandardCharsets.UTF_8);
            this.readerIndex(this.readerIndex() + j);
            if (string.length() > maxLength) {
                throw new DecoderException("The received string length is longer than maximum allowed (" + string.length() + " > " + maxLength + ")");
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
        if (string.length() > maxLength) {
            throw new EncoderException("String too big (was " + string.length() + " characters, max " + maxLength + ")");
        }

        byte[] bs = string.getBytes(StandardCharsets.UTF_8);
        int i = getMaxEncodedUtfLength(maxLength);
        if (bs.length > i) {
            throw new EncoderException("String too big (was " + bs.length + " bytes encoded, max " + i + ")");
        }

        this.writeVarInt(bs.length);
        this.writeBytes(bs);
        return this;
    }

    private static int getMaxEncodedUtfLength(int maxLength) {
        return maxLength * 3;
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

    public <T> ResourceKey<T> readResourceKey(ResourceKey<? extends Registry<T>> registryKey) {
        ResourceLocation resourceLocation = this.readResourceLocation();
        return ResourceKey.create(registryKey, resourceLocation);
    }

    public void writeResourceKey(ResourceKey<?> resourceKey) {
        this.writeResourceLocation(resourceKey.location());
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

    public Instant readInstant() {
        return Instant.ofEpochMilli(this.readLong());
    }

    public void writeInstant(Instant instant) {
        this.writeLong(instant.toEpochMilli());
    }

    public PublicKey readPublicKey() {
        try {
            return Crypt.byteToPublicKey(this.readByteArray(512));
        } catch (CryptException cryptException) {
            throw new DecoderException("Malformed public key bytes", cryptException);
        }
    }

    public FriendlyByteBuf writePublicKey(PublicKey publicKey) {
        this.writeByteArray(publicKey.getEncoded());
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

    public BitSet readFixedBitSet(int size) {
        byte[] bs = new byte[Mth.positiveCeilDiv(size, 8)];
        this.readBytes(bs);
        return BitSet.valueOf(bs);
    }

    public void writeFixedBitSet(BitSet bitSet, int size) {
        if (bitSet.length() > size) {
            throw new EncoderException("BitSet is larger than expected size (" + bitSet.length() + ">" + size + ")");
        }

        byte[] bs = bitSet.toByteArray();
        this.writeBytes(Arrays.copyOf(bs, Mth.positiveCeilDiv(size, 8)));
    }

    public GameProfile readGameProfile() {
        UUID uUID = this.readUUID();
        String string = this.readUtf(16);
        GameProfile gameProfile = new GameProfile(uUID, string);
        gameProfile.getProperties().putAll(this.readGameProfileProperties());
        return gameProfile;
    }

    public void writeGameProfile(GameProfile gameProfile) {
        this.writeUUID(gameProfile.getId());
        this.writeUtf(gameProfile.getName());
        this.writeGameProfileProperties(gameProfile.getProperties());
    }

    public PropertyMap readGameProfileProperties() {
        PropertyMap propertyMap = new PropertyMap();
        this.readWithCount(friendlyByteBuf -> {
            Property property = this.readProperty();
            propertyMap.put(property.getName(), property);
        });
        return propertyMap;
    }

    public void writeGameProfileProperties(PropertyMap gameProfileProperties) {
        this.writeCollection(gameProfileProperties.values(), FriendlyByteBuf::writeProperty);
    }

    public Property readProperty() {
        String string = this.readUtf();
        String string2 = this.readUtf();
        if (this.readBoolean()) {
            String string3 = this.readUtf();
            return new Property(string, string2, string3);
        } else {
            return new Property(string, string2);
        }
    }

    public void writeProperty(Property property) {
        this.writeUtf(property.getName());
        this.writeUtf(property.getValue());
        if (property.hasSignature()) {
            this.writeBoolean(true);
            this.writeUtf(property.getSignature());
        } else {
            this.writeBoolean(false);
        }
    }

    @Override
    public int capacity() {
        return this.source.capacity();
    }

    @Override
    public ByteBuf capacity(int newCapacity) {
        return this.source.capacity(newCapacity);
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
    public ByteBuf order(ByteOrder endianness) {
        return this.source.order(endianness);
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
    public ByteBuf readerIndex(int readerIndex) {
        return this.source.readerIndex(readerIndex);
    }

    @Override
    public int writerIndex() {
        return this.source.writerIndex();
    }

    @Override
    public ByteBuf writerIndex(int writerIndex) {
        return this.source.writerIndex(writerIndex);
    }

    @Override
    public ByteBuf setIndex(int readerIndex, int writerIndex) {
        return this.source.setIndex(readerIndex, writerIndex);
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
    public boolean isReadable(int size) {
        return this.source.isReadable(size);
    }

    @Override
    public boolean isWritable() {
        return this.source.isWritable();
    }

    @Override
    public boolean isWritable(int size) {
        return this.source.isWritable(size);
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
    public ByteBuf ensureWritable(int size) {
        return this.source.ensureWritable(size);
    }

    @Override
    public int ensureWritable(int size, boolean force) {
        return this.source.ensureWritable(size, force);
    }

    @Override
    public boolean getBoolean(int index) {
        return this.source.getBoolean(index);
    }

    @Override
    public byte getByte(int index) {
        return this.source.getByte(index);
    }

    @Override
    public short getUnsignedByte(int index) {
        return this.source.getUnsignedByte(index);
    }

    @Override
    public short getShort(int index) {
        return this.source.getShort(index);
    }

    @Override
    public short getShortLE(int index) {
        return this.source.getShortLE(index);
    }

    @Override
    public int getUnsignedShort(int index) {
        return this.source.getUnsignedShort(index);
    }

    @Override
    public int getUnsignedShortLE(int index) {
        return this.source.getUnsignedShortLE(index);
    }

    @Override
    public int getMedium(int index) {
        return this.source.getMedium(index);
    }

    @Override
    public int getMediumLE(int index) {
        return this.source.getMediumLE(index);
    }

    @Override
    public int getUnsignedMedium(int index) {
        return this.source.getUnsignedMedium(index);
    }

    @Override
    public int getUnsignedMediumLE(int index) {
        return this.source.getUnsignedMediumLE(index);
    }

    @Override
    public int getInt(int index) {
        return this.source.getInt(index);
    }

    @Override
    public int getIntLE(int index) {
        return this.source.getIntLE(index);
    }

    @Override
    public long getUnsignedInt(int index) {
        return this.source.getUnsignedInt(index);
    }

    @Override
    public long getUnsignedIntLE(int index) {
        return this.source.getUnsignedIntLE(index);
    }

    @Override
    public long getLong(int index) {
        return this.source.getLong(index);
    }

    @Override
    public long getLongLE(int index) {
        return this.source.getLongLE(index);
    }

    @Override
    public char getChar(int index) {
        return this.source.getChar(index);
    }

    @Override
    public float getFloat(int index) {
        return this.source.getFloat(index);
    }

    @Override
    public double getDouble(int index) {
        return this.source.getDouble(index);
    }

    @Override
    public ByteBuf getBytes(int index, ByteBuf destination) {
        return this.source.getBytes(index, destination);
    }

    @Override
    public ByteBuf getBytes(int index, ByteBuf destination, int length) {
        return this.source.getBytes(index, destination, length);
    }

    @Override
    public ByteBuf getBytes(int index, ByteBuf destination, int destinationIndex, int length) {
        return this.source.getBytes(index, destination, destinationIndex, length);
    }

    @Override
    public ByteBuf getBytes(int index, byte[] destination) {
        return this.source.getBytes(index, destination);
    }

    @Override
    public ByteBuf getBytes(int index, byte[] destination, int destinationIndex, int length) {
        return this.source.getBytes(index, destination, destinationIndex, length);
    }

    @Override
    public ByteBuf getBytes(int index, ByteBuffer destination) {
        return this.source.getBytes(index, destination);
    }

    @Override
    public ByteBuf getBytes(int index, OutputStream out, int length) throws IOException {
        return this.source.getBytes(index, out, length);
    }

    @Override
    public int getBytes(int index, GatheringByteChannel out, int length) throws IOException {
        return this.source.getBytes(index, out, length);
    }

    @Override
    public int getBytes(int index, FileChannel out, long position, int length) throws IOException {
        return this.source.getBytes(index, out, position, length);
    }

    @Override
    public CharSequence getCharSequence(int index, int length, Charset charset) {
        return this.source.getCharSequence(index, length, charset);
    }

    @Override
    public ByteBuf setBoolean(int index, boolean value) {
        return this.source.setBoolean(index, value);
    }

    @Override
    public ByteBuf setByte(int index, int value) {
        return this.source.setByte(index, value);
    }

    @Override
    public ByteBuf setShort(int index, int value) {
        return this.source.setShort(index, value);
    }

    @Override
    public ByteBuf setShortLE(int index, int value) {
        return this.source.setShortLE(index, value);
    }

    @Override
    public ByteBuf setMedium(int index, int value) {
        return this.source.setMedium(index, value);
    }

    @Override
    public ByteBuf setMediumLE(int index, int value) {
        return this.source.setMediumLE(index, value);
    }

    @Override
    public ByteBuf setInt(int index, int value) {
        return this.source.setInt(index, value);
    }

    @Override
    public ByteBuf setIntLE(int index, int value) {
        return this.source.setIntLE(index, value);
    }

    @Override
    public ByteBuf setLong(int index, long value) {
        return this.source.setLong(index, value);
    }

    @Override
    public ByteBuf setLongLE(int index, long value) {
        return this.source.setLongLE(index, value);
    }

    @Override
    public ByteBuf setChar(int index, int value) {
        return this.source.setChar(index, value);
    }

    @Override
    public ByteBuf setFloat(int index, float value) {
        return this.source.setFloat(index, value);
    }

    @Override
    public ByteBuf setDouble(int index, double value) {
        return this.source.setDouble(index, value);
    }

    @Override
    public ByteBuf setBytes(int index, ByteBuf source) {
        return this.source.setBytes(index, source);
    }

    @Override
    public ByteBuf setBytes(int index, ByteBuf source, int length) {
        return this.source.setBytes(index, source, length);
    }

    @Override
    public ByteBuf setBytes(int index, ByteBuf source, int sourceIndex, int length) {
        return this.source.setBytes(index, source, sourceIndex, length);
    }

    @Override
    public ByteBuf setBytes(int index, byte[] source) {
        return this.source.setBytes(index, source);
    }

    @Override
    public ByteBuf setBytes(int index, byte[] source, int sourceIndex, int length) {
        return this.source.setBytes(index, source, sourceIndex, length);
    }

    @Override
    public ByteBuf setBytes(int index, ByteBuffer source) {
        return this.source.setBytes(index, source);
    }

    @Override
    public int setBytes(int index, InputStream in, int length) throws IOException {
        return this.source.setBytes(index, in, length);
    }

    @Override
    public int setBytes(int index, ScatteringByteChannel in, int length) throws IOException {
        return this.source.setBytes(index, in, length);
    }

    @Override
    public int setBytes(int index, FileChannel in, long position, int length) throws IOException {
        return this.source.setBytes(index, in, position, length);
    }

    @Override
    public ByteBuf setZero(int index, int length) {
        return this.source.setZero(index, length);
    }

    @Override
    public int setCharSequence(int index, CharSequence charSequence, Charset charset) {
        return this.source.setCharSequence(index, charSequence, charset);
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
    public ByteBuf readBytes(int length) {
        return this.source.readBytes(length);
    }

    @Override
    public ByteBuf readSlice(int length) {
        return this.source.readSlice(length);
    }

    @Override
    public ByteBuf readRetainedSlice(int length) {
        return this.source.readRetainedSlice(length);
    }

    @Override
    public ByteBuf readBytes(ByteBuf destination) {
        return this.source.readBytes(destination);
    }

    @Override
    public ByteBuf readBytes(ByteBuf destination, int length) {
        return this.source.readBytes(destination, length);
    }

    @Override
    public ByteBuf readBytes(ByteBuf destination, int destinationIndex, int length) {
        return this.source.readBytes(destination, destinationIndex, length);
    }

    @Override
    public ByteBuf readBytes(byte[] destination) {
        return this.source.readBytes(destination);
    }

    @Override
    public ByteBuf readBytes(byte[] destination, int destinationIndex, int length) {
        return this.source.readBytes(destination, destinationIndex, length);
    }

    @Override
    public ByteBuf readBytes(ByteBuffer destination) {
        return this.source.readBytes(destination);
    }

    @Override
    public ByteBuf readBytes(OutputStream out, int length) throws IOException {
        return this.source.readBytes(out, length);
    }

    @Override
    public int readBytes(GatheringByteChannel out, int length) throws IOException {
        return this.source.readBytes(out, length);
    }

    @Override
    public CharSequence readCharSequence(int length, Charset charset) {
        return this.source.readCharSequence(length, charset);
    }

    @Override
    public int readBytes(FileChannel out, long position, int length) throws IOException {
        return this.source.readBytes(out, position, length);
    }

    @Override
    public ByteBuf skipBytes(int length) {
        return this.source.skipBytes(length);
    }

    @Override
    public ByteBuf writeBoolean(boolean value) {
        return this.source.writeBoolean(value);
    }

    @Override
    public ByteBuf writeByte(int value) {
        return this.source.writeByte(value);
    }

    @Override
    public ByteBuf writeShort(int value) {
        return this.source.writeShort(value);
    }

    @Override
    public ByteBuf writeShortLE(int value) {
        return this.source.writeShortLE(value);
    }

    @Override
    public ByteBuf writeMedium(int value) {
        return this.source.writeMedium(value);
    }

    @Override
    public ByteBuf writeMediumLE(int value) {
        return this.source.writeMediumLE(value);
    }

    @Override
    public ByteBuf writeInt(int value) {
        return this.source.writeInt(value);
    }

    @Override
    public ByteBuf writeIntLE(int value) {
        return this.source.writeIntLE(value);
    }

    @Override
    public ByteBuf writeLong(long value) {
        return this.source.writeLong(value);
    }

    @Override
    public ByteBuf writeLongLE(long value) {
        return this.source.writeLongLE(value);
    }

    @Override
    public ByteBuf writeChar(int value) {
        return this.source.writeChar(value);
    }

    @Override
    public ByteBuf writeFloat(float value) {
        return this.source.writeFloat(value);
    }

    @Override
    public ByteBuf writeDouble(double value) {
        return this.source.writeDouble(value);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf source) {
        return this.source.writeBytes(source);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf source, int length) {
        return this.source.writeBytes(source, length);
    }

    @Override
    public ByteBuf writeBytes(ByteBuf source, int sourceIndex, int length) {
        return this.source.writeBytes(source, sourceIndex, length);
    }

    @Override
    public ByteBuf writeBytes(byte[] source) {
        return this.source.writeBytes(source);
    }

    @Override
    public ByteBuf writeBytes(byte[] source, int sourceIndex, int length) {
        return this.source.writeBytes(source, sourceIndex, length);
    }

    @Override
    public ByteBuf writeBytes(ByteBuffer source) {
        return this.source.writeBytes(source);
    }

    @Override
    public int writeBytes(InputStream in, int length) throws IOException {
        return this.source.writeBytes(in, length);
    }

    @Override
    public int writeBytes(ScatteringByteChannel in, int length) throws IOException {
        return this.source.writeBytes(in, length);
    }

    @Override
    public int writeBytes(FileChannel in, long position, int length) throws IOException {
        return this.source.writeBytes(in, position, length);
    }

    @Override
    public ByteBuf writeZero(int length) {
        return this.source.writeZero(length);
    }

    @Override
    public int writeCharSequence(CharSequence charSequence, Charset charset) {
        return this.source.writeCharSequence(charSequence, charset);
    }

    @Override
    public int indexOf(int fromIndex, int toIndex, byte value) {
        return this.source.indexOf(fromIndex, toIndex, value);
    }

    @Override
    public int bytesBefore(byte value) {
        return this.source.bytesBefore(value);
    }

    @Override
    public int bytesBefore(int length, byte value) {
        return this.source.bytesBefore(length, value);
    }

    @Override
    public int bytesBefore(int index, int length, byte value) {
        return this.source.bytesBefore(index, length, value);
    }

    @Override
    public int forEachByte(ByteProcessor processor) {
        return this.source.forEachByte(processor);
    }

    @Override
    public int forEachByte(int index, int length, ByteProcessor processor) {
        return this.source.forEachByte(index, length, processor);
    }

    @Override
    public int forEachByteDesc(ByteProcessor processor) {
        return this.source.forEachByteDesc(processor);
    }

    @Override
    public int forEachByteDesc(int index, int length, ByteProcessor processor) {
        return this.source.forEachByteDesc(index, length, processor);
    }

    @Override
    public ByteBuf copy() {
        return this.source.copy();
    }

    @Override
    public ByteBuf copy(int index, int length) {
        return this.source.copy(index, length);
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
    public ByteBuf slice(int index, int length) {
        return this.source.slice(index, length);
    }

    @Override
    public ByteBuf retainedSlice(int index, int length) {
        return this.source.retainedSlice(index, length);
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
    public ByteBuffer nioBuffer(int index, int length) {
        return this.source.nioBuffer(index, length);
    }

    @Override
    public ByteBuffer internalNioBuffer(int index, int length) {
        return this.source.internalNioBuffer(index, length);
    }

    @Override
    public ByteBuffer[] nioBuffers() {
        return this.source.nioBuffers();
    }

    @Override
    public ByteBuffer[] nioBuffers(int index, int length) {
        return this.source.nioBuffers(index, length);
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
    public String toString(int index, int length, Charset charset) {
        return this.source.toString(index, length, charset);
    }

    @Override
    public int hashCode() {
        return this.source.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        return this.source.equals(other);
    }

    @Override
    public int compareTo(ByteBuf other) {
        return this.source.compareTo(other);
    }

    @Override
    public String toString() {
        return this.source.toString();
    }

    @Override
    public ByteBuf retain(int increment) {
        return this.source.retain(increment);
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
    public ByteBuf touch(Object hint) {
        return this.source.touch(hint);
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
    public boolean release(int decrement) {
        return this.source.release(decrement);
    }

    @FunctionalInterface
    public interface Reader<T> extends Function<FriendlyByteBuf, T> {
        default FriendlyByteBuf.Reader<Optional<T>> asOptional() {
            return friendlyByteBuf -> friendlyByteBuf.readOptional(this);
        }
    }

    @FunctionalInterface
    public interface Writer<T> extends BiConsumer<FriendlyByteBuf, T> {
        default FriendlyByteBuf.Writer<Optional<T>> asOptional() {
            return (friendlyByteBuf, optional) -> friendlyByteBuf.writeOptional(optional, this);
        }
    }
}

