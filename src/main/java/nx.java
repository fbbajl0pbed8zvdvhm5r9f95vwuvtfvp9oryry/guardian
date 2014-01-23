import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class nx extends ChannelInitializer {
    nx(nv var1) {
        this.a = var1;
    }

    @Override
    protected void initChannel(Channel var1) {
        fa var2 = new fa(false);
        var2.a(new nt(nv.b(this.a), var2));
        nv.a(this.a).add(var2);
        var1.pipeline().addLast("packet_handler", var2);
    }
}

