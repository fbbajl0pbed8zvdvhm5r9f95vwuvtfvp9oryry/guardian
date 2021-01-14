package net.minecraft.world.level.chunk;

import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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

    /**
     * Gets the block state by the palette id.
     */
    @Nullable
    @Override
    public T valueFor(int indexKey) {
        return this.values.byId(indexKey);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(FriendlyByteBuf buf) {
        this.values.clear();
        int i = buf.readVarInt();

        for (int j = 0; j < i; j++) {
            this.values.add(this.registry.byId(buf.readVarInt()));
        }
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        int i = this.getSize();
        buf.writeVarInt(i);

        for (int j = 0; j < i; j++) {
            buf.writeVarInt(this.registry.getId(this.values.byId(j)));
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

    public int getSize() {
        return this.values.size();
    }

    @Override
    public void read(ListTag nbt) {
        this.values.clear();

        for (int i = 0; i < nbt.size(); i++) {
            this.values.add(this.reader.apply(nbt.getCompound(i)));
        }
    }

    public void write(ListTag paletteList) {
        for (int i = 0; i < this.getSize(); i++) {
            paletteList.add(this.writer.apply(this.values.byId(i)));
        }
    }
}

