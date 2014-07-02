package net.minecraft.server.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketFlow;
import net.minecraft.server.network.handler.LocalHandshakeNetworkHandler;

@Environment(EnvType.CLIENT)
class ConnectionListener__0161546 extends ChannelInitializer {
    ConnectionListener__0161546(ConnectionListener var1) {
        this.f_0028343 = var1;
    }

    @Override
    protected void initChannel(Channel var1) {
        Connection var2 = new Connection(PacketFlow.SERVERBOUND);
        var2.setListener(new LocalHandshakeNetworkHandler(ConnectionListener.m_0721339(this.f_0028343), var2));
        ConnectionListener.m_4470797(this.f_0028343).add(var2);
        var1.pipeline().addLast("packet_handler", var2);
    }
}

