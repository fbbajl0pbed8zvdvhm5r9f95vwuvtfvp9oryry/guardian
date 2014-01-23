import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bnh extends ChannelInitializer {
    bnh(bnf var1, bnc var2, bnd var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    @Override
    protected void initChannel(Channel var1) {
        try {
            var1.config().setOption(ChannelOption.IP_TOS, 24);
        } catch (ChannelException var4) {
        }

        try {
            var1.config().setOption(ChannelOption.TCP_NODELAY, false);
        } catch (ChannelException var3) {
        }

        var1.pipeline().addLast(new bni(this));
    }
}

