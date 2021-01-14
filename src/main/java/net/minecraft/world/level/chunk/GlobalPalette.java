package net.minecraft.world.level.chunk;

import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.IdMapper;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;

public class GlobalPalette<T> implements Palette<T> {
    private final IdMapper<T> registry;
    private final T defaultValue;

    public GlobalPalette(IdMapper<T> registry, T defaultValue) {
        this.registry = registry;
        this.defaultValue = defaultValue;
    }

    @Override
    public int idFor(T state) {
        int i = this.registry.getId(state);
        return i == -1 ? 0 : i;
    }

    @Override
    public boolean maybeHas(Predicate<T> filter) {
        return true;
    }

    /**
     * Gets the block state by the palette id.
     */
    @Override
    public T valueFor(int indexKey) {
        T object = this.registry.byId(indexKey);
        return object == null ? this.defaultValue : object;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void read(FriendlyByteBuf buf) {
    }

    @Override
    public void write(FriendlyByteBuf buf) {
    }

    @Override
    public int getSerializedSize() {
        return FriendlyByteBuf.getVarIntSize(0);
    }

    @Override
    public void read(ListTag nbt) {
    }
}

