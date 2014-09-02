package net.minecraft;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.server.ServerNetworkIo;
import net.minecraft.server.network.IntegratedServerHandshakeNetworkHandler;

@Environment(EnvType.CLIENT)
class class_4948 extends ChannelInitializer {
    class_4948(ServerNetworkIo var1) {
        this.field_11770 = var1;
    }

    @Override
    protected void initChannel(Channel var1) {
        ClientConnection var2 = new ClientConnection(NetworkSide.SERVERBOUND);
        var2.setPacketListener(new IntegratedServerHandshakeNetworkHandler(ServerNetworkIo.method_8146(this.field_11770), var2));
        ServerNetworkIo.method_8144(this.field_11770).add(var2);
        var1.pipeline().addLast("packet_handler", var2);
    }
}

