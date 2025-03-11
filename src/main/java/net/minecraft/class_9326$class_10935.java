package net.minecraft;

import net.minecraft.component.ComponentType;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;

@FunctionalInterface
interface class_9326$class_10935 {
    <T> PacketCodec<? super RegistryByteBuf, T> apply(ComponentType<T> componentType);
}

