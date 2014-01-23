import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bik extends bfc {
    private static final Logger a = LogManager.getLogger();
    private static final bwp f = new bwp("textures/gui/widgets.png");
    private static final bwp g = new bwp("textures/gui/title/minecraft.png");
    private static biu h = new biu();
    private static bjc i = new bjc();
    private static final ThreadPoolExecutor r = new ScheduledThreadPoolExecutor(
        5, new ThreadFactoryBuilder().setNameFormat("Server Pinger #%d").setDaemon(true).build()
    );
    private bfc s;
    private bim t;
    private long u = -1L;
    private bdj v;
    private bdj w;
    private bdj x;
    private bdj y;
    private String z;
    private boolean A;
    private List B = Lists.newArrayList();
    private volatile int C = 0;
    private volatile int D = 0;
    private int E;
    private boolean F = false;

    public bik(bfc var1) {
        this.s = var1;
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        h.a();
        if (!this.A) {
            this.A = true;
            this.t = new bim(this);
        } else {
            this.t.a(this.l, this.m, 32, this.m - 64);
        }

        this.g();
    }

    public void g() {
        this.n.add(this.y = new bdj(1, this.l / 2 - 154, this.m - 52, 154, 20, bxe.a("mco.selectServer.play")));
        this.n.add(this.w = new bdj(5, this.l / 2 + 6, this.m - 52, 154, 20, bxe.a("mco.selectServer.leave")));
        String var1 = this.C > 0 ? bxe.a("mco.selectServer.create") : bxe.a("mco.selectServer.buy");
        this.n.add(this.v = new bdj(3, this.l / 2 - 154, this.m - 28, 102, 20, bxe.a("mco.selectServer.configure")));
        this.n.add(this.x = new bdj(2, this.l / 2 - 48, this.m - 28, 102, 20, var1));
        this.n.add(new bdj(0, this.l / 2 + 58, this.m - 28, 102, 20, bxe.a("gui.cancel")));
        car var2 = this.a(this.u);
        this.y.l = var2 != null && var2.d.equals(cas.b.name()) && !var2.h;
        this.v.l = var2 != null && !var2.d.equals(cas.c.name()) && var2.e.equals(this.k.M().c());
        this.w.l = var2 != null && !var2.d.equals(cas.c.name()) && !var2.e.equals(this.k.M().c());
    }

    @Override
    public void c() {
        super.c();
        this.E++;
        if (h.a(biz.a)) {
            List var1 = h.c();

            for (car var3 : var1) {
                for (car var5 : this.B) {
                    if (var3.a == var5.a) {
                        var3.a(var5);
                        break;
                    }
                }
            }

            this.B = var1;
        }

        if (h.a(biz.c)) {
            this.C = h.e();
        }

        if (h.a(biz.b)) {
            this.D = h.d();
        }

        h.b();
        this.x.j = this.C > 0 ? bxe.a("mco.selectServer.create") : bxe.a("mco.selectServer.buy");
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.d(this.u);
            } else if (var1.k == 3) {
                this.u();
            } else if (var1.k == 5) {
                this.v();
            } else if (var1.k == 0) {
                this.s();
                this.k.a(this.s);
            } else if (var1.k == 2) {
                this.s();
                this.k.a(this.C > 0 ? new bhs(this) : new bhn(this));
            } else if (var1.k == 4) {
                this.t();
            } else {
                this.t.a(var1);
            }
        }
    }

    private void s() {
        h.f();
        i.b();
    }

    private void t() {
        String var1 = bxe.a("mco.more.info.question.line1");
        String var2 = bxe.a("mco.more.info.question.line2");
        this.k.a(new bhz(this, bia.b, var1, var2, 4));
    }

    private void u() {
        car var1 = this.a(this.u);
        if (var1 != null && this.k.M().c().equals(var1.e)) {
            car var2 = this.c(var1.a);
            if (var2 != null) {
                this.s();
                this.k.a(new bhq(this, var2));
            }
        }
    }

    private void v() {
        car var1 = this.a(this.u);
        if (var1 != null && !this.k.M().c().equals(var1.e)) {
            String var2 = bxe.a("mco.configure.world.leave.question.line1");
            String var3 = bxe.a("mco.configure.world.leave.question.line2");
            this.k.a(new bhz(this, bia.b, var2, var3, 5));
        }
    }

    private car a(long var1) {
        for (car var4 : this.B) {
            if (var4.a == var1) {
                return var4;
            }
        }

        return null;
    }

    private int b(long var1) {
        for (int var3 = 0; var3 < this.B.size(); var3++) {
            if (((car)this.B.get(var3)).a == var1) {
                return var3;
            }
        }

        return -1;
    }

    @Override
    public void a(boolean var1, int var2) {
        if (var2 == 5 && var1) {
            bjf.a.submit(new bil(this));
        }

        this.k.a(this);
    }

    private void w() {
        int var1 = this.b(this.u);
        if (this.B.size() - 1 == var1) {
            var1--;
        }

        if (this.B.size() == 0) {
            var1 = -1;
        }

        if (var1 >= 0 && var1 < this.B.size()) {
            this.u = ((car)this.B.get(var1)).a;
        }
    }

    public void h() {
        this.u = -1L;
    }

    private car c(long var1) {
        bda var3 = this.k.M();
        cai var4 = new cai(var3.a(), var3.c(), "14w04a", bby.B().O());

        try {
            return var4.a(var1);
        } catch (cbd var6) {
            a.error("Couldn't get own world");
        } catch (IOException var7) {
            a.error("Couldn't parse response getting own world");
        }

        return null;
    }

    @Override
    protected void a(char var1, int var2) {
        if (var2 == 59) {
            this.k.u.v = !this.k.u.v;
            this.k.u.b();
        } else if (var2 != 28 && var2 != 156) {
            super.a(var1, var2);
        } else {
            this.a((bdj)this.n.get(0));
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.z = null;
        this.s_();
        this.t.a(var1, var2, var3);
        this.c(this.l / 2 - 50, 7);
        this.b(var1, var2);
        super.a(var1, var2, var3);
        if (this.z != null) {
            this.b(this.z, var1, var2);
        }

        this.d(var1, var2);
    }

    private void b(int var1, int var2) {
        String var3 = bxe.a("mco.selectServer.whatisrealms");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        int var4 = 3368635;
        int var5 = 7107012;
        int var6 = this.q.a(var3) / 2;
        byte var7 = 10;
        byte var8 = 15;
        int var9 = this.l - var6 - var7;
        int var10 = var9 + var6 + 1;
        byte var11 = var8;
        int var12 = var11 + this.q.a;
        GL11.glTranslatef(var9, var11, 0.0F);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        if (var9 <= var1 && var1 <= var10 && var11 <= var2 && var2 <= var12) {
            this.F = true;
            this.b(this.q, var3, 0, 0, var5);
        } else {
            this.F = false;
            this.b(this.q, var3, 0, 0, var4);
        }

        GL11.glPopMatrix();
    }

    private void c(int var1, int var2) {
        this.k.P().a(g);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.b(var1 * 2, var2 * 2, 0, 97, 200, 50);
        GL11.glPopMatrix();
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        if (this.e(var1, var2) && this.D != 0) {
            this.s();
            bip var4 = new bip(this.s);
            this.k.a(var4);
        }

        if (this.F) {
            this.a("https://minecraft.net/realms");
        }
    }

    private void a(String var1) {
        try {
            URI var2 = new URI(var1);
            Class var3 = Class.forName("java.awt.Desktop");
            Object var4 = var3.getMethod("getDesktop").invoke(null);
            var3.getMethod("browse", URI.class).invoke(var4, var2);
        } catch (Throwable var5) {
            a.error("Couldn't open link");
        }
    }

    private void d(int var1, int var2) {
        int var3 = this.D;
        boolean var4 = this.e(var1, var2);
        this.k.P().a(f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        this.b(this.l / 2 + 58, 12, var4 ? 166 : 182, 22, 16, 16);
        GL11.glPopMatrix();
        if (var3 != 0) {
            int var5 = 198 + (Math.min(var3, 6) - 1) * 8;
            int var6 = (int)(Math.max(0.0F, Math.max(py.a((10 + this.E) * 0.57F), py.b(this.E * 0.35F))) * -6.0F);
            this.k.P().a(f);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            this.b(this.l / 2 + 58 + 4, 16 + var6, var5, 22, 8, 8);
            GL11.glPopMatrix();
        }

        if (var4) {
            int var9 = var1 + 12;
            int var10 = var2 - 12;
            String var7;
            if (var3 != 0) {
                var7 = bxe.a("mco.invites.pending");
            } else {
                var7 = bxe.a("mco.invites.nopending");
            }

            int var8 = this.q.a(var7);
            this.a(var9 - 3, var10 - 3, var9 + var8 + 3, var10 + 8 + 3, -1073741824, -1073741824);
            this.q.a(var7, var9, var10, -1);
        }
    }

    private boolean e(int var1, int var2) {
        int var3 = this.l / 2 + 56;
        int var4 = this.l / 2 + 78;
        byte var5 = 13;
        byte var6 = 27;
        return var3 <= var1 && var1 <= var4 && var5 <= var2 && var2 <= var6;
    }

    private void d(long var1) {
        car var3 = this.a(var1);
        if (var3 != null) {
            this.s();
            bib var4 = new bib(this.k, this, new bii(this, var3));
            var4.g();
            this.k.a(var4);
        }
    }

    private void c(int var1, int var2, int var3, int var4) {
        this.k.P().a(f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.b(var1 * 2, var2 * 2, 191, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.z = bxe.a("mco.selectServer.expired");
        }
    }

    private void b(int var1, int var2, int var3, int var4, int var5) {
        if (this.E % 20 < 10) {
            this.k.P().a(f);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.b(var1 * 2, var2 * 2, 207, 0, 16, 15);
            GL11.glPopMatrix();
        }

        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            if (var5 == 0) {
                this.z = bxe.a("mco.selectServer.expires.soon");
            } else if (var5 == 1) {
                this.z = bxe.a("mco.selectServer.expires.day");
            } else {
                this.z = bxe.a("mco.selectServer.expires.days", var5);
            }
        }
    }

    private void d(int var1, int var2, int var3, int var4) {
        this.k.P().a(f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.b(var1 * 2, var2 * 2, 207, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.z = bxe.a("mco.selectServer.open");
        }
    }

    private void e(int var1, int var2, int var3, int var4) {
        this.k.P().a(f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.b(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.z = bxe.a("mco.selectServer.closed");
        }
    }

    private void f(int var1, int var2, int var3, int var4) {
        this.k.P().a(f);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.b(var1 * 2, var2 * 2, 223, 0, 16, 15);
        GL11.glPopMatrix();
        if (var3 >= var1 && var3 <= var1 + 9 && var4 >= var2 && var4 <= var2 + 9) {
            this.z = bxe.a("mco.selectServer.locked");
        }
    }

    protected void b(String var1, int var2, int var3) {
        if (var1 != null) {
            int var4 = var2 + 12;
            int var5 = var3 - 12;
            int var6 = this.q.a(var1);
            this.a(var4 - 3, var5 - 3, var4 + var6 + 3, var5 + 8 + 3, -1073741824, -1073741824);
            this.q.a(var1, var4, var5, -1);
        }
    }
}

