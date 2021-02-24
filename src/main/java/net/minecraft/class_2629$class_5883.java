package net.minecraft;

import java.util.function.Function;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.BossBarS2CPacket;

enum class_2629$class_5883 {
    field_29107(packetByteBuf -> new class_2629$class_5880(packetByteBuf)),
    field_29108(packetByteBuf -> BossBarS2CPacket.method_34093()),
    field_29109(packetByteBuf -> new class_2629$class_5885(packetByteBuf)),
    field_29110(packetByteBuf -> new class_2629$class_5884(packetByteBuf)),
    field_29111(packetByteBuf -> new class_2629$class_5887(packetByteBuf)),
    field_29112(packetByteBuf -> new class_2629$class_5886(packetByteBuf));

    private final Function<PacketByteBuf, class_2629$class_5882> field_29113;

    class_2629$class_5883(Function<PacketByteBuf, class_2629$class_5882> function) {
        this.field_29113 = function;
    }
}

