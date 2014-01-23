import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class biu {
    private static final Logger a = LogManager.getLogger();
    private final ScheduledExecutorService b = Executors.newScheduledThreadPool(3);
    private volatile boolean c;
    private biy d = new biy(this, null);
    private bix e = new bix(this, null);
    private bja f = new bja(this, null);
    private Set g = Sets.newHashSet();
    private List h = Lists.newArrayList();
    private int i;
    private int j;
    private ScheduledFuture k;
    private ScheduledFuture l;
    private ScheduledFuture m;
    private Map n = new ConcurrentHashMap(biz.values().length);

    public biu() {
        this.h();

        for (biz var4 : biz.values()) {
            this.n.put(var4.toString(), false);
        }
    }

    public synchronized void a() {
        if (this.c) {
            this.c = false;
            this.i();
            this.h();
        }
    }

    public synchronized boolean a(biz var1) {
        Boolean var2 = (Boolean)this.n.get(var1.toString());
        return var2 == null ? false : var2;
    }

    public synchronized void b() {
        for (String var2 : this.n.keySet()) {
            this.n.put(var2, false);
        }
    }

    public synchronized List c() {
        return Lists.newArrayList(this.h);
    }

    public int d() {
        return this.i;
    }

    public int e() {
        return this.j;
    }

    public synchronized void f() {
        this.c = true;
        this.i();
    }

    private void h() {
        this.k = this.b.scheduleAtFixedRate(this.d, 0L, 60L, TimeUnit.SECONDS);
        this.l = this.b.scheduleAtFixedRate(this.e, 0L, 10L, TimeUnit.SECONDS);
        this.m = this.b.scheduleAtFixedRate(this.f, 0L, 10L, TimeUnit.SECONDS);
    }

    private void i() {
        try {
            this.k.cancel(false);
            this.l.cancel(false);
            this.m.cancel(false);
        } catch (Exception var2) {
            a.error("Failed to cancel Realms tasks");
        }
    }

    private synchronized void a(List var1) {
        int var2 = 0;

        for (car var4 : this.g) {
            if (var1.remove(var4)) {
                var2++;
            }
        }

        if (var2 == 0) {
            this.g.clear();
        }

        this.h = var1;
    }

    public synchronized void a(car var1) {
        this.h.remove(var1);
        this.g.add(var1);
    }

    private void b(List var1) {
        Collections.sort(var1, new biw(this, bby.B().M().c(), null));
    }

    private boolean j() {
        return !this.c && Display.isActive();
    }
}

