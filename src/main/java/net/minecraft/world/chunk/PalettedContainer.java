package net.minecraft.world.chunk;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Semaphore;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.class_2841$class_6560;
import net.minecraft.class_2841$class_6561;
import net.minecraft.class_2841$class_6562;
import net.minecraft.class_2841$class_6563;
import net.minecraft.class_6490;
import net.minecraft.class_6502;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.collection.PackedIntegerArray;
import net.minecraft.util.thread.AtomicStack;
import net.minecraft.util.thread.LockHelper;

public class PalettedContainer<T> implements PaletteResizeListener<T> {
    private static final int field_34557 = 0;
    private final PaletteResizeListener<T> field_34558 = (newSize, added) -> 0;
    private final IndexedIterable<T> field_34559;
    private volatile class_2841$class_6561<T> field_34560;
    private final class_2841$class_6563 field_34561;
    private final Semaphore field_34562 = new Semaphore(1);
    @Nullable
    private final AtomicStack<Pair<Thread, StackTraceElement[]>> field_34563 = null;

    public void lock() {
        if (this.field_34563 != null) {
            Thread thread = Thread.currentThread();
            this.field_34563.push(Pair.of(thread, thread.getStackTrace()));
        }

        LockHelper.checkLock(this.field_34562, this.field_34563, "PalettedContainer");
    }

    public void unlock() {
        this.field_34562.release();
    }

    public static <T> Codec<PalettedContainer<T>> method_38298(IndexedIterable<T> indexedIterable, Codec<T> codec, class_2841$class_6563 lvt2) {
        return RecordCodecBuilder.<class_2841$class_6562>create(
                instance -> instance.group(
                        codec.listOf().fieldOf("palette").forGetter(class_2841$class_6562::comp_75),
                        Codec.LONG_STREAM.optionalFieldOf("data").forGetter(class_2841$class_6562::comp_76)
                    )
                    .apply(instance, class_2841$class_6562::new)
            )
            .comapFlatMap(
                record -> read(indexedIterable, lvt2, (class_2841$class_6562<T>)record), palettedContainer -> palettedContainer.write(indexedIterable, lvt2)
            );
    }

    public PalettedContainer(IndexedIterable<T> indexedIterable, class_2841$class_6563 lvt2, class_2841$class_6560<T> record, class_6490 lvt4, List<T> list) {
        this.field_34559 = indexedIterable;
        this.field_34561 = lvt2;
        Palette<T> palette = record.comp_72().create(record.comp_73(), indexedIterable, this);
        list.forEach(palette::getIndex);
        this.field_34560 = new class_2841$class_6561<>(record, lvt4, palette);
    }

    public PalettedContainer(IndexedIterable<T> indexedIterable, T object, class_2841$class_6563 lvt3) {
        this.field_34561 = lvt3;
        this.field_34559 = indexedIterable;
        this.field_34560 = this.method_38297(null, 0);
        this.field_34560.field_34565.getIndex(object);
    }

    private class_2841$class_6561<T> method_38297(@Nullable class_2841$class_6561<T> record, int i) {
        class_2841$class_6560<T> record2 = this.field_34561.method_38314(this.field_34559, i);
        return record != null && record2.equals(record.comp_74())
            ? record
            : record2.method_38305(this.field_34559, this, this.field_34561.method_38312(), null);
    }

    @Override
    public int onResize(int newSize, T objectAdded) {
        class_2841$class_6561<T> record = this.field_34560;
        class_2841$class_6561<T> record2 = this.method_38297(record, newSize);
        record2.method_38308(record.field_34565, record.field_34564);
        this.field_34560 = record2;
        return record2.field_34565.getIndex(objectAdded);
    }

    public T setSync(int x, int y, int z, T value) {
        this.lock();

        try {
            return this.setAndGetOldValue(this.field_34561.method_38313(x, y, z), value);
        } finally {
            this.unlock();
        }
    }

    public T set(int x, int y, int z, T value) {
        return this.setAndGetOldValue(this.field_34561.method_38313(x, y, z), value);
    }

    private T setAndGetOldValue(int index, T value) {
        int i = this.field_34560.field_34565.getIndex(value);
        int j = this.field_34560.field_34564.setAndGetOldValue(index, i);
        return this.field_34560.field_34565.getByIndex(j);
    }

    public void method_35321(int i, int j, int k, T object) {
        this.lock();

        try {
            this.set(this.field_34561.method_38313(i, j, k), object);
        } finally {
            this.unlock();
        }
    }

    private void set(int index, T object) {
        this.field_34560.method_38307(index, object);
    }

    public T get(int x, int y, int z) {
        return this.get(this.field_34561.method_38313(x, y, z));
    }

    protected T get(int index) {
        class_2841$class_6561<T> record = this.field_34560;
        return record.field_34565.getByIndex(record.field_34564.get(index));
    }

    public void fromPacket(PacketByteBuf buf) {
        this.lock();

        try {
            int i = buf.readByte();
            class_2841$class_6561<T> record = this.method_38297(this.field_34560, i);
            record.field_34565.fromPacket(buf);
            buf.readLongArray(record.field_34564.getStorage());
            this.field_34560 = record;
        } finally {
            this.unlock();
        }
    }

    public void toPacket(PacketByteBuf packetByteBuf) {
        this.lock();

        try {
            this.field_34560.method_38309(packetByteBuf);
        } finally {
            this.unlock();
        }
    }

    private static <T> DataResult<PalettedContainer<T>> read(IndexedIterable<T> indexedIterable, class_2841$class_6563 lvt1, class_2841$class_6562<T> record) {
        List<T> list = record.comp_75();
        int i = lvt1.method_38312();
        int j = lvt1.method_38315(indexedIterable, list.size());
        class_2841$class_6560<T> record2 = lvt1.method_38314(indexedIterable, j);
        class_6490 lvt7;
        if (j == 0) {
            lvt7 = new class_6502(i);
        } else {
            Optional<LongStream> optional = record.comp_76();
            if (optional.isEmpty()) {
                return DataResult.error("Missing values for non-zero storage");
            }

            long[] ls = optional.get().toArray();
            if (record2.comp_72() == class_2841$class_6563.field_34571) {
                Palette<T> palette = new BiMapPalette<>(indexedIterable, j, (ix, object) -> 0, list);
                PackedIntegerArray packedIntegerArray = new PackedIntegerArray(j, lvt1.method_38312(), ls);
                IntStream intStream = IntStream.range(0, packedIntegerArray.getSize())
                    .map(ix -> indexedIterable.getRawId(palette.getByIndex(packedIntegerArray.method_15211(ix))));
                lvt7 = new PackedIntegerArray(record2.comp_73(), i, intStream);
            } else {
                lvt7 = new PackedIntegerArray(record2.comp_73(), i, ls);
            }
        }

        return DataResult.success(new PalettedContainer<>(indexedIterable, lvt1, record2, lvt7, list));
    }

    private class_2841$class_6562<T> write(IndexedIterable<T> indexedIterable, class_2841$class_6563 lvt2) {
        this.lock();

        try {
            BiMapPalette<T> biMapPalette = new BiMapPalette<>(indexedIterable, this.field_34560.field_34564.getElementBits(), this.field_34558);
            T object = null;
            int i = -1;
            int j = lvt2.method_38312();
            int[] is = new int[j];

            for (int k = 0; k < j; k++) {
                T object2 = this.get(k);
                if (object2 != object) {
                    object = object2;
                    i = biMapPalette.getIndex(object2);
                }

                is[k] = i;
            }

            int l = lvt2.method_38315(indexedIterable, biMapPalette.getIndexBits());
            Optional<LongStream> optional;
            if (l != 0) {
                class_6490 lvt10 = new PackedIntegerArray(l, j);

                for (int m = 0; m < is.length; m++) {
                    lvt10.set(m, is[m]);
                }

                long[] ls = lvt10.getStorage();
                optional = Optional.of(Arrays.stream(ls));
            } else {
                optional = Optional.empty();
            }

            return new class_2841$class_6562<>(biMapPalette.method_38288(), optional);
        } finally {
            this.unlock();
        }
    }

    public int getPacketSize() {
        return this.field_34560.method_38306();
    }

    public boolean hasAny(Predicate<T> predicate) {
        return this.field_34560.field_34565.accepts(predicate);
    }

    public void count(PalettedContainer.CountConsumer<T> consumer) {
        Int2IntMap int2IntMap = new Int2IntOpenHashMap();
        this.field_34560.field_34564.forEach(i -> int2IntMap.put(i, int2IntMap.get(i) + 1));
        int2IntMap.int2IntEntrySet().forEach(entry -> consumer.accept(this.field_34560.field_34565.getByIndex(entry.getIntKey()), entry.getIntValue()));
    }

    @FunctionalInterface
    public interface CountConsumer<T> {
        void accept(T object, int count);
    }
}

