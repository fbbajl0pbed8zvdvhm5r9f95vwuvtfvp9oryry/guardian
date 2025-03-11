package net.minecraft;

import net.minecraft.network.codec.PacketCodec;

@FunctionalInterface
public interface class_10945<B, V, C> {
    PacketCodec<? super B, V> apply(PacketCodec<? super B, V> packetCodec, C object);
}

