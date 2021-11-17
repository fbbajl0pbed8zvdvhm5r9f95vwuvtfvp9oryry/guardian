package net.minecraft.world.level.chunk;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Semaphore;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.DebugBuffer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.util.ZeroBitStorage;

public class PalettedContainer<T> implements PaletteResize<T> {
    private static final int MIN_PALETTE_BITS = 0;
    private final PaletteResize<T> dummyPaletteResize = (i, objectx) -> {
        return 0;
    };
    private final IdMap<T> registry;
    private volatile Data<T> data;
    private final Strategy strategy;
    private final Semaphore lock = new Semaphore(1);
    @Nullable
    private final DebugBuffer<Pair<Thread, StackTraceElement[]>> traces = null;

    public void acquire() {
        if (this.traces != null) {
            Thread thread = Thread.currentThread();
            this.traces.push(Pair.of(thread, thread.getStackTrace()));
        }

        ThreadingDetector.checkAndLock(this.lock, this.traces, "PalettedContainer");
    }

    public void release() {
        this.lock.release();
    }

    public static <T> Codec<PalettedContainer<T>> codec(IdMap<T> idMap, Codec<T> codec, Strategy strategy, T object) {
        return RecordCodecBuilder.create((instance) -> {
            return instance.group(codec.mapResult(ExtraCodecs.orElsePartial(object)).listOf().fieldOf("palette").forGetter(DiscData::paletteEntries), Codec.LONG_STREAM.optionalFieldOf("data").forGetter(DiscData::storage)).apply(instance, (BiFunction)(DiscData::new));
        }).comapFlatMap((discData) -> {
            return read(idMap, strategy, discData);
        }, (palettedContainer) -> {
            return palettedContainer.write(idMap, strategy);
        });
    }

    public PalettedContainer(IdMap<T> idMap, Strategy strategy, Configuration<T> configuration, BitStorage bitStorage, List<T> list) {
        this.registry = idMap;
        this.strategy = strategy;
        Palette<T> palette = configuration.factory().create(configuration.bits(), idMap, this, list);
        this.data = new Data(configuration, bitStorage, palette);
    }

    public PalettedContainer(IdMap<T> idMap, T object, Strategy strategy) {
        this.strategy = strategy;
        this.registry = idMap;
        this.data = this.createOrReuseData((Data)null, 0);
        this.data.palette.idFor(object);
    }

    private Data<T> createOrReuseData(@Nullable Data<T> data, int i) {
        Configuration<T> configuration = this.strategy.getConfiguration(this.registry, i);
        return data != null && configuration.equals(data.configuration()) ? data : configuration.createData(this.registry, this, this.strategy.size());
    }

    public int onResize(int i, T object) {
        Data<T> data = this.data;
        Data<T> data2 = this.createOrReuseData(data, i);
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

        return var5;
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
        this.data.set(i, object);
    }

    public T get(int i, int j, int k) {
        return this.get(this.strategy.getIndex(i, j, k));
    }

    protected T get(int i) {
        Data<T> data = this.data;
        return data.palette.valueFor(data.storage.get(i));
    }

    public void getAll(Consumer<T> consumer) {
        Palette<T> palette = this.data.palette();
        if (palette instanceof GlobalPalette<T> globalPalette) {
            IntSet intSet = new IntArraySet();
            BitStorage var10000 = this.data.storage;
            Objects.requireNonNull(intSet);
            var10000.getAll(intSet::add);
            intSet.forEach((ix) -> {
                consumer.accept(globalPalette.valueFor(ix));
            });
        } else {
            int i = palette.getSize();

            for(int j = 0; j < i; ++j) {
                consumer.accept(palette.valueFor(j));
            }
        }

    }

    public void read(FriendlyByteBuf friendlyByteBuf) {
        this.acquire();

        try {
            int i = friendlyByteBuf.readByte();
            Data<T> data = this.createOrReuseData(this.data, i);
            data.palette.read(friendlyByteBuf);
            friendlyByteBuf.readLongArray(data.storage.getRaw());
            this.data = data;
        } finally {
            this.release();
        }

    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.acquire();

        try {
            this.data.write(friendlyByteBuf);
        } finally {
            this.release();
        }

    }

    private static <T> DataResult<PalettedContainer<T>> read(IdMap<T> idMap, Strategy strategy, DiscData<T> discData) {
        List<T> list = discData.paletteEntries();
        int i = strategy.size();
        int j = strategy.calculateBitsForSerialization(idMap, list.size());
        Configuration<T> configuration = strategy.getConfiguration(idMap, j);
        Object bitStorage4;
        if (j == 0) {
            bitStorage4 = new ZeroBitStorage(i);
        } else {
            Optional<LongStream> optional = discData.storage();
            if (optional.isEmpty()) {
                return DataResult.error("Missing values for non-zero storage");
            }

            long[] ls = ((LongStream)optional.get()).toArray();

            try {
                if (configuration.factory() == PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY) {
                    Palette<T> palette = new HashMapPalette(idMap, j, (ix, object) -> {
                        return 0;
                    }, list);
                    SimpleBitStorage simpleBitStorage = new SimpleBitStorage(j, strategy.size(), ls);
                    IntStream intStream = IntStream.range(0, simpleBitStorage.getSize()).map((ix) -> {
                        return idMap.getId(palette.valueFor(simpleBitStorage.get(ix)));
                    });
                    bitStorage4 = new SimpleBitStorage(configuration.bits(), i, intStream);
                } else {
                    bitStorage4 = new SimpleBitStorage(configuration.bits(), i, ls);
                }
            } catch (SimpleBitStorage.InitializationException var13) {
                return DataResult.error("Failed to read PalettedContainer: " + var13.getMessage());
            }
        }

        return DataResult.success(new PalettedContainer(idMap, strategy, configuration, (BitStorage)bitStorage4, list));
    }

    private DiscData<T> write(IdMap<T> idMap, Strategy strategy) {
        this.acquire();

        try {
            HashMapPalette<T> hashMapPalette = new HashMapPalette(idMap, this.data.storage.getBits(), this.dummyPaletteResize);
            T object = null;
            int i = -1;
            int j = strategy.size();
            int[] is = new int[j];

            int l;
            for(l = 0; l < j; ++l) {
                T object2 = this.get(l);
                if (object2 != object) {
                    object = object2;
                    i = hashMapPalette.idFor(object2);
                }

                is[l] = i;
            }

            l = strategy.calculateBitsForSerialization(idMap, hashMapPalette.getSize());
            Optional optional2;
            if (l != 0) {
                BitStorage bitStorage = new SimpleBitStorage(l, j);

                for(int m = 0; m < is.length; ++m) {
                    bitStorage.set(m, is[m]);
                }

                long[] ls = bitStorage.getRaw();
                optional2 = Optional.of(Arrays.stream(ls));
            } else {
                optional2 = Optional.empty();
            }

            DiscData var15 = new DiscData(hashMapPalette.getEntries(), optional2);
            return var15;
        } finally {
            this.release();
        }
    }

    public int getSerializedSize() {
        return this.data.getSerializedSize();
    }

    public boolean maybeHas(Predicate<T> predicate) {
        return this.data.palette.maybeHas(predicate);
    }

    public void count(CountConsumer<T> countConsumer) {
        Int2IntMap int2IntMap = new Int2IntOpenHashMap();
        this.data.storage.getAll((i) -> {
            int2IntMap.put(i, int2IntMap.get(i) + 1);
        });
        int2IntMap.int2IntEntrySet().forEach((entry) -> {
            countConsumer.accept(this.data.palette.valueFor(entry.getIntKey()), entry.getIntValue());
        });
    }

    public abstract static class Strategy {
        public static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create;
        public static final Palette.Factory LINEAR_PALETTE_FACTORY = LinearPalette::create;
        public static final Palette.Factory HASHMAP_PALETTE_FACTORY = HashMapPalette::create;
        static final Palette.Factory GLOBAL_PALETTE_FACTORY = GlobalPalette::create;
        public static final Strategy SECTION_STATES = new Strategy(4) {
            public <A> Configuration<A> getConfiguration(IdMap<A> idMap, int i) {
                Configuration var10000;
                switch (i) {
                    case 0:
                        var10000 = new Configuration(SINGLE_VALUE_PALETTE_FACTORY, i);
                        break;
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                        var10000 = new Configuration(LINEAR_PALETTE_FACTORY, 4);
                        break;
                    case 5:
                    case 6:
                    case 7:
                    case 8:
                        var10000 = new Configuration(HASHMAP_PALETTE_FACTORY, i);
                        break;
                    default:
                        var10000 = new Configuration(PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY, Mth.ceillog2(idMap.size()));
                }

                return var10000;
            }
        };
        public static final Strategy SECTION_BIOMES = new Strategy(2) {
            public <A> Configuration<A> getConfiguration(IdMap<A> idMap, int i) {
                Configuration var10000;
                switch (i) {
                    case 0:
                        var10000 = new Configuration(SINGLE_VALUE_PALETTE_FACTORY, i);
                        break;
                    case 1:
                    case 2:
                    case 3:
                        var10000 = new Configuration(LINEAR_PALETTE_FACTORY, i);
                        break;
                    default:
                        var10000 = new Configuration(PalettedContainer.Strategy.GLOBAL_PALETTE_FACTORY, Mth.ceillog2(idMap.size()));
                }

                return var10000;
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

        public abstract <A> Configuration<A> getConfiguration(IdMap<A> var1, int var2);

        <A> int calculateBitsForSerialization(IdMap<A> idMap, int i) {
            int j = Mth.ceillog2(i);
            Configuration<A> configuration = this.getConfiguration(idMap, j);
            return configuration.factory() == GLOBAL_PALETTE_FACTORY ? j : configuration.bits();
        }
    }

    private static record Configuration<T>(Palette.Factory factory, int bits) {
        Configuration(Palette.Factory factory, int i) {
            this.factory = factory;
            this.bits = i;
        }

        public Data<T> createData(IdMap<T> idMap, PaletteResize<T> paletteResize, int i) {
            BitStorage bitStorage = this.bits == 0 ? new ZeroBitStorage(i) : new SimpleBitStorage(this.bits, i);
            Palette<T> palette = this.factory.create(this.bits, idMap, paletteResize, List.of());
            return new Data(this, (BitStorage)bitStorage, palette);
        }

        public Palette.Factory factory() {
            return this.factory;
        }

        public int bits() {
            return this.bits;
        }
    }

    private static record Data<T>(Configuration<T> configuration, BitStorage storage, Palette<T> palette) {
        Data(Configuration<T> configuration, BitStorage bitStorage, Palette<T> palette) {
            this.configuration = configuration;
            this.storage = bitStorage;
            this.palette = palette;
        }

        public void copyFrom(Palette<T> palette, BitStorage bitStorage) {
            for(int i = 0; i < bitStorage.getSize(); ++i) {
                this.set(i, palette.valueFor(bitStorage.get(i)));
            }

        }

        public void set(int i, T object) {
            this.storage.set(i, this.palette.idFor(object));
        }

        public int getSerializedSize() {
            return 1 + this.palette.getSerializedSize() + FriendlyByteBuf.getVarIntSize(this.storage.getSize()) + this.storage.getRaw().length * 8;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeByte(this.storage.getBits());
            this.palette.write(friendlyByteBuf);
            friendlyByteBuf.writeLongArray(this.storage.getRaw());
        }

        public Configuration<T> configuration() {
            return this.configuration;
        }

        public BitStorage storage() {
            return this.storage;
        }

        public Palette<T> palette() {
            return this.palette;
        }
    }

    private static record DiscData<T>(List<T> paletteEntries, Optional<LongStream> storage) {
        DiscData(List<T> list, Optional<LongStream> optional) {
            this.paletteEntries = list;
            this.storage = optional;
        }

        public List<T> paletteEntries() {
            return this.paletteEntries;
        }

        public Optional<LongStream> storage() {
            return this.storage;
        }
    }

    @FunctionalInterface
    public interface CountConsumer<T> {
        void accept(T var1, int var2);
    }
}

