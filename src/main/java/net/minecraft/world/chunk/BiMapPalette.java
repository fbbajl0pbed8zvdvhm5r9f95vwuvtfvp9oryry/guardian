package net.minecraft.world.chunk;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encoding.VarInts;
import net.minecraft.util.collection.IndexedIterable;
import net.minecraft.util.collection.Int2ObjectBiMap;

/**
 * A palette backed by a bidirectional hash table.
 */
public class BiMapPalette<T> implements Palette<T> {
    private final Int2ObjectBiMap<T> map;
    private final int indexBits;

    public BiMapPalette(int i, List<T> list) {
        this(i);
        list.forEach(this.map::add);
    }

    public BiMapPalette(int i) {
        this(i, Int2ObjectBiMap.create(1 << i));
    }

    private BiMapPalette(int i, Int2ObjectBiMap<T> int2ObjectBiMap) {
        this.indexBits = i;
        this.map = int2ObjectBiMap;
    }

    public static <A> Palette<A> create(int bits, List<A> list) {
        return new BiMapPalette<>(bits, list);
    }

    @Override
    public int index(T object, PaletteResizeListener<T> paletteResizeListener) {
        int i = this.map.getRawId(object);
        if (i == -1) {
            i = this.map.add(object);
            if (i >= 1 << this.indexBits) {
                i = paletteResizeListener.onResize(this.indexBits + 1, object);
            }
        }

        return i;
    }

    @Override
    public boolean hasAny(Predicate<T> predicate) {
        for (int i = 0; i < this.getSize(); i++) {
            if (predicate.test(this.map.get(i))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public T get(int id) {
        T object = this.map.get(id);
        if (object == null) {
            throw new EntryMissingException(id);
        } else {
            return object;
        }
    }

    @Override
    public void readPacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
        this.map.clear();
        int i = buf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.map.add(indexedIterable.getOrThrow(buf.readVarInt()));
        }
    }

    @Override
    public void writePacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
        int i = this.getSize();
        buf.writeVarInt(i);

        for (int j = 0; j < i; j++) {
            buf.writeVarInt(indexedIterable.getRawId(this.map.get(j)));
        }
    }

    @Override
    public int getPacketSize(IndexedIterable<T> indexedIterable) {
        int i = VarInts.getSizeInBytes(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += VarInts.getSizeInBytes(indexedIterable.getRawId(this.map.get(j)));
        }

        return i;
    }

    public List<T> getElements() {
        ArrayList<T> arrayList = new ArrayList<>();
        this.map.iterator().forEachRemaining(arrayList::add);
        return arrayList;
    }

    @Override
    public int getSize() {
        return this.map.size();
    }

    @Override
    public Palette<T> copy() {
        return new BiMapPalette<>(this.indexBits, this.map.copy());
    }
}

