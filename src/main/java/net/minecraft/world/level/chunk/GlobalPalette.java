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

    public GlobalPalette(IdMapper<T> idMapper, T object) {
        this.registry = idMapper;
        this.defaultValue = object;
    }

    public int idFor(T object) {
        int i = this.registry.getId(object);
        return i == -1 ? 0 : i;
    }

    public boolean maybeHas(Predicate<T> predicate) {
        return true;
    }

    public T valueFor(int i) {
        T object = this.registry.byId(i);
        return object == null ? this.defaultValue : object;
    }

    @Environment(EnvType.CLIENT)
    public void read(FriendlyByteBuf friendlyByteBuf) {
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
    }

    public int getSerializedSize() {
        return FriendlyByteBuf.getVarIntSize(0);
    }

    public void read(ListTag listTag) {
    }
}

