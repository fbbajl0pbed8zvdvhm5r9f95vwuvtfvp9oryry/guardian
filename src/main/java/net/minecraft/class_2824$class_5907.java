package net.minecraft;

import java.util.function.Function;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;

enum class_2824$class_5907 {
    field_29171(packetByteBuf -> new class_2824$class_5909(packetByteBuf)),
    field_29172(packetByteBuf -> PlayerInteractEntityC2SPacket.method_34210()),
    field_29173(packetByteBuf -> new class_2824$class_5910(packetByteBuf));

    private final Function<PacketByteBuf, class_2824$class_5906> field_29174;

    class_2824$class_5907(Function<PacketByteBuf, class_2824$class_5906> function) {
        this.field_29174 = function;
    }
}

