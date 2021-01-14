package net.minecraft.world.level.chunk;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;

public interface Palette<T> {
    int idFor(T state);

    boolean maybeHas(Predicate<T> filter);

    /**
     * Gets the block state by the palette id.
     */
    @Nullable
    T valueFor(int indexKey);

    @Environment(EnvType.CLIENT)
    void read(FriendlyByteBuf buf);

    void write(FriendlyByteBuf buf);

    int getSerializedSize();

    void read(ListTag nbt);
}

