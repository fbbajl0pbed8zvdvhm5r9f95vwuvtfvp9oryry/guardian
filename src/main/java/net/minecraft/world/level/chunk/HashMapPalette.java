package net.minecraft.world.level.chunk;

import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.IdMapper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;

public class HashMapPalette<T> implements Palette<T> {
    private final IdMapper<T> registry;
    private final CrudeIncrementalIntIdentityHashBiMap<T> values;
    private final PaletteResize<T> resizeHandler;
    private final Function<CompoundTag, T> reader;
    private final Function<T, CompoundTag> writer;
    private final int bits;

    public HashMapPalette(IdMapper<T> registry, int size, PaletteResize<T> resizeHandler, Function<CompoundTag, T> reader, Function<T, CompoundTag> writer) {
        this.registry = registry;
        this.bits = size;
        this.resizeHandler = resizeHandler;
        this.reader = reader;
        this.writer = writer;
        this.values = new CrudeIncrementalIntIdentityHashBiMap<>(1 << size);
    }

    @Override
    public int idFor(T state) {
        int i = this.values.getId(state);
        if (i == -1) {
            i = this.values.add(state);
            if (i >= 1 << this.bits) {
                i = this.resizeHandler.onResize(this.bits + 1, state);
            }
        }

        return i;
    }

    @Override
    public boolean maybeHas(Predicate<T> filter) {
        for (int i = 0; i < this.getSize(); i++) {
            if (filter.test(this.values.byId(i))) {
                return true;
            }
        }

        return false;
    }

    @Nullable
    @Override
    public T valueFor(int id) {
        return this.values.byId(id);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        this.values.clear();
        int i = buffer.readVarInt();

        for (int j = 0; j < i; j++) {
            this.values.add(this.registry.byId(buffer.readVarInt()));
        }
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        int i = this.getSize();
        buffer.writeVarInt(i);

        for (int j = 0; j < i; j++) {
            buffer.writeVarInt(this.registry.getId(this.values.byId(j)));
        }
    }

    @Override
    public int getSerializedSize() {
        int i = FriendlyByteBuf.getVarIntSize(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += FriendlyByteBuf.getVarIntSize(this.registry.getId(this.values.byId(j)));
        }

        return i;
    }

    @Override
    public int getSize() {
        return this.values.size();
    }

    @Override
    public void read(ListTag tag) {
        this.values.clear();

        for (int i = 0; i < tag.size(); i++) {
            this.values.add(this.reader.apply(tag.getCompound(i)));
        }
    }

    public void write(ListTag tag) {
        for (int i = 0; i < this.getSize(); i++) {
            tag.add(this.writer.apply(this.values.byId(i)));
        }
    }
}

