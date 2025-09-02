package net.minecraft.world.chunk;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encoding.VarInts;
import net.minecraft.util.collection.IndexedIterable;
import org.apache.commons.lang3.Validate;

/**
 * A palette that stores the possible entries in an array and maps them
 * to their indices in the array.
 */
public class ArrayPalette<T> implements Palette<T> {
    private final T[] array;
    private final int indexBits;
    private int size;

    private ArrayPalette(int i, List<T> list) {
        this.array = (T[])(new Object[1 << i]);
        this.indexBits = i;
        Validate.isTrue(list.size() <= this.array.length, "Can't initialize LinearPalette of size %d with %d entries", this.array.length, list.size());

        for (int j = 0; j < list.size(); j++) {
            this.array[j] = list.get(j);
        }

        this.size = list.size();
    }

    private ArrayPalette(T[] objects, int i, int j) {
        this.array = objects;
        this.indexBits = i;
        this.size = j;
    }

    public static <A> Palette<A> create(int bits, List<A> list) {
        return new ArrayPalette<>(bits, list);
    }

    @Override
    public int index(T object, PaletteResizeListener<T> paletteResizeListener) {
        for (int i = 0; i < this.size; i++) {
            if (this.array[i] == object) {
                return i;
            }
        }

        int j = this.size;
        if (j < this.array.length) {
            this.array[j] = object;
            this.size++;
            return j;
        } else {
            return paletteResizeListener.onResize(this.indexBits + 1, object);
        }
    }

    @Override
    public boolean hasAny(Predicate<T> predicate) {
        for (int i = 0; i < this.size; i++) {
            if (predicate.test(this.array[i])) {
                return true;
            }
        }

        return false;
    }

    @Override
    public T get(int id) {
        if (id >= 0 && id < this.size) {
            return this.array[id];
        } else {
            throw new EntryMissingException(id);
        }
    }

    @Override
    public void readPacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
        this.size = buf.readVarInt();

        for (int i = 0; i < this.size; i++) {
            this.array[i] = indexedIterable.getOrThrow(buf.readVarInt());
        }
    }

    @Override
    public void writePacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
        buf.writeVarInt(this.size);

        for (int i = 0; i < this.size; i++) {
            buf.writeVarInt(indexedIterable.getRawId(this.array[i]));
        }
    }

    @Override
    public int getPacketSize(IndexedIterable<T> indexedIterable) {
        int i = VarInts.getSizeInBytes(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += VarInts.getSizeInBytes(indexedIterable.getRawId(this.array[j]));
        }

        return i;
    }

    @Override
    public int getSize() {
        return this.size;
    }

    @Override
    public Palette<T> copy() {
        return new ArrayPalette<>((T[])((Object[])this.array.clone()), this.indexBits, this.size);
    }
}

