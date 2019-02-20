package net.minecraft.entity.data;

import net.minecraft.network.PacketByteBuf;

public interface DataSerializer<T> {
    void write(PacketByteBuf packetByteBuf, T object);

    T read(PacketByteBuf packetByteBuf);

    default DataAttribute<T> createAttribute(int i) {
        return new DataAttribute<>(i, this);
    }

    T copy(T object);
}

