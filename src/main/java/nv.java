import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class nv {
    private static final Logger b = LogManager.getLogger();
    private static final NioEventLoopGroup c = new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty IO #%d").setDaemon(true).build());
    private final MinecraftServer d;
    public volatile boolean a;
    private final List e = Collections.synchronizedList(Lists.newArrayList());
    private final List f = Collections.synchronizedList(Lists.newArrayList());

    public nv(MinecraftServer var1) {
        this.d = var1;
        this.a = true;
    }

    public void a(InetAddress var1, int var2) {
        synchronized (this.e) {
            this.e
                .add(
                    new ServerBootstrap()
                        .channel(NioServerSocketChannel.class)
                        .childHandler(new nw(this))
                        .group(c)
                        .localAddress(var1, var2)
                        .bind()
                        .syncUninterruptibly()
                );
        }
    }

    @Environment(EnvType.CLIENT)
    public SocketAddress a() {
        ChannelFuture var1;
        synchronized (this.e) {
            var1 = new ServerBootstrap()
                .channel(LocalServerChannel.class)
                .childHandler(new nx(this))
                .group(c)
                .localAddress(LocalAddress.ANY)
                .bind()
                .syncUninterruptibly();
            this.e.add(var1);
        }

        return var1.channel().localAddress();
    }

    public void b() {
        this.a = false;

        for (ChannelFuture var2 : this.e) {
            var2.channel().close().syncUninterruptibly();
        }
    }

    public void c() {
        synchronized (this.f) {
            Iterator var2 = this.f.iterator();

            while (var2.hasNext()) {
                fa var3 = (fa)var2.next();
                if (!var3.d()) {
                    var2.remove();
                    if (var3.f() != null) {
                        var3.e().a(var3.f());
                    } else if (var3.e() != null) {
                        var3.e().a(new gc("Disconnected"));
                    }
                } else {
                    try {
                        var3.a();
                    } catch (Exception var8) {
                        if (var3.c()) {
                            b var10 = b.a(var8, "Ticking memory connection");
                            j var6 = var10.a("Ticking connection");
                            var6.a("Connection", new ny(this, var3));
                            throw new q(var10);
                        }

                        b.warn("Failed to handle packet for " + var3.b(), var8);
                        gc var5 = new gc("Internal server error");
                        var3.a(new hg(var5), new nz(this, var3, var5));
                        var3.g();
                    }
                }
            }
        }
    }

    public MinecraftServer d() {
        return this.d;
    }
}

