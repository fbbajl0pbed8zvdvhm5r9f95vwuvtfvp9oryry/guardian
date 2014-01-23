import com.google.common.collect.Lists;
import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bne {
    private static final Logger a = LogManager.getLogger();
    private final bby b;
    private final List c = Lists.newArrayList();

    public bne(bby var1) {
        this.b = var1;
        this.a();
    }

    public void a() {
        try {
            this.c.clear();
            ea var1 = em.a(new File(this.b.w, "servers.dat"));
            if (var1 == null) {
                return;
            }

            ei var2 = var1.c("servers", 10);

            for (int var3 = 0; var3 < var2.c(); var3++) {
                this.c.add(bnd.a(var2.b(var3)));
            }
        } catch (Exception var4) {
            a.error("Couldn't load server list", var4);
        }
    }

    public void b() {
        try {
            ei var1 = new ei();

            for (bnd var3 : this.c) {
                var1.a(var3.a());
            }

            ea var5 = new ea();
            var5.a("servers", var1);
            em.a(var5, new File(this.b.w, "servers.dat"));
        } catch (Exception var4) {
            a.error("Couldn't save server list", var4);
        }
    }

    public bnd a(int var1) {
        return (bnd)this.c.get(var1);
    }

    public void b(int var1) {
        this.c.remove(var1);
    }

    public void a(bnd var1) {
        this.c.add(var1);
    }

    public int c() {
        return this.c.size();
    }

    public void a(int var1, int var2) {
        bnd var3 = this.a(var1);
        this.c.set(var1, this.a(var2));
        this.c.set(var2, var3);
        this.b();
    }

    public void a(int var1, bnd var2) {
        this.c.set(var1, var2);
    }

    public static void b(bnd var0) {
        bne var1 = new bne(bby.B());
        var1.a();

        for (int var2 = 0; var2 < var1.c(); var2++) {
            bnd var3 = var1.a(var2);
            if (var3.a.equals(var0.a) && var3.b.equals(var0.b)) {
                var1.a(var2, var0);
                break;
            }
        }

        var1.b();
    }
}

