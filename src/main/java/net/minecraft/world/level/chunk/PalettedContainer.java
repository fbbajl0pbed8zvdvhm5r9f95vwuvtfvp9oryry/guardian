package net.minecraft.world.level.chunk;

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
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.util.ZeroBitStorage;

public class PalettedContainer<T> implements PaletteResize<T>, PalettedContainerRO<T> {
    private static final int MIN_PALETTE_BITS = 0;
    private final PaletteResize<T> dummyPaletteResize = (i, object) -> 0;
    private final IdMap<T> registry;
    private volatile PalettedContainer.Data<T> data;
    private final PalettedContainer.Strategy strategy;
    private final ThreadingDetector threadingDetector = new ThreadingDetector("PalettedContainer");

    public void acquire() {
        this.threadingDetector.checkAndLock();
    }

    public void release() {
        this.threadingDetector.checkAndUnlock();
    }

    public static <T> Codec<PalettedContainer<T>> codecRW(IdMap<T> idMap, Codec<T> codec, PalettedContainer.Strategy strategy, T object) {
        PalettedContainerRO.Unpacker<T, PalettedContainer<T>> unpacker = PalettedContainer::unpack;
        return codec(idMap, codec, strategy, object, unpacker);
    }

    public static <T> Codec<PalettedContainerRO<T>> codecRO(IdMap<T> idMap, Codec<T> codec, PalettedContainer.Strategy strategy, T object) {
        PalettedContainerRO.Unpacker<T, PalettedContainerRO<T>> unpacker = (idMapx, strategyx, packedData) -> unpack(idMapx, strategyx, packedData)
            .map(palettedContainer -> (PalettedContainerRO<T>)palettedContainer);
        return codec(idMap, codec, strategy, object, unpacker);
    }

    private static <T, C extends PalettedContainerRO<T>> Codec<C> codec(
        IdMap<T> idMap, Codec<T> codec, PalettedContainer.Strategy strategy, T object, PalettedContainerRO.Unpacker<T, C> unpacker
    ) {
        return RecordCodecBuilder.<PalettedContainerRO.PackedData>create(
                instance -> instance.group(
                        codec.mapResult(ExtraCodecs.orElsePartial(object))
                            .listOf()
                            .fieldOf("palette")
                            .forGetter(PalettedContainerRO.PackedData::paletteEntries),
                        Codec.LONG_STREAM.lenientOptionalFieldOf("data").forGetter(PalettedContainerRO.PackedData::storage)
                    )
                    .apply(instance, PalettedContainerRO.PackedData::new)
            )
            .comapFlatMap(
                packedData -> unpacker.read(idMap, strategy, (PalettedContainerRO.PackedData<T>)packedData),
                palettedContainerRO -> palettedContainerRO.pack(idMap, strategy)
            );
    }

    private PalettedContainer(
        IdMap<T> idMap, PalettedContainer.Strategy strategy, PalettedContainer.Configuration configuration, BitStorage bitStorage, List<T> list
    ) {
        this.registry = idMap;
        this.strategy = strategy;
        this.data = new PalettedContainer.Data<>(configuration, bitStorage, configuration.factory().create(configuration.bits(), idMap, this, list));
    }

    private PalettedContainer(PalettedContainer<T> palettedContainer) {
        this.registry = palettedContainer.registry;
        this.strategy = palettedContainer.strategy;
        this.data = palettedContainer.data.copy(this);
    }

    public PalettedContainer(IdMap<T> idMap, T object, PalettedContainer.Strategy strategy) {
        this.strategy = strategy;
        this.registry = idMap;
        this.data = this.createOrReuseData(null, 0);
        this.data.palette.idFor(object);
    }

    private PalettedContainer.Data<T> createOrReuseData(@Nullable PalettedContainer.Data<T> data, int i) {
        PalettedContainer.Configuration configuration = this.strategy.getConfiguration(this.registry.size(), i);
        return data != null && configuration.equals(data.configuration()) ? data : configuration.createData(this.registry, this, this.strategy.size());
    }

    @Override
    public int onResize(int i, T object) {
        PalettedContainer.Data<T> data = this.data;
        PalettedContainer.Data<T> data2 = this.createOrReuseData(data, i);
        data2.copyFrom(data.palette, data.storage);
        this.data = data2;
        return data2.palette.idFor(object);
    }

    public T getAndSet(int i, int j, int k, T object) {
        this.acquire();

        Object var5;
        try {
            var5 = this.getAndSet(this.strategy.getIndex(i, j, k), object);
        } finally {
            this.release();
        }

        return (T)var5;
    }

    public T getAndSetUnchecked(int i, int j, int k, T object) {
        return this.getAndSet(this.strategy.getIndex(i, j, k), object);
    }

    private T getAndSet(int i, T object) {
        int j = this.data.palette.idFor(object);
        int k = this.data.storage.getAndSet(i, j);
        return this.data.palette.valueFor(k);
    }

    public void set(int i, int j, int k, T object) {
        this.acquire();

        try {
            this.set(this.strategy.getIndex(i, j, k), object);
        } finally {
            this.release();
        }
    }

    private void set(int i, T object) {
        int j = this.data.palette.idFor(object);
        this.data.storage.set(i, j);
    }

    @Override
    public T get(int i, int j, int k) {
        return this.get(this.strategy.getIndex(i, j, k));
    }

    protected T get(int i) {
        PalettedContainer.Data<T> data = this.data;
        return data.palette.valueFor(data.storage.get(i));
    }

    @Override
    public void getAll(Consumer<T> consumer) {
        Palette<T> palette = this.data.palette();
        IntSet intSet = new IntArraySet();
        this.data.storage.getAll(intSet::add);
        intSet.forEach(i -> consumer.accept(palette.valueFor(i)));
    }

    public void read(FriendlyByteBuf friendlyByteBuf) {
        this.acquire();

        try {
            int i = friendlyByteBuf.readByte();
            PalettedContainer.Data<T> data = this.createOrReuseData(this.data, i);
            data.palette.read(friendlyByteBuf);
            friendlyByteBuf.readFixedSizeLongArray(data.storage.getRaw());
            this.data = data;
        } finally {
            this.release();
        }
    }

    @Override
    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.acquire();

        try {
            this.data.write(friendlyByteBuf);
        } finally {
            this.release();
        }
    }

    private static <T> DataResult<PalettedContainer<T>> unpack(
        IdMap<T> idMap, PalettedContainer.Strategy strategy, PalettedContainerRO.PackedData<T> packedData
    ) {
        List<T> list = packedData.paletteEntries();
        int i = idMap.size();
        int j = strategy.size();
        int k = strategy.calculateBitsForSerialization(i, list.size());
        PalettedContainer.Configuration configuration = strategy.getConfiguration(i, k);
        BitStorage bitStorage;
        if (k == 0) {
            bitStorage = new ZeroBitStorage(j);
        } else {
            Optional<LongStream> optional = packedData.storage();
            if (optional.isEmpty()) {
                return DataResult.error(() -> "Missing values for non-zero storage");
            }

            long[] ls = optional.get().toArray();

            try {
                if (configuration.factory() == PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY) {
                    Palette<T> palette = new HashMapPalette<>(idMap, k, (ix, object) -> 0, list);
                    SimpleBitStorage simpleBitStorage = new SimpleBitStorage(k, j, ls);
                    int[] is = new int[j];
                    simpleBitStorage.unpack(is);
                    swapPalette(is, ix -> idMap.getId(palette.valueFor(ix)));
                    bitStorage = new SimpleBitStorage(configuration.bits(), j, is);
                } else {
                    bitStorage = new SimpleBitStorage(configuration.bits(), j, ls);
                }
            } catch (SimpleBitStorage.InitializationException initializationException) {
                return DataResult.error(() -> "Failed to read PalettedContainer: " + initializationException.getMessage());
            }
        }

        return DataResult.success(new PalettedContainer<>(idMap, strategy, configuration, bitStorage, list));
    }

    @Override
    public PalettedContainerRO.PackedData<T> pack(IdMap<T> idMap, PalettedContainer.Strategy strategy) {
        this.acquire();

        PalettedContainerRO.PackedData var12;
        try {
            HashMapPalette<T> hashMapPalette = new HashMapPalette<>(idMap, this.data.storage.getBits(), this.dummyPaletteResize);
            int i = strategy.size();
            int[] is = new int[i];
            this.data.storage.unpack(is);
            swapPalette(is, ix -> hashMapPalette.idFor(this.data.palette.valueFor(ix)));
            int j = strategy.calculateBitsForSerialization(idMap.size(), hashMapPalette.getSize());
            Optional<LongStream> optional;
            if (j != 0) {
                SimpleBitStorage simpleBitStorage = new SimpleBitStorage(j, i, is);
                optional = Optional.of(Arrays.stream(simpleBitStorage.getRaw()));
            } else {
                optional = Optional.empty();
            }

            var12 = new PalettedContainerRO.PackedData<>(hashMapPalette.getEntries(), optional);
        } finally {
            this.release();
        }

        return var12;
    }

    private static void swapPalette(int[] is, IntUnaryOperator intUnaryOperator) {
        int i = -1;
        int j = -1;

        for (int k = 0; k < is.length; k++) {
            int l = is[k];
            if (l != i) {
                i = l;
                j = intUnaryOperator.applyAsInt(l);
            }

            is[k] = j;
        }
    }

    @Override
    public int getSerializedSize() {
        return this.data.getSerializedSize();
    }

    @Override
    public boolean maybeHas(Predicate<T> predicate) {
        return this.data.palette.maybeHas(predicate);
    }

    @Override
    public PalettedContainer<T> copy() {
        return new PalettedContainer<>(this);
    }

    @Override
    public PalettedContainer<T> recreate() {
        return new PalettedContainer<>(this.registry, this.data.palette.valueFor(0), this.strategy);
    }

    @Override
    public void count(PalettedContainer.CountConsumer<T> countConsumer) {
        if (this.data.palette.getSize() == 1) {
            countConsumer.accept(this.data.palette.valueFor(0), this.data.storage.getSize());
        } else {
            Int2IntOpenHashMap int2IntOpenHashMap = new Int2IntOpenHashMap();
            this.data.storage.getAll(i -> int2IntOpenHashMap.addTo(i, 1));
            int2IntOpenHashMap.int2IntEntrySet().forEach(entry -> countConsumer.accept(this.data.palette.valueFor(entry.getIntKey()), entry.getIntValue()));
        }
    }

    record Configuration(Palette.Factory factory, int bits) {
        public <T> PalettedContainer.Data<T> createData(IdMap<T> idMap, PaletteResize<T> paletteResize, int i) {
            BitStorage bitStorage = this.bits == 0 ? new ZeroBitStorage(i) : new SimpleBitStorage(this.bits, i);
            Palette<T> palette = this.factory.create(this.bits, idMap, paletteResize, List.of());
            return new PalettedContainer.Data<>(this, bitStorage, palette);
        }
    }

    @FunctionalInterface
    public interface CountConsumer<T> {
        void accept(T object, int i);
    }

    record Data<T>(PalettedContainer.Configuration configuration, BitStorage storage, Palette<T> palette) {
        public void copyFrom(Palette<T> palette, BitStorage bitStorage) {
            for (int i = 0; i < bitStorage.getSize(); i++) {
                T object = palette.valueFor(bitStorage.get(i));
                this.storage.set(i, this.palette.idFor(object));
            }
        }

        public int getSerializedSize() {
            return 1 + this.palette.getSerializedSize() + this.storage.getRaw().length * 8;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeByte(this.storage.getBits());
            this.palette.write(friendlyByteBuf);
            friendlyByteBuf.writeFixedSizeLongArray(this.storage.getRaw());
        }

        public PalettedContainer.Data<T> copy(PaletteResize<T> paletteResize) {
            return new PalettedContainer.Data<>(this.configuration, this.storage.copy(), this.palette.copy(paletteResize));
        }
    }

    public abstract static class Strategy {
        public static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create;
        public static final Palette.Factory LINEAR_PALETTE_FACTORY = LinearPalette::create;
        public static final Palette.Factory HASHMAP_PALETTE_FACTORY = HashMapPalette::create;
        static final Palette.Factory GLOBAL_PALETTE_FACTORY = GlobalPalette::create;
        static final PalettedContainer.Configuration ZERO_BITS = new PalettedContainer.Configuration(SINGLE_VALUE_PALETTE_FACTORY, 0);
        static final PalettedContainer.Configuration ONE_BIT_LINEAR = new PalettedContainer.Configuration(LINEAR_PALETTE_FACTORY, 1);
        static final PalettedContainer.Configuration TWO_BITS_LINEAR = new PalettedContainer.Configuration(LINEAR_PALETTE_FACTORY, 2);
        static final PalettedContainer.Configuration THREE_BITS_LINEAR = new PalettedContainer.Configuration(LINEAR_PALETTE_FACTORY, 3);
        static final PalettedContainer.Configuration FOUR_BITS_LINEAR = new PalettedContainer.Configuration(LINEAR_PALETTE_FACTORY, 4);
        static final PalettedContainer.Configuration FIVE_BITS_HASHMAP = new PalettedContainer.Configuration(HASHMAP_PALETTE_FACTORY, 5);
        static final PalettedContainer.Configuration SIX_BITS_HASHMAP = new PalettedContainer.Configuration(HASHMAP_PALETTE_FACTORY, 6);
        static final PalettedContainer.Configuration SEVEN_BITS_HASHMAP = new PalettedContainer.Configuration(HASHMAP_PALETTE_FACTORY, 7);
        static final PalettedContainer.Configuration EIGHT_BITS_HASHMAP = new PalettedContainer.Configuration(HASHMAP_PALETTE_FACTORY, 8);
        public static final PalettedContainer.Strategy SECTION_STATES = new PalettedContainer.Strategy(4) {
            @Override
            public PalettedContainer.Configuration getConfiguration(int i, int j) {
                return switch (j) {
                    case 0 -> PalettedContainer.Strategy.ZERO_BITS;
                    case 1, 2, 3, 4 -> PalettedContainer.Strategy.FOUR_BITS_LINEAR;
                    case 5 -> PalettedContainer.Strategy.FIVE_BITS_HASHMAP;
                    case 6 -> PalettedContainer.Strategy.SIX_BITS_HASHMAP;
                    case 7 -> PalettedContainer.Strategy.SEVEN_BITS_HASHMAP;
                    case 8 -> PalettedContainer.Strategy.EIGHT_BITS_HASHMAP;
                    default -> new PalettedContainer.Configuration(PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY, Mth.ceillog2(i));
                };
            }
        };
        public static final PalettedContainer.Strategy SECTION_BIOMES = new PalettedContainer.Strategy(2) {
            @Override
            public PalettedContainer.Configuration getConfiguration(int i, int j) {
                return switch (j) {
                    case 0 -> PalettedContainer.Strategy.ZERO_BITS;
                    case 1 -> PalettedContainer.Strategy.ONE_BIT_LINEAR;
                    case 2 -> PalettedContainer.Strategy.TWO_BITS_LINEAR;
                    case 3 -> PalettedContainer.Strategy.THREE_BITS_LINEAR;
                    default -> new PalettedContainer.Configuration(PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY, Mth.ceillog2(i));
                };
            }
        };
        private final int sizeBits;

        Strategy(int i) {
            this.sizeBits = i;
        }

        public int size() {
            return 1 << this.sizeBits * 3;
        }

        public int getIndex(int i, int j, int k) {
            return (j << this.sizeBits | k) << this.sizeBits | i;
        }

        protected abstract PalettedContainer.Configuration getConfiguration(int i, int j);

        int calculateBitsForSerialization(int i, int j) {
            int k = Mth.ceillog2(j);
            PalettedContainer.Configuration configuration = this.getConfiguration(i, k);
            return configuration.factory() == GLOBAL_PALETTE_FACTORY ? k : configuration.bits();
        }
    }
}

