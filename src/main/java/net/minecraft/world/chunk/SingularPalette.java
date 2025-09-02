package net.minecraft.world.chunk;

import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.encoding.VarInts;
import net.minecraft.util.collection.IndexedIterable;
import org.apache.commons.lang3.Validate;

/**
 * A palette that only holds a unique entry. Useful for void chunks or a
 * single biome.
 */
public class SingularPalette<T> implements Palette<T> {
    @Nullable
    private T entry;

    public SingularPalette(List<T> list) {
        if (list.size() > 0) {
            Validate.isTrue(list.size() <= 1, "Can't initialize SingleValuePalette with %d values.", list.size());
            this.entry = list.get(0);
        }
    }

    /**
     * Creates a singular palette. Used as method reference to create factory.
     * 
     * @param bitSize {@code 0}, as this palette has only 2<sup>0</sup>=1 entry
     */
    public static <A> Palette<A> create(int bitSize, List<A> list) {
        return new SingularPalette<>(list);
    }

    @Override
    public int index(T object, PaletteResizeListener<T> paletteResizeListener) {
        if (this.entry != null && this.entry != object) {
            return paletteResizeListener.onResize(1, object);
        }

        this.entry = object;
        return 0;
    }

    @Override
    public boolean hasAny(Predicate<T> predicate) {
        if (this.entry == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        } else {
            return predicate.test(this.entry);
        }
    }

    @Override
    public T get(int id) {
        if (this.entry != null && id == 0) {
            return this.entry;
        } else {
            throw new IllegalStateException("Missing Palette entry for id " + id + ".");
        }
    }

    @Override
    public void readPacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
        this.entry = indexedIterable.getOrThrow(buf.readVarInt());
    }

    @Override
    public void writePacket(PacketByteBuf buf, IndexedIterable<T> indexedIterable) {
        if (this.entry == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        }

        buf.writeVarInt(indexedIterable.getRawId(this.entry));
    }

    @Override
    public int getPacketSize(IndexedIterable<T> indexedIterable) {
        if (this.entry == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        } else {
            return VarInts.getSizeInBytes(indexedIterable.getRawId(this.entry));
        }
    }

    @Override
    public int getSize() {
        return 1;
    }

    @Override
    public Palette<T> copy() {
        if (this.entry == null) {
            throw new IllegalStateException("Use of an uninitialized palette");
        } else {
            return this;
        }
    }
}

