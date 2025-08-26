package net.minecraft.world.chunk;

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
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.collection.EmptyPaletteStorage;
import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.collection.PackedIntegerArray;
import net.minecraft.util.collection.PaletteStorage;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.thread.LockHelper;

/**
 * A paletted container stores objects in 3D voxels as small integer indices,
 * governed by "palettes" that map between these objects and indices.
 * 
 * @see Palette
 */
public class PalettedContainer<T> implements PaletteResizeListener<T>, ReadableContainer<T> {
    private static final int field_34557 = 0;
    private final PaletteResizeListener<T> dummyListener = (newSize, added) -> 0;
    private final IndexedIterable<T> idList;
    private volatile PalettedContainer.Data<T> data;
    private final PalettedContainer.PaletteProvider paletteProvider;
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

    public static <T> Codec<PalettedContainer<T>> createPalettedContainerCodec(
        IndexedIterable<T> idList, Codec<T> entryCodec, PalettedContainer.PaletteProvider paletteProvider, T defaultValue
    ) {
        ReadableContainer.Reader<T, PalettedContainer<T>> reader = PalettedContainer::read;
        return createCodec(idList, entryCodec, paletteProvider, defaultValue, reader);
    }

    public static <T> Codec<ReadableContainer<T>> createReadableContainerCodec(
        IndexedIterable<T> idList, Codec<T> entryCodec, PalettedContainer.PaletteProvider paletteProvider, T defaultValue
    ) {
        ReadableContainer.Reader<T, ReadableContainer<T>> reader = (idListx, paletteProviderx, serialized) -> read(idListx, paletteProviderx, serialized)
            .map(result -> (ReadableContainer<T>)result);
        return createCodec(idList, entryCodec, paletteProvider, defaultValue, reader);
    }

    /**
     * Creates a codec for a paletted container with a specific palette provider.
     * 
     * @return the created codec
     * 
     * @param entryCodec the codec for each entry in the palette
     * @param provider the palette provider that controls how the data are serialized and what
     * types of palette are used for what entry bit sizes
     */
    private static <T, C extends ReadableContainer<T>> Codec<C> createCodec(
        IndexedIterable<T> idList, Codec<T> entryCodec, PalettedContainer.PaletteProvider provider, T defaultValue, ReadableContainer.Reader<T, C> reader
    ) {
        return RecordCodecBuilder.<ReadableContainer.Serialized>create(
                instance -> instance.group(
                        entryCodec.mapResult(Codecs.orElsePartial(defaultValue))
                            .listOf()
                            .fieldOf("palette")
                            .forGetter(ReadableContainer.Serialized::paletteEntries),
                        Codec.LONG_STREAM.lenientOptionalFieldOf("data").forGetter(ReadableContainer.Serialized::storage)
                    )
                    .apply(instance, ReadableContainer.Serialized::new)
            )
            .comapFlatMap(
                serialized -> reader.read(idList, provider, (ReadableContainer.Serialized<T>)serialized), container -> container.serialize(idList, provider)
            );
    }

    private PalettedContainer(
        IndexedIterable<T> idList,
        PalettedContainer.PaletteProvider paletteProvider,
        PalettedContainer.DataProvider dataProvider,
        PaletteStorage storage,
        List<T> paletteEntries
    ) {
        this.idList = idList;
        this.paletteProvider = paletteProvider;
        this.data = new PalettedContainer.Data<>(dataProvider, storage, dataProvider.factory().create(dataProvider.bits(), idList, this, paletteEntries));
    }

    private PalettedContainer(PalettedContainer<T> container) {
        this.idList = container.idList;
        this.paletteProvider = container.paletteProvider;
        this.data = container.data.copy(this);
    }

    public PalettedContainer(IndexedIterable<T> idList, T object, PalettedContainer.PaletteProvider paletteProvider) {
        this.paletteProvider = paletteProvider;
        this.idList = idList;
        this.data = this.getCompatibleData(null, 0);
        this.data.palette.index(object);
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
        PalettedContainer.DataProvider dataProvider = this.paletteProvider.createDataProvider(this.idList.size(), bits);
        return previousData != null && dataProvider.equals(previousData.configuration())
            ? previousData
            : dataProvider.createData(this.idList, this, this.paletteProvider.getContainerSize());
    }

    @Override
    public int onResize(int newBits, T object) {
        PalettedContainer.Data<T> data = this.data;
        PalettedContainer.Data<T> data2 = this.getCompatibleData(data, newBits);
        data2.importFrom(data.palette, data.storage);
        this.data = data2;
        return data2.palette.index(object);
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
        int i = this.data.palette.index(value);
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
        int i = this.data.palette.index(value);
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
            data.palette.readPacket(buf);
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
            this.data.writePacket(buf);
        } finally {
            this.unlock();
        }
    }

    private static <T> DataResult<PalettedContainer<T>> read(
        IndexedIterable<T> idList, PalettedContainer.PaletteProvider paletteProvider, ReadableContainer.Serialized<T> serialized
    ) {
        List<T> list = serialized.paletteEntries();
        int i = idList.size();
        int j = paletteProvider.getContainerSize();
        int k = paletteProvider.getBits(i, list.size());
        PalettedContainer.DataProvider dataProvider = paletteProvider.createDataProvider(i, k);
        PaletteStorage paletteStorage;
        if (k == 0) {
            paletteStorage = new EmptyPaletteStorage(j);
        } else {
            Optional<LongStream> optional = serialized.storage();
            if (optional.isEmpty()) {
                return DataResult.error(() -> "Missing values for non-zero storage");
            }

            long[] ls = optional.get().toArray();

            try {
                if (dataProvider.factory() == PalettedContainer.PaletteProvider.ID_LIST) {
                    Palette<T> palette = new BiMapPalette<>(idList, k, (id, value) -> 0, list);
                    PackedIntegerArray packedIntegerArray = new PackedIntegerArray(k, j, ls);
                    int[] is = new int[j];
                    packedIntegerArray.writePaletteIndices(is);
                    applyEach(is, id -> idList.getRawId(palette.get(id)));
                    paletteStorage = new PackedIntegerArray(dataProvider.bits(), j, is);
                } else {
                    paletteStorage = new PackedIntegerArray(dataProvider.bits(), j, ls);
                }
            } catch (PackedIntegerArray.InvalidLengthException invalidLengthException) {
                return DataResult.error(() -> "Failed to read PalettedContainer: " + invalidLengthException.getMessage());
            }
        }

        return DataResult.success(new PalettedContainer<>(idList, paletteProvider, dataProvider, paletteStorage, list));
    }

    @Override
    public ReadableContainer.Serialized<T> serialize(IndexedIterable<T> idList, PalettedContainer.PaletteProvider paletteProvider) {
        this.lock();

        try {
            BiMapPalette<T> biMapPalette = new BiMapPalette<>(idList, this.data.storage.getElementBits(), this.dummyListener);
            int i = paletteProvider.getContainerSize();
            int[] is = new int[i];
            this.data.storage.writePaletteIndices(is);
            applyEach(is, id -> biMapPalette.index(this.data.palette.get(id)));
            int j = paletteProvider.getBits(idList.size(), biMapPalette.getSize());
            Optional<LongStream> optional;
            if (j != 0) {
                PackedIntegerArray packedIntegerArray = new PackedIntegerArray(j, i, is);
                optional = Optional.of(Arrays.stream(packedIntegerArray.getData()));
            } else {
                optional = Optional.empty();
            }

            return new ReadableContainer.Serialized<>(biMapPalette.getElements(), optional);
        } finally {
            this.unlock();
        }
    }

    /**
     * Applies {@code applier} to each value of {@code is}, modifying the array.
     * 
     * @implNote This caches the last value to be applied and its result, so {@code applier}
     * might not be called for all values. Note that this also causes the applier to
     * not be applied for initial {@code -1}s.
     */
    private static void applyEach(int[] is, IntUnaryOperator applier) {
        int i = -1;
        int j = -1;

        for (int k = 0; k < is.length; k++) {
            int l = is[k];
            if (l != i) {
                i = l;
                j = applier.applyAsInt(l);
            }

            is[k] = j;
        }
    }

    @Override
    public int getPacketSize() {
        return this.data.getPacketSize();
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
        return new PalettedContainer<>(this.idList, this.data.palette.get(0), this.paletteProvider);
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
    record Data<T>(PalettedContainer.DataProvider configuration, PaletteStorage storage, Palette<T> palette) {
        /**
         * Imports the data from the other {@code storage} with the other
         * {@code palette}.
         */
        public void importFrom(Palette<T> palette, PaletteStorage storage) {
            for (int i = 0; i < storage.getSize(); i++) {
                T object = palette.get(storage.get(i));
                this.storage.set(i, this.palette.index(object));
            }
        }

        /**
         * {@return the size of this data, in bytes, when written to a packet}
         * 
         * @see #writePacket(PacketByteBuf)
         */
        public int getPacketSize() {
            return 1 + this.palette.getPacketSize() + this.storage.getData().length * 8;
        }

        public void writePacket(PacketByteBuf buf) {
            buf.writeByte(this.storage.getElementBits());
            this.palette.writePacket(buf);
            buf.writeFixedLengthLongArray(this.storage.getData());
        }

        public PalettedContainer.Data<T> copy(PaletteResizeListener<T> resizeListener) {
            return new PalettedContainer.Data<>(this.configuration, this.storage.copy(), this.palette.copy(resizeListener));
        }
    }

    /**
     * A palette data provider constructs an empty data for a paletted
     * container given a palette provider and a desired entry size in bits.
     */
    record DataProvider(Palette.Factory factory, int bits) {
        public <T> PalettedContainer.Data<T> createData(IndexedIterable<T> idList, PaletteResizeListener<T> listener, int size) {
            PaletteStorage paletteStorage = this.bits == 0 ? new EmptyPaletteStorage(size) : new PackedIntegerArray(this.bits, size);
            Palette<T> palette = this.factory.create(this.bits, idList, listener, List.of());
            return new PalettedContainer.Data<>(this, paletteStorage, palette);
        }
    }

    /**
     * A palette provider determines what type of palette to choose given the
     * bits used to represent each element. In addition, it controls how the
     * data in the serialized container is read based on the palette given.
     */
    public abstract static class PaletteProvider {
        public static final Palette.Factory SINGULAR = SingularPalette::create;
        public static final Palette.Factory ARRAY = ArrayPalette::create;
        public static final Palette.Factory BI_MAP = BiMapPalette::create;
        static final Palette.Factory ID_LIST = IdListPalette::create;
        static final PalettedContainer.DataProvider field_62438 = new PalettedContainer.DataProvider(SINGULAR, 0);
        static final PalettedContainer.DataProvider field_62439 = new PalettedContainer.DataProvider(ARRAY, 1);
        static final PalettedContainer.DataProvider field_62440 = new PalettedContainer.DataProvider(ARRAY, 2);
        static final PalettedContainer.DataProvider field_62441 = new PalettedContainer.DataProvider(ARRAY, 3);
        static final PalettedContainer.DataProvider field_62442 = new PalettedContainer.DataProvider(ARRAY, 4);
        static final PalettedContainer.DataProvider field_62443 = new PalettedContainer.DataProvider(BI_MAP, 5);
        static final PalettedContainer.DataProvider field_62444 = new PalettedContainer.DataProvider(BI_MAP, 6);
        static final PalettedContainer.DataProvider field_62445 = new PalettedContainer.DataProvider(BI_MAP, 7);
        static final PalettedContainer.DataProvider field_62446 = new PalettedContainer.DataProvider(BI_MAP, 8);
        /**
         * A palette provider that stores {@code 4096} objects in a container.
         * Used in vanilla by block states in a chunk section.
         */
        public static final PalettedContainer.PaletteProvider BLOCK_STATE = new PalettedContainer.PaletteProvider(4) {
            @Override
            public PalettedContainer.DataProvider createDataProvider(int i, int bits) {
                return switch (bits) {
                    case 0 -> PalettedContainer.PaletteProvider.field_62438;
                    case 1, 2, 3, 4 -> PalettedContainer.PaletteProvider.field_62442;
                    case 5 -> PalettedContainer.PaletteProvider.field_62443;
                    case 6 -> PalettedContainer.PaletteProvider.field_62444;
                    case 7 -> PalettedContainer.PaletteProvider.field_62445;
                    case 8 -> PalettedContainer.PaletteProvider.field_62446;
                    default -> new PalettedContainer.DataProvider(PalettedContainer.PaletteProvider.ID_LIST, MathHelper.ceilLog2(i));
                };
            }
        };
        /**
         * A palette provider that stores {@code 64} objects in a container.
         * Used in vanilla by biomes in a chunk section.
         */
        public static final PalettedContainer.PaletteProvider BIOME = new PalettedContainer.PaletteProvider(2) {
            @Override
            public PalettedContainer.DataProvider createDataProvider(int i, int bits) {
                return switch (bits) {
                    case 0 -> PalettedContainer.PaletteProvider.field_62438;
                    case 1 -> PalettedContainer.PaletteProvider.field_62439;
                    case 2 -> PalettedContainer.PaletteProvider.field_62440;
                    case 3 -> PalettedContainer.PaletteProvider.field_62441;
                    default -> new PalettedContainer.DataProvider(PalettedContainer.PaletteProvider.ID_LIST, MathHelper.ceilLog2(i));
                };
            }
        };
        private final int edgeBits;

        PaletteProvider(int edgeBits) {
            this.edgeBits = edgeBits;
        }

        /**
         * {@return the size of the container's data desired by this provider}
         */
        public int getContainerSize() {
            return 1 << this.edgeBits * 3;
        }

        /**
         * {@return the index of an object in the storage given its x, y, z coordinates}
         * 
         * @param x the x coordinate
         * @param y the y coordinate
         * @param z the z coordinate
         */
        public int computeIndex(int x, int y, int z) {
            return (y << this.edgeBits | z) << this.edgeBits | x;
        }

        /**
         * Creates a data provider that is suitable to represent objects with
         * {@code bits} size in the storage.
         * 
         * @return the data provider
         * 
         * @param bits the number of bits needed to represent all palette entries
         */
        protected abstract PalettedContainer.DataProvider createDataProvider(int i, int bits);

        int getBits(int i, int size) {
            int j = MathHelper.ceilLog2(size);
            PalettedContainer.DataProvider dataProvider = this.createDataProvider(i, j);
            return dataProvider.factory() == ID_LIST ? j : dataProvider.bits();
        }
    }
}

