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

public class LinearPalette<T> implements Palette<T> {
    private final IdMapper<T> registry;
    private final T[] values;
    private final PaletteResize<T> resizeHandler;
    private final Function<CompoundTag, T> reader;
    private final int bits;
    private int size;

    public LinearPalette(IdMapper<T> registry, int bits, PaletteResize<T> resizeHandler, Function<CompoundTag, T> reader) {
        this.registry = registry;
        this.values = (T[])(new Object[1 << bits]);
        this.bits = bits;
        this.resizeHandler = resizeHandler;
        this.reader = reader;
    }

    @Override
    public int idFor(T state) {
        for (int i = 0; i < this.size; i++) {
            if (this.values[i] == state) {
                return i;
            }
        }

        int j = this.size;
        if (j < this.values.length) {
            this.values[j] = state;
            this.size++;
            return j;
        } else {
            return this.resizeHandler.onResize(this.bits + 1, state);
        }
    }

    @Override
    public boolean maybeHas(Predicate<T> filter) {
        for (int i = 0; i < this.size; i++) {
            if (filter.test(this.values[i])) {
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
        return indexKey >= 0 && indexKey < this.size ? this.values[indexKey] : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(FriendlyByteBuf buf) {
        this.size = buf.readVarInt();

        for (int i = 0; i < this.size; i++) {
            this.values[i] = this.registry.byId(buf.readVarInt());
        }
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.size);

        for (int i = 0; i < this.size; i++) {
            buf.writeVarInt(this.registry.getId(this.values[i]));
        }
    }

    @Override
    public int getSerializedSize() {
        int i = FriendlyByteBuf.getVarIntSize(this.getSize());

        for (int j = 0; j < this.getSize(); j++) {
            i += FriendlyByteBuf.getVarIntSize(this.registry.getId(this.values[j]));
        }

        return i;
    }

    public int getSize() {
        return this.size;
    }

    @Override
    public void read(ListTag nbt) {
        for (int i = 0; i < nbt.size(); i++) {
            this.values[i] = this.reader.apply(nbt.getCompound(i));
        }

        this.size = nbt.size();
    }
}

