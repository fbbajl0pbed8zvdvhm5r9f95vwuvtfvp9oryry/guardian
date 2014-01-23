import com.google.common.collect.BiMap;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Queue;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class fa extends SimpleChannelInboundHandler {
    private static final Logger g = LogManager.getLogger();
    public static final Marker a = MarkerManager.getMarker("NETWORK");
    public static final Marker b = MarkerManager.getMarker("NETWORK_PACKETS", a);
    public static final AttributeKey c = new AttributeKey("protocol");
    public static final AttributeKey d = new AttributeKey("receivable_packets");
    public static final AttributeKey e = new AttributeKey("sendable_packets");
    public static final NioEventLoopGroup f = new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build());
    private final boolean h;
    private final Queue i = Queues.newConcurrentLinkedQueue();
    private final Queue j = Queues.newConcurrentLinkedQueue();
    private Channel k;
    private SocketAddress l;
    private fn m;
    private ff n;
    private fv o;

    public fa(boolean var1) {
        this.h = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        this.k = var1.channel();
        this.l = this.k.remoteAddress();
        this.a(ff.a);
    }

    public void a(ff var1) {
        this.n = this.k.<ff>attr(c).getAndSet(var1);
        this.k.<BiMap>attr(d).set(var1.a(this.h));
        this.k.<BiMap>attr(e).set(var1.b(this.h));
        this.k.config().setAutoRead(true);
        g.debug("Enabled auto read");
    }

    @Override
    public void channelInactive(ChannelHandlerContext var1) {
        this.a(new gd("disconnect.endOfStream"));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) {
        this.a(new gd("disconnect.genericReason", "Internal Exception: " + var2));
    }

    protected void a(ChannelHandlerContext var1, gf var2) {
        if (this.k.isOpen()) {
            if (var2.a()) {
                var2.a(this.m);
            } else {
                this.i.add(var2);
            }
        }
    }

    public void a(fn var1) {
        Validate.notNull(var1, "packetListener");
        g.debug("Set listener of {} to {}", this, var1);
        this.m = var1;
    }

    public void a(gf var1, GenericFutureListener... var2) {
        if (this.k != null && this.k.isOpen()) {
            this.h();
            this.b(var1, var2);
        } else {
            this.j.add(new fe(var1, var2));
        }
    }

    private void b(gf var1, GenericFutureListener[] var2) {
        ff var3 = ff.a(var1);
        ff var4 = this.k.<ff>attr(c).get();
        if (var4 != var3) {
            g.debug("Disabled auto read");
            this.k.config().setAutoRead(false);
        }

        if (this.k.eventLoop().inEventLoop()) {
            if (var3 != var4) {
                this.a(var3);
            }

            this.k.writeAndFlush(var1).addListeners(var2).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        } else {
            this.k.eventLoop().execute(new fb(this, var3, var4, var1, var2));
        }
    }

    private void h() {
        if (this.k != null && this.k.isOpen()) {
            while (!this.j.isEmpty()) {
                fe var1 = (fe)this.j.poll();
                this.b(fe.a(var1), fe.b(var1));
            }
        }
    }

    public void a() {
        this.h();
        ff var1 = this.k.<ff>attr(c).get();
        if (this.n != var1) {
            if (this.n != null) {
                this.m.a(this.n, var1);
            }

            this.n = var1;
        }

        if (this.m != null) {
            for (int var2 = 1000; !this.i.isEmpty() && var2 >= 0; var2--) {
                gf var3 = (gf)this.i.poll();

                try {
                    var3.a(this.m);
                } catch (Throwable var7) {
                    b var5 = b.a(var7, "Handling packet");
                    j var6 = var5.a("Packet information");
                    var6.a("Packet name", var3.toString());
                    var6.a("Packet debug", var3.b());
                    throw new q(var5);
                }
            }

            this.m.a();
        }

        this.k.flush();
    }

    public SocketAddress b() {
        return this.l;
    }

    public void a(fv var1) {
        if (this.k.isOpen()) {
            this.k.close();
            this.o = var1;
        }
    }

    public boolean c() {
        return this.k instanceof LocalChannel || this.k instanceof LocalServerChannel;
    }

    @Environment(EnvType.CLIENT)
    public static fa a(InetAddress var0, int var1) {
        fa var2 = new fa(true);
        new Bootstrap().group(f).handler(new fc(var2)).channel(NioSocketChannel.class).connect(var0, var1).syncUninterruptibly();
        return var2;
    }

    @Environment(EnvType.CLIENT)
    public static fa a(SocketAddress var0) {
        fa var1 = new fa(true);
        new Bootstrap().group(f).handler(new fd(var1)).channel(LocalChannel.class).connect(var0).syncUninterruptibly();
        return var1;
    }

    public void a(SecretKey var1) {
        this.k.pipeline().addBefore("splitter", "decrypt", new ey(pk.a(2, var1)));
        this.k.pipeline().addBefore("prepender", "encrypt", new ez(pk.a(1, var1)));
    }

    public boolean d() {
        return this.k != null && this.k.isOpen();
    }

    public fn e() {
        return this.m;
    }

    public fv f() {
        return this.o;
    }

    public void g() {
        this.k.config().setAutoRead(false);
    }
}

