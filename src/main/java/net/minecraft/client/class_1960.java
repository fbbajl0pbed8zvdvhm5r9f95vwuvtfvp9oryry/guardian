package net.minecraft.client;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;

@Environment(EnvType.CLIENT)
final class class_1960 extends ChannelInitializer {
    class_1960(ClientConnection var1) {
        this.field_8442 = var1;
    }

    @Override
    protected void initChannel(Channel var1) {
        var1.pipeline().addLast("packet_handler", this.field_8442);
    }
}

