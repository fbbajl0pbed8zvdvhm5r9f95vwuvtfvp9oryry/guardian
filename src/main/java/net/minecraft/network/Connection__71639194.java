package net.minecraft.network;

import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class Connection__71639194 extends ChannelInitializer {
    Connection__71639194(Connection var1) {
        this.f_74531867 = var1;
    }

    @Override
    protected void initChannel(Channel var1) {
        var1.pipeline().addLast("packet_handler", this.f_74531867);
    }
}

