import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bfd extends bfc {
    private static final Logger g = LogManager.getLogger();
    private final DateFormat h = new SimpleDateFormat();
    protected bfc a;
    protected String f = "Select world";
    private boolean i;
    private int r;
    private List s;
    private bfe t;
    private String u;
    private String v;
    private String[] w = new String[3];
    private boolean x;
    private bdj y;
    private bdj z;
    private bdj A;
    private bdj B;

    public bfd(bfc var1) {
        this.a = var1;
    }

    @Override
    public void t_() {
        this.f = bxe.a("selectWorld.title");

        try {
            this.h();
        } catch (bam var2) {
            g.error("Couldn't load level list", var2);
            this.k.a(new ben("Unable to load worlds", var2.getMessage()));
            return;
        }

        this.u = bxe.a("selectWorld.world");
        this.v = bxe.a("selectWorld.conversion");
        this.w[ahv.b.a()] = bxe.a("gameMode.survival");
        this.w[ahv.c.a()] = bxe.a("gameMode.creative");
        this.w[ahv.d.a()] = bxe.a("gameMode.adventure");
        this.t = new bfe(this);
        this.t.d(4, 5);
        this.g();
    }

    private void h() {
        ban var1 = this.k.d();
        this.s = var1.b();
        Collections.sort(this.s);
        this.r = -1;
    }

    protected String a(int var1) {
        return ((bao)this.s.get(var1)).a();
    }

    protected String d(int var1) {
        String var2 = ((bao)this.s.get(var1)).b();
        if (var2 == null || py.a(var2)) {
            var2 = bxe.a("selectWorld.world") + " " + (var1 + 1);
        }

        return var2;
    }

    public void g() {
        this.n.add(this.z = new bdj(1, this.l / 2 - 154, this.m - 52, 150, 20, bxe.a("selectWorld.select")));
        this.n.add(new bdj(3, this.l / 2 + 4, this.m - 52, 150, 20, bxe.a("selectWorld.create")));
        this.n.add(this.A = new bdj(6, this.l / 2 - 154, this.m - 28, 72, 20, bxe.a("selectWorld.rename")));
        this.n.add(this.y = new bdj(2, this.l / 2 - 76, this.m - 28, 72, 20, bxe.a("selectWorld.delete")));
        this.n.add(this.B = new bdj(7, this.l / 2 + 4, this.m - 28, 72, 20, bxe.a("selectWorld.recreate")));
        this.n.add(new bdj(0, this.l / 2 + 82, this.m - 28, 72, 20, bxe.a("gui.cancel")));
        this.z.l = false;
        this.y.l = false;
        this.A.l = false;
        this.B.l = false;
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 2) {
                String var2 = this.d(this.r);
                if (var2 != null) {
                    this.x = true;
                    bec var3 = a(this, var2, this.r);
                    this.k.a(var3);
                }
            } else if (var1.k == 1) {
                this.e(this.r);
            } else if (var1.k == 3) {
                this.k.a(new beh(this));
            } else if (var1.k == 6) {
                this.k.a(new bfb(this, this.a(this.r)));
            } else if (var1.k == 0) {
                this.k.a(this.a);
            } else if (var1.k == 7) {
                beh var5 = new beh(this);
                bal var6 = this.k.d().a(this.a(this.r), false);
                bab var4 = var6.d();
                var6.a();
                var5.a(var4);
                this.k.a(var5);
            } else {
                this.t.a(var1);
            }
        }
    }

    public void e(int var1) {
        this.k.a((bfc)null);
        if (!this.i) {
            this.i = true;
            String var2 = this.a(var1);
            if (var2 == null) {
                var2 = "World" + var1;
            }

            String var3 = this.d(var1);
            if (var3 == null) {
                var3 = "World" + var1;
            }

            if (this.k.d().f(var2)) {
                this.k.a(var2, var3, null);
            }
        }
    }

    @Override
    public void a(boolean var1, int var2) {
        if (this.x) {
            this.x = false;
            if (var1) {
                ban var3 = this.k.d();
                var3.d();
                var3.e(this.a(var2));

                try {
                    this.h();
                } catch (bam var5) {
                    g.error("Couldn't load level list", var5);
                }
            }

            this.k.a(this);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.t.a(var1, var2, var3);
        this.a(this.q, this.f, this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
    }

    public static bec a(bfc var0, String var1, int var2) {
        String var3 = bxe.a("selectWorld.deleteQuestion");
        String var4 = "'" + var1 + "' " + bxe.a("selectWorld.deleteWarning");
        String var5 = bxe.a("selectWorld.deleteButton");
        String var6 = bxe.a("gui.cancel");
        return new bec(var0, var3, var4, var5, var6, var2);
    }
}

