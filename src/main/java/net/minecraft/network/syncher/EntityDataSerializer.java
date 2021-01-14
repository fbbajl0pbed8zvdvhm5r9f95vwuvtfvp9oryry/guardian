package net.minecraft.network.syncher;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Handles encoding and decoding of data for {@link SynchedEntityData}.
 * Note that mods cannot add new serializers, because this is not a managed registry and the serializer ID is limited to 16.
 */
public interface EntityDataSerializer<T> {
    void write(FriendlyByteBuf buffer, T value);

    T read(FriendlyByteBuf buffer);

    default EntityDataAccessor<T> createAccessor(int id) {
        return new EntityDataAccessor<>(id, this);
    }

    T copy(T value);
}

