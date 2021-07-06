package net.minecraft.world.level.chunk;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.concurrent.Semaphore;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.IdMapper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.DebugBuffer;
import net.minecraft.util.Mth;
import net.minecraft.util.ThreadingDetector;

public class PalettedContainer<T> implements PaletteResize<T> {
    private static final int SIZE = 4096;
    public static final int GLOBAL_PALETTE_BITS = 9;
    public static final int MIN_PALETTE_SIZE = 4;
    private final Palette<T> globalPalette;
    private final PaletteResize<T> dummyPaletteResize = (bits, objectAdded) -> 0;
    private final IdMapper<T> registry;
    private final Function<CompoundTag, T> reader;
    private final Function<T, CompoundTag> writer;
    private final T defaultValue;
    protected BitStorage storage;
    private Palette<T> palette;
    private int bits;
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

    public PalettedContainer(Palette<T> globalPalette, IdMapper<T> registry, Function<CompoundTag, T> reader, Function<T, CompoundTag> writer, T defaultValue) {
        this.globalPalette = globalPalette;
        this.registry = registry;
        this.reader = reader;
        this.writer = writer;
        this.defaultValue = defaultValue;
        this.setBits(4);
    }

    private static int getIndex(int x, int y, int z) {
        return y << 8 | z << 4 | x;
    }

    private void setBits(int bits) {
        if (bits != this.bits) {
            this.bits = bits;
            if (this.bits <= 4) {
                this.bits = 4;
                this.palette = new LinearPalette<>(this.registry, this.bits, this, this.reader);
            } else if (this.bits < 9) {
                this.palette = new HashMapPalette<>(this.registry, this.bits, this, this.reader, this.writer);
            } else {
                this.palette = this.globalPalette;
                this.bits = Mth.ceillog2(this.registry.size());
            }

            this.palette.idFor(this.defaultValue);
            this.storage = new BitStorage(this.bits, 4096);
        }
    }

    /**
     * Called when the underlying palette needs to resize itself to support additional objects.
     * @return The new integer mapping for the object added.
     * 
     * @param bits The new palette size, in bits.
     */
    @Override
    public int onResize(int bits, T objectAdded) {
        BitStorage bitStorage = this.storage;
        Palette<T> palette = this.palette;
        this.setBits(bits);

        for (int i = 0; i < bitStorage.getSize(); i++) {
            T object = palette.valueFor(bitStorage.get(i));
            if (object != null) {
                this.set(i, object);
            }
        }

        return this.palette.idFor(objectAdded);
    }

    public T getAndSet(int x, int y, int z, T state) {
        try {
            this.acquire();
            return this.getAndSet(getIndex(x, y, z), state);
        } finally {
            this.release();
        }
    }

    public T getAndSetUnchecked(int x, int y, int z, T state) {
        return this.getAndSet(getIndex(x, y, z), state);
    }

    private T getAndSet(int index, T state) {
        int i = this.palette.idFor(state);
        int j = this.storage.getAndSet(index, i);
        T object = this.palette.valueFor(j);
        return object == null ? this.defaultValue : object;
    }

    public void set(int x, int y, int z, T state) {
        try {
            this.acquire();
            this.set(getIndex(x, y, z), state);
        } finally {
            this.release();
        }
    }

    private void set(int index, T state) {
        int i = this.palette.idFor(state);
        this.storage.set(index, i);
    }

    public T get(int x, int y, int z) {
        return this.get(getIndex(x, y, z));
    }

    protected T get(int index) {
        T object = this.palette.valueFor(this.storage.get(index));
        return object == null ? this.defaultValue : object;
    }

    public void read(FriendlyByteBuf buffer) {
        try {
            this.acquire();
            int i = buffer.readByte();
            if (this.bits != i) {
                this.setBits(i);
            }

            this.palette.read(buffer);
            buffer.readLongArray(this.storage.getRaw());
        } finally {
            this.release();
        }
    }

    public void write(FriendlyByteBuf buffer) {
        try {
            this.acquire();
            buffer.writeByte(this.bits);
            this.palette.write(buffer);
            buffer.writeLongArray(this.storage.getRaw());
        } finally {
            this.release();
        }
    }

    public void read(ListTag tag, long[] data) {
        try {
            this.acquire();
            int i = Math.max(4, Mth.ceillog2(tag.size()));
            if (i != this.bits) {
                this.setBits(i);
            }

            this.palette.read(tag);
            int j = data.length * 64 / 4096;
            if (this.palette == this.globalPalette) {
                Palette<T> palette = new HashMapPalette<>(this.registry, i, this.dummyPaletteResize, this.reader, this.writer);
                palette.read(tag);
                BitStorage bitStorage = new BitStorage(i, 4096, data);

                for (int k = 0; k < 4096; k++) {
                    this.storage.set(k, this.globalPalette.idFor(palette.valueFor(bitStorage.get(k))));
                }
            } else if (j == this.bits) {
                System.arraycopy(data, 0, this.storage.getRaw(), 0, data.length);
            } else {
                BitStorage bitStorage2 = new BitStorage(j, 4096, data);

                for (int l = 0; l < 4096; l++) {
                    this.storage.set(l, bitStorage2.get(l));
                }
            }
        } finally {
            this.release();
        }
    }

    public void write(CompoundTag tag, String paletteName, String paletteDataName) {
        try {
            this.acquire();
            HashMapPalette<T> hashMapPalette = new HashMapPalette<>(this.registry, this.bits, this.dummyPaletteResize, this.reader, this.writer);
            T object = this.defaultValue;
            int i = hashMapPalette.idFor(this.defaultValue);
            int[] is = new int[4096];

            for (int j = 0; j < 4096; j++) {
                T object2 = this.get(j);
                if (object2 != object) {
                    object = object2;
                    i = hashMapPalette.idFor(object2);
                }

                is[j] = i;
            }

            ListTag listTag = new ListTag();
            hashMapPalette.write(listTag);
            tag.put(paletteName, listTag);
            int k = Math.max(4, Mth.ceillog2(listTag.size()));
            BitStorage bitStorage = new BitStorage(k, 4096);

            for (int l = 0; l < is.length; l++) {
                bitStorage.set(l, is[l]);
            }

            tag.putLongArray(paletteDataName, bitStorage.getRaw());
        } finally {
            this.release();
        }
    }

    public int getSerializedSize() {
        return 1 + this.palette.getSerializedSize() + FriendlyByteBuf.getVarIntSize(this.storage.getSize()) + this.storage.getRaw().length * 8;
    }

    public boolean maybeHas(Predicate<T> predicate) {
        return this.palette.maybeHas(predicate);
    }

    /**
     * Counts the number of instances of each state in the container.
     * The provided consumer is invoked for each state with the number of instances.
     */
    public void count(PalettedContainer.CountConsumer<T> countConsumer) {
        Int2IntMap int2IntMap = new Int2IntOpenHashMap();
        this.storage.getAll(count -> int2IntMap.put(count, int2IntMap.get(count) + 1));
        int2IntMap.int2IntEntrySet().forEach(entry -> countConsumer.accept(this.palette.valueFor(entry.getIntKey()), entry.getIntValue()));
    }

    @FunctionalInterface
    public interface CountConsumer<T> {
        void accept(T state, int count);
    }
}

