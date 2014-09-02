package net.minecraft;

import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.network.packet.s2c.query.QueryPongS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;

enum class_4892 {
    class_4892(int var3) {
        this.register(NetworkSide.SERVERBOUND, QueryRequestC2SPacket.class);
        this.register(NetworkSide.CLIENTBOUND, QueryResponseS2CPacket.class);
        this.register(NetworkSide.SERVERBOUND, QueryPingC2SPacket.class);
        this.register(NetworkSide.CLIENTBOUND, QueryPongS2CPacket.class);
    }
}

