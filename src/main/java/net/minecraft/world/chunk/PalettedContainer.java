package net.minecraft.world.chunk;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.class_11895;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.collection.EmptyPaletteStorage;
import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.collection.PackedIntegerArray;
import net.minecraft.util.collection.PaletteStorage;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.thread.LockHelper;

/**
 * A paletted container stores objects in 3D voxels as small integer indices,
 * governed by "palettes" that map between these objects and indices.
 * 
 * @see Palette
 */
public class PalettedContainer<T> implements PaletteResizeListener<T>, ReadableContainer<T> {
    private static final int field_34557 = 0;
    private volatile PalettedContainer.Data<T> data;
    private final PaletteProvider<T> paletteProvider;
    private final LockHelper lockHelper = new LockHelper("PalettedContainer");

    /**
     * Acquires the semaphore on this container, and crashes if it cannot be
     * acquired.
     */
    public void lock() {
        this.lockHelper.lock();
    }

    /**
     * Releases the semaphore on this container.
     */
    public void unlock() {
        this.lockHelper.unlock();
    }

    public static <T> Codec<PalettedContainer<T>> createPalettedContainerCodec(Codec<T> codec, PaletteProvider<T> paletteProvider, T object) {
        ReadableContainer.Reader<T, PalettedContainer<T>> reader = PalettedContainer::read;
        return createCodec(codec, paletteProvider, object, reader);
    }

    public static <T> Codec<ReadableContainer<T>> createReadableContainerCodec(Codec<T> codec, PaletteProvider<T> paletteProvider, T object) {
        ReadableContainer.Reader<T, ReadableContainer<T>> reader = (paletteProviderx, serialized) -> read(paletteProviderx, serialized)
            .map(result -> (ReadableContainer<T>)result);
        return createCodec(codec, paletteProvider, object, reader);
    }

    /**
     * Creates a codec for a paletted container with a specific palette provider.
     * 
     * @return the created codec
     */
    private static <T, C extends ReadableContainer<T>> Codec<C> createCodec(
        Codec<T> codec, PaletteProvider<T> paletteProvider, T object, ReadableContainer.Reader<T, C> reader
    ) {
        return RecordCodecBuilder.<ReadableContainer.Serialized>create(
                instance -> instance.group(
                        codec.mapResult(Codecs.orElsePartial(object)).listOf().fieldOf("palette").forGetter(ReadableContainer.Serialized::paletteEntries),
                        Codec.LONG_STREAM.lenientOptionalFieldOf("data").forGetter(ReadableContainer.Serialized::storage)
                    )
                    .apply(instance, ReadableContainer.Serialized::new)
            )
            .comapFlatMap(
                serialized -> reader.read(paletteProvider, (ReadableContainer.Serialized<T>)serialized),
                readableContainer -> readableContainer.serialize(paletteProvider)
            );
    }

    private PalettedContainer(PaletteProvider<T> paletteProvider, class_11895 lvt2, PaletteStorage paletteStorage, Palette<T> palette) {
        this.paletteProvider = paletteProvider;
        this.data = new PalettedContainer.Data<>(lvt2, paletteStorage, palette);
    }

    private PalettedContainer(PalettedContainer<T> container) {
        this.paletteProvider = container.paletteProvider;
        this.data = container.data.copy();
    }

    public PalettedContainer(T object, PaletteProvider<T> paletteProvider) {
        this.paletteProvider = paletteProvider;
        this.data = this.getCompatibleData(null, 0);
        this.data.palette.index(object, this);
    }

    /**
     * {@return a compatible data object for the given entry {@code bits} size}
     * This may return a new data object or return {@code previousData} if it
     * can be reused.
     * 
     * @param previousData the previous data, may be reused if suitable
     * @param bits the number of bits each entry uses
     */
    private PalettedContainer.Data<T> getCompatibleData(@Nullable PalettedContainer.Data<T> previousData, int bits) {
        class_11895 lvt3 = this.paletteProvider.createDataProvider(bits);
        if (previousData != null && lvt3.equals(previousData.configuration())) {
            return previousData;
        }

        PaletteStorage paletteStorage = lvt3.bitsInMemory() == 0
            ? new EmptyPaletteStorage(this.paletteProvider.method_74161())
            : new PackedIntegerArray(lvt3.bitsInMemory(), this.paletteProvider.method_74161());
        Palette<T> palette = lvt3.method_74152(this.paletteProvider, List.of());
        return new PalettedContainer.Data<>(lvt3, paletteStorage, palette);
    }

    @Override
    public int onResize(int newBits, T object) {
        PalettedContainer.Data<T> data = this.data;
        PalettedContainer.Data<T> data2 = this.getCompatibleData(data, newBits);
        data2.importFrom(data.palette, data.storage);
        this.data = data2;
        return data2.palette.index(object, PaletteResizeListener.method_74153());
    }

    public T swap(int x, int y, int z, T value) {
        this.lock();

        try {
            return this.swap(this.paletteProvider.computeIndex(x, y, z), value);
        } finally {
            this.unlock();
        }
    }

    public T swapUnsafe(int x, int y, int z, T value) {
        return this.swap(this.paletteProvider.computeIndex(x, y, z), value);
    }

    private T swap(int index, T value) {
        int i = this.data.palette.index(value, this);
        int j = this.data.storage.swap(index, i);
        return this.data.palette.get(j);
    }

    public void set(int x, int y, int z, T value) {
        this.lock();

        try {
            this.set(this.paletteProvider.computeIndex(x, y, z), value);
        } finally {
            this.unlock();
        }
    }

    private void set(int index, T value) {
        int i = this.data.palette.index(value, this);
        this.data.storage.set(index, i);
    }

    @Override
    public T get(int x, int y, int z) {
        return this.get(this.paletteProvider.computeIndex(x, y, z));
    }

    protected T get(int index) {
        PalettedContainer.Data<T> data = this.data;
        return data.palette.get(data.storage.get(index));
    }

    @Override
    public void forEachValue(Consumer<T> action) {
        Palette<T> palette = this.data.palette();
        IntSet intSet = new IntArraySet();
        this.data.storage.forEach(intSet::add);
        intSet.forEach(id -> action.accept(palette.get(id)));
    }

    /**
     * Reads data from the packet byte buffer into this container. Previous data
     * in this container is discarded.
     * 
     * @param buf the packet byte buffer
     */
    public void readPacket(PacketByteBuf buf) {
        this.lock();

        try {
            int i = buf.readByte();
            PalettedContainer.Data<T> data = this.getCompatibleData(this.data, i);
            data.palette.readPacket(buf, this.paletteProvider.method_74163());
            buf.readFixedLengthLongArray(data.storage.getData());
            this.data = data;
        } finally {
            this.unlock();
        }
    }

    @Override
    public void writePacket(PacketByteBuf buf) {
        this.lock();

        try {
            this.data.writePacket(buf, this.paletteProvider.method_74163());
        } finally {
            this.unlock();
        }
    }

    @VisibleForTesting
    public static <T> DataResult<PalettedContainer<T>> read(PaletteProvider<T> paletteProvider, ReadableContainer.Serialized<T> serialized) {
        List<T> list = serialized.paletteEntries();
        int i = paletteProvider.method_74161();
        class_11895 lvt4 = paletteProvider.method_74164(list.size());
        int j = lvt4.bitsInStorage();
        if (serialized.bitsPerEntry() != -1 && j != serialized.bitsPerEntry()) {
            return DataResult.error(() -> "Invalid bit count, calculated " + j + ", but container declared " + serialized.bitsPerEntry());
        }

        PaletteStorage paletteStorage;
        Palette<T> palette;
        if (lvt4.bitsInMemory() == 0) {
            palette = lvt4.method_74152(paletteProvider, list);
            paletteStorage = new EmptyPaletteStorage(i);
        } else {
            Optional<LongStream> optional = serialized.storage();
            if (optional.isEmpty()) {
                return DataResult.error(() -> "Missing values for non-zero storage");
            }

            long[] ls = optional.get().toArray();

            try {
                if (!lvt4.method_74151() && lvt4.bitsInMemory() == j) {
                    palette = lvt4.method_74152(paletteProvider, list);
                    paletteStorage = new PackedIntegerArray(lvt4.bitsInMemory(), i, ls);
                } else {
                    Palette<T> palette2 = new BiMapPalette<>(j, list);
                    PackedIntegerArray packedIntegerArray = new PackedIntegerArray(j, i, ls);
                    Palette<T> palette3 = lvt4.method_74152(paletteProvider, list);
                    int[] is = method_74156(packedIntegerArray, palette2, palette3);
                    palette = palette3;
                    paletteStorage = new PackedIntegerArray(lvt4.bitsInMemory(), i, is);
                }
            } catch (PackedIntegerArray.InvalidLengthException invalidLengthException) {
                return DataResult.error(() -> "Failed to read PalettedContainer: " + invalidLengthException.getMessage());
            }
        }

        return DataResult.success(new PalettedContainer<>(paletteProvider, lvt4, paletteStorage, palette));
    }

    @Override
    public ReadableContainer.Serialized<T> serialize(PaletteProvider<T> paletteProvider) {
        this.lock();

        try {
            PaletteStorage paletteStorage = this.data.storage;
            Palette<T> palette = this.data.palette;
            BiMapPalette<T> biMapPalette = new BiMapPalette<>(paletteStorage.getElementBits());
            int i = paletteProvider.method_74161();
            int[] is = method_74156(paletteStorage, palette, biMapPalette);
            class_11895 lvt7 = paletteProvider.method_74164(biMapPalette.getSize());
            int j = lvt7.bitsInStorage();
            Optional<LongStream> optional;
            if (j != 0) {
                PackedIntegerArray packedIntegerArray = new PackedIntegerArray(j, i, is);
                optional = Optional.of(Arrays.stream(packedIntegerArray.getData()));
            } else {
                optional = Optional.empty();
            }

            return new ReadableContainer.Serialized<>(biMapPalette.getElements(), optional, j);
        } finally {
            this.unlock();
        }
    }

    private static <T> int[] method_74156(PaletteStorage paletteStorage, Palette<T> palette, Palette<T> palette2) {
        int[] is = new int[paletteStorage.getSize()];
        paletteStorage.writePaletteIndices(is);
        PaletteResizeListener<T> paletteResizeListener = PaletteResizeListener.method_74153();
        int i = -1;
        int j = -1;

        for (int k = 0; k < is.length; k++) {
            int l = is[k];
            if (l != i) {
                i = l;
                j = palette2.index(palette.get(l), paletteResizeListener);
            }

            is[k] = j;
        }

        return is;
    }

    @Override
    public int getPacketSize() {
        return this.data.getPacketSize(this.paletteProvider.method_74163());
    }

    @Override
    public int method_74157() {
        return this.data.storage().getElementBits();
    }

    @Override
    public boolean hasAny(Predicate<T> predicate) {
        return this.data.palette.hasAny(predicate);
    }

    @Override
    public PalettedContainer<T> copy() {
        return new PalettedContainer<>(this);
    }

    @Override
    public PalettedContainer<T> slice() {
        return new PalettedContainer<>(this.data.palette.get(0), this.paletteProvider);
    }

    @Override
    public void count(PalettedContainer.Counter<T> counter) {
        if (this.data.palette.getSize() == 1) {
            counter.accept(this.data.palette.get(0), this.data.storage.getSize());
        } else {
            Int2IntOpenHashMap int2IntOpenHashMap = new Int2IntOpenHashMap();
            this.data.storage.forEach(key -> int2IntOpenHashMap.addTo(key, 1));
            int2IntOpenHashMap.int2IntEntrySet().forEach(entry -> counter.accept(this.data.palette.get(entry.getIntKey()), entry.getIntValue()));
        }
    }

    /**
     * A counter that receives a palette entry and its number of occurrences
     * in the container.
     */
    @FunctionalInterface
    public interface Counter<T> {
        /**
         * @param object the palette entry
         * @param count the entry's number of occurrence
         */
        void accept(T object, int count);
    }

    /**
     * Runtime representation of data in a paletted container.
     */
    record Data<T>(class_11895 configuration, PaletteStorage storage, Palette<T> palette) {
        /**
         * Imports the data from the other {@code storage} with the other
         * {@code palette}.
         */
        public void importFrom(Palette<T> palette, PaletteStorage storage) {
            PaletteResizeListener<T> paletteResizeListener = PaletteResizeListener.method_74153();

            for (int i = 0; i < storage.getSize(); i++) {
                T object = palette.get(storage.get(i));
                this.storage.set(i, this.palette.index(object, paletteResizeListener));
            }
        }

        /**
         * {@return the size of this data, in bytes, when written to a packet}
         * 
         * @see #writePacket(PacketByteBuf)
         */
        public int getPacketSize(IndexedIterable<T> indexedIterable) {
            return 1 + this.palette.getPacketSize(indexedIterable) + this.storage.getData().length * 8;
        }

        public void writePacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
            buf.writeByte(this.storage.getElementBits());
            this.palette.writePacket(buf, indexedIterable);
            buf.writeFixedLengthLongArray(this.storage.getData());
        }

        public PalettedContainer.Data<T> copy() {
            return new PalettedContainer.Data<>(this.configuration, this.storage.copy(), this.palette.copy());
        }
    }
}

