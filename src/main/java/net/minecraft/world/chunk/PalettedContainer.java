package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;

public class PalettedContainer<T> implements PaletteResizer<T> {
    private final Palette<T> globalPalette;
    private final PaletteResizer<T> dummyPaletteResize = (i, objectx) -> 0;
    private final Id2ObjectBiMap<T> registry;
    private final Function<NbtCompound, T> reader;
    private final Function<T, NbtCompound> writer;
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
            crashReportCategory.add("Thread dumps", string);
            throw new CrashException(crashReport);
        }

        this.lock.lock();
    }

    public void release() {
        this.lock.unlock();
    }

    public PalettedContainer(
        Palette<T> palette, Id2ObjectBiMap<T> id2ObjectBiMap, Function<NbtCompound, T> function, Function<T, NbtCompound> function2, T object
    ) {
        this.globalPalette = palette;
        this.registry = id2ObjectBiMap;
        this.reader = function;
        this.writer = function2;
        this.defaultValue = object;
        this.setBits(4);
    }

    private static int getIndex(int i, int j, int k) {
        return j << 8 | k << 4 | i;
    }

    private void setBits(int i) {
        if (i != this.bits) {
            this.bits = i;
            if (this.bits <= 4) {
                this.bits = 4;
                this.palette = new LinearPalette<>(this.registry, this.bits, this, this.reader);
            } else if (this.bits < 9) {
                this.palette = new HashMapPalette<>(this.registry, this.bits, this, this.reader, this.writer);
            } else {
                this.palette = this.globalPalette;
                this.bits = MathHelper.log2DeBruijn(this.registry.size());
            }

            this.palette.idFor(this.defaultValue);
            this.storage = new BitStorage(this.bits, 4096);
        }
    }

    @Override
    public int resize(int i, T object) {
        this.acquire();
        BitStorage bitStorage = this.storage;
        Palette<T> palette = this.palette;
        this.setBits(i);

        for (int j = 0; j < bitStorage.getSize(); j++) {
            T object2 = palette.valueFor(bitStorage.get(j));
            if (object2 != null) {
                this.set(j, object2);
            }
        }

        int k = this.palette.idFor(object);
        this.release();
        return k;
    }

    public T set(int i, int j, int k, T object) {
        this.acquire();
        T object2 = this.m_87338198(getIndex(i, j, k), object);
        this.release();
        return object2;
    }

    public T m_12824698(int i, int j, int k, T object) {
        return this.m_87338198(getIndex(i, j, k), object);
    }

    protected T m_87338198(int i, T object) {
        int j = this.palette.idFor(object);
        int k = this.storage.m_00047664(i, j);
        T object2 = this.palette.valueFor(k);
        return object2 == null ? this.defaultValue : object2;
    }

    protected void set(int i, T object) {
        int j = this.palette.idFor(object);
        this.storage.set(i, j);
    }

    public T get(int i, int j, int k) {
        return this.get(getIndex(i, j, k));
    }

    protected T get(int i) {
        T object = this.palette.valueFor(this.storage.get(i));
        return object == null ? this.defaultValue : object;
    }

    @Environment(EnvType.CLIENT)
    public void read(PacketByteBuf packetByteBuf) {
        this.acquire();
        int i = packetByteBuf.readByte();
        if (this.bits != i) {
            this.setBits(i);
        }

        this.palette.read(packetByteBuf);
        packetByteBuf.readLongArray(this.storage.getRaw());
        this.release();
    }

    public void write(PacketByteBuf packetByteBuf) {
        this.acquire();
        packetByteBuf.writeByte(this.bits);
        this.palette.write(packetByteBuf);
        packetByteBuf.writeLongArray(this.storage.getRaw());
        this.release();
    }

    public void read(NbtList nbtList, long[] ls) {
        this.acquire();
        int i = Math.max(4, MathHelper.log2DeBruijn(nbtList.size()));
        if (i != this.bits) {
            this.setBits(i);
        }

        this.palette.read(nbtList);
        int j = ls.length * 64 / 4096;
        if (this.palette == this.globalPalette) {
            Palette<T> palette = new HashMapPalette<>(this.registry, i, this.dummyPaletteResize, this.reader, this.writer);
            palette.read(nbtList);
            BitStorage bitStorage = new BitStorage(i, 4096, ls);

            for (int k = 0; k < 4096; k++) {
                this.storage.set(k, this.globalPalette.idFor(palette.valueFor(bitStorage.get(k))));
            }
        } else if (j == this.bits) {
            System.arraycopy(ls, 0, this.storage.getRaw(), 0, ls.length);
        } else {
            BitStorage bitStorage2 = new BitStorage(j, 4096, ls);

            for (int l = 0; l < 4096; l++) {
                this.storage.set(l, bitStorage2.get(l));
            }
        }

        this.release();
    }

    public void write(NbtCompound nbtCompound, String string, String string2) {
        this.acquire();
        HashMapPalette<T> hashMapPalette = new HashMapPalette<>(this.registry, this.bits, this.dummyPaletteResize, this.reader, this.writer);
        hashMapPalette.idFor(this.defaultValue);
        int[] is = new int[4096];

        for (int i = 0; i < 4096; i++) {
            is[i] = hashMapPalette.idFor(this.get(i));
        }

        NbtList nbtList = new NbtList();
        hashMapPalette.write(nbtList);
        nbtCompound.put(string, nbtList);
        int j = Math.max(4, MathHelper.log2DeBruijn(nbtList.size()));
        BitStorage bitStorage = new BitStorage(j, 4096);

        for (int k = 0; k < is.length; k++) {
            bitStorage.set(k, is[k]);
        }

        nbtCompound.putLongArray(string2, bitStorage.getRaw());
        this.release();
    }

    public int getSerializedSize() {
        return 1 + this.palette.getSerializedSize() + PacketByteBuf.getVarIntSizeBytes(this.storage.getSize()) + this.storage.getRaw().length * 8;
    }

    public boolean m_01645882(T object) {
        return this.palette.m_45603063(object);
    }

    public void m_08247258(PalettedContainer.C_22624582<T> c_22624582) {
        Int2IntMap int2IntMap = new Int2IntOpenHashMap();
        this.storage.m_63716671(i -> int2IntMap.put(i, int2IntMap.get(i) + 1));
        int2IntMap.int2IntEntrySet().forEach(entry -> c_22624582.m_18979584(this.palette.valueFor(entry.getIntKey()), entry.getIntValue()));
    }

    @FunctionalInterface
    public interface C_22624582<T> {
        void m_18979584(T object, int i);
    }
}

