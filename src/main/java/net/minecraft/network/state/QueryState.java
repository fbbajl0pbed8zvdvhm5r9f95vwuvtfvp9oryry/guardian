package net.minecraft.network.state;

import net.minecraft.network.packet.c2s.query.QueryPingC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.network.packet.s2c.query.QueryPongS2CPacket;
import net.minecraft.network.packet.s2c.query.QueryResponseS2CPacket;

enum QueryState {
    QueryState(int var3) {
        this.registerClientToServer(0, QueryRequestC2SPacket.class);
        this.registerServerToClient(0, QueryResponseS2CPacket.class);
        this.registerClientToServer(1, QueryPingC2SPacket.class);
        this.registerServerToClient(1, QueryPongS2CPacket.class);
    }
}

