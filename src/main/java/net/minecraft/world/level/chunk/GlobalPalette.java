package net.minecraft.world.level.chunk;

import java.util.function.Predicate;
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

    @Override
    public T valueFor(int id) {
        T object = this.registry.byId(id);
        return object == null ? this.defaultValue : object;
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
    }

    @Override
    public int getSerializedSize() {
        return FriendlyByteBuf.getVarIntSize(0);
    }

    @Override
    public int getSize() {
        return this.registry.size();
    }

    @Override
    public void read(ListTag tag) {
    }
}

