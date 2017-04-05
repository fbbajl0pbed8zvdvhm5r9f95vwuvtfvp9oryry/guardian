package net.minecraft.entity.data;

import net.minecraft.network.PacketByteBuf;

public interface DataSerializer<T> {
    void write(PacketByteBuf packetByteBuf, T object);

    T read(PacketByteBuf packetByteBuf);

    DataAttribute<T> createAttribute(int i);

    T copy(T object);
}

