import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;

class nw extends ChannelInitializer {
    nw(nv var1) {
        this.a = var1;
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

        var1.pipeline()
            .addLast("timeout", new ReadTimeoutHandler(30))
            .addLast("legacy_query", new ns(this.a))
            .addLast("splitter", new fo())
            .addLast("decoder", new fl())
            .addLast("prepender", new fp())
            .addLast("encoder", new fm());
        fa var2 = new fa(false);
        nv.a(this.a).add(var2);
        var1.pipeline().addLast("packet_handler", var2);
        var2.a(new oe(nv.b(this.a), var2));
    }
}

