import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.socket.nio.NioSocketChannel;
import java.net.InetAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bnf {
    private static final Splitter a = Splitter.on('\u0000').limit(6);
    private static final Logger b = LogManager.getLogger();
    private final List c = Collections.synchronizedList(Lists.newArrayList());

    public void a(bnd var1) {
        bnc var2 = bnc.a(var1.b);
        fa var3 = fa.a(InetAddress.getByName(var2.a()), var2.b());
        this.c.add(var3);
        var1.d = "Pinging...";
        var1.e = -1L;
        var1.i = null;
        var3.a(new bng(this, var1, var3));

        try {
            var3.a(new kf(7, var2.a(), var2.b(), ff.c));
            var3.a(new kz());
        } catch (Throwable var5) {
            b.error(var5);
        }
    }

    private void b(bnd var1) {
        bnc var2 = bnc.a(var1.b);
        new Bootstrap().group(fa.f).handler(new bnh(this, var2, var1)).channel(NioSocketChannel.class).connect(var2.a(), var2.b());
    }

    public void a() {
        synchronized (this.c) {
            Iterator var2 = this.c.iterator();

            while (var2.hasNext()) {
                fa var3 = (fa)var2.next();
                if (var3.d()) {
                    var3.a();
                } else {
                    var2.remove();
                    if (var3.f() != null) {
                        var3.e().a(var3.f());
                    }
                }
            }
        }
    }

    public void b() {
        synchronized (this.c) {
            Iterator var2 = this.c.iterator();

            while (var2.hasNext()) {
                fa var3 = (fa)var2.next();
                if (var3.d()) {
                    var2.remove();
                    var3.a(new gc("Cancelled"));
                }
            }
        }
    }
}

