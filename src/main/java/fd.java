import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class fd extends ChannelInitializer {
    fd(fa var1) {
        this.a = var1;
    }

    @Override
    protected void initChannel(Channel var1) {
        var1.pipeline().addLast("packet_handler", this.a);
    }
}

