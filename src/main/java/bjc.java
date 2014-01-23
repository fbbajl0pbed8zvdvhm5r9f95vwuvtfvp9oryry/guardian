import com.google.common.collect.Lists;
import java.net.InetAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bjc {
    private static final Logger a = LogManager.getLogger();
    private final List b = Collections.synchronizedList(Lists.newArrayList());

    public void a(car var1) {
        if (var1.g != null && !var1.g.startsWith("0.0.0.0")) {
            bnc var2 = bnc.a(var1.g);
            fa var3 = fa.a(InetAddress.getByName(var2.a()), var2.b());
            this.b.add(var3);
            var3.a(new bjd(this, var1, var3));

            try {
                var3.a(new kf(7, var2.a(), var2.b(), ff.c));
                var3.a(new kz());
            } catch (Throwable var5) {
                a.error(var5);
            }
        }
    }

    public void b() {
        synchronized (this.b) {
            Iterator var2 = this.b.iterator();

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

