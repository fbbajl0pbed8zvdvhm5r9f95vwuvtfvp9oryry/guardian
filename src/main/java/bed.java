import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bed extends bfc {
    private static final AtomicInteger a = new AtomicInteger(0);
    private static final Logger f = LogManager.getLogger();
    private fa g;
    private boolean h;
    private final bfc i;

    public bed(bfc var1, bby var2, bnd var3) {
        this.k = var2;
        this.i = var1;
        bnc var4 = bnc.a(var3.b);
        var2.a((bmw)null);
        var2.a(var3);
        this.a(var4.a(), var4.b());
    }

    public bed(bfc var1, bby var2, String var3, int var4) {
        this.k = var2;
        this.i = var1;
        var2.a((bmw)null);
        this.a(var3, var4);
    }

    private void a(String var1, int var2) {
        f.info("Connecting to " + var1 + ", " + var2);
        new bee(this, "Server Connector #" + a.incrementAndGet(), var1, var2).start();
    }

    @Override
    public void c() {
        if (this.g != null) {
            if (this.g.d()) {
                this.g.a();
            } else if (this.g.f() != null) {
                this.g.e().a(this.g.f());
            }
        }
    }

    @Override
    protected void a(char var1, int var2) {
    }

    @Override
    public void t_() {
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 100, this.m / 4 + 120 + 12, bxe.a("gui.cancel")));
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0) {
            this.h = true;
            if (this.g != null) {
                this.g.a(new gc("Aborted"));
            }

            this.k.a(this.i);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        if (this.g == null) {
            this.a(this.q, bxe.a("connect.connecting"), this.l / 2, this.m / 2 - 50, 16777215);
        } else {
            this.a(this.q, bxe.a("connect.authorizing"), this.l / 2, this.m / 2 - 50, 16777215);
        }

        super.a(var1, var2, var3);
    }
}

