package net.minecraft.world.level.chunk;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;

public interface Palette<T> {
    int idFor(T state);

    boolean maybeHas(Predicate<T> filter);

    @Nullable
    T valueFor(int id);

    void read(FriendlyByteBuf buffer);

    void write(FriendlyByteBuf buffer);

    int getSerializedSize();

    int getSize();

    void read(ListTag tag);
}

