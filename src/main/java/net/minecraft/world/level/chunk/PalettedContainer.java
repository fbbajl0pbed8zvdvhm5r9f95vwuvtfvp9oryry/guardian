package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.IdMapper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Mth;

public class PalettedContainer<T> implements PaletteResize<T> {
    private final Palette<T> globalPalette;
    private final PaletteResize<T> dummyPaletteResize = (i, object) -> 0;
    private final IdMapper<T> registry;
    private final Function<CompoundTag, T> reader;
    private final Function<T, CompoundTag> writer;
    private final T defaultValue;
    protected BitStorage storage;
    private Palette<T> palette;
    private int bits;
    private final ReentrantLock lock = new ReentrantLock();

    public void acquire() {
        if (this.lock.isLocked() && !this.lock.isHeldByCurrentThread()) {
            String string = Thread.getAllStackTraces()
                .keySet()
                .stream()
                .filter(Objects::nonNull)
                .map(
                    thread -> thread.getName()
                        + ": \n\tat "
                        + Arrays.stream(thread.getStackTrace()).map(Object::toString).collect(Collectors.joining("\n\tat "))
                )
                .collect(Collectors.joining("\n"));
            CrashReport crashReport = new CrashReport("Writing into PalettedContainer from multiple threads", new IllegalStateException());
            CrashReportCategory crashReportCategory = crashReport.addCategory("Thread dumps");
            crashReportCategory.setDetail("Thread dumps", string);
            throw new ReportedException(crashReport);
        }

        this.lock.lock();
    }

    public void release() {
        this.lock.unlock();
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

    @Override
    public int onResize(int bits, T object) {
        this.acquire();
        BitStorage bitStorage = this.storage;
        Palette<T> palette = this.palette;
        this.setBits(bits);

        for (int i = 0; i < bitStorage.getSize(); i++) {
            T object2 = palette.valueFor(bitStorage.get(i));
            if (object2 != null) {
                this.set(i, object2);
            }
        }

        int j = this.palette.idFor(object);
        this.release();
        return j;
    }

    public T getAndSet(int x, int y, int z, T state) {
        this.acquire();
        T object = this.getAndSet(getIndex(x, y, z), state);
        this.release();
        return object;
    }

    public T getAndSetUnchecked(int x, int y, int z, T state) {
        return this.getAndSet(getIndex(x, y, z), state);
    }

    protected T getAndSet(int index, T state) {
        int i = this.palette.idFor(state);
        int j = this.storage.getAndSet(index, i);
        T object = this.palette.valueFor(j);
        return object == null ? this.defaultValue : object;
    }

    protected void set(int index, T state) {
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

    @Environment(EnvType.CLIENT)
    public void read(FriendlyByteBuf buf) {
        this.acquire();
        int i = buf.readByte();
        if (this.bits != i) {
            this.setBits(i);
        }

        this.palette.read(buf);
        buf.readLongArray(this.storage.getRaw());
        this.release();
    }

    public void write(FriendlyByteBuf buf) {
        this.acquire();
        buf.writeByte(this.bits);
        this.palette.write(buf);
        buf.writeLongArray(this.storage.getRaw());
        this.release();
    }

    public void read(ListTag paletteNbt, long[] data) {
        this.acquire();
        int i = Math.max(4, Mth.ceillog2(paletteNbt.size()));
        if (i != this.bits) {
            this.setBits(i);
        }

        this.palette.read(paletteNbt);
        int j = data.length * 64 / 4096;
        if (this.palette == this.globalPalette) {
            Palette<T> palette = new HashMapPalette<>(this.registry, i, this.dummyPaletteResize, this.reader, this.writer);
            palette.read(paletteNbt);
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

        this.release();
    }

    public void write(CompoundTag compound, String paletteName, String paletteDataName) {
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
        compound.put(paletteName, listTag);
        int k = Math.max(4, Mth.ceillog2(listTag.size()));
        BitStorage bitStorage = new BitStorage(k, 4096);

        for (int l = 0; l < is.length; l++) {
            bitStorage.set(l, is[l]);
        }

        compound.putLongArray(paletteDataName, bitStorage.getRaw());
        this.release();
    }

    public int getSerializedSize() {
        return 1 + this.palette.getSerializedSize() + FriendlyByteBuf.getVarIntSize(this.storage.getSize()) + this.storage.getRaw().length * 8;
    }

    public boolean maybeHas(Predicate<T> predicate) {
        return this.palette.maybeHas(predicate);
    }

    public void count(PalettedContainer.CountConsumer<T> countConsumer) {
        Int2IntMap int2IntMap = new Int2IntOpenHashMap();
        this.storage.getAll(i -> int2IntMap.put(i, int2IntMap.get(i) + 1));
        int2IntMap.int2IntEntrySet().forEach(entry -> countConsumer.accept(this.palette.valueFor(entry.getIntKey()), entry.getIntValue()));
    }

    @FunctionalInterface
    public interface CountConsumer<T> {
        void accept(T object, int i);
    }
}

