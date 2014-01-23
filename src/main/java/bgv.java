import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bgv extends bgz {
    private static final bwp u = new bwp("textures/gui/container/creative_inventory/tabs.png");
    private static rb v = new rb("tmp", true, 45);
    private static int w = ace.b.a();
    private float x;
    private boolean y;
    private boolean z;
    private bdl A;
    private List B;
    private abk C;
    private boolean D;
    private bgu E;

    public bgv(zh var1) {
        super(new bgw(var1));
        var1.bo = this.h;
        this.p = true;
        this.g = 136;
        this.f = 195;
    }

    @Override
    public void c() {
        if (!this.k.c.h()) {
            this.k.a(new bhf(this.k.h));
        }
    }

    @Override
    protected void a(abk var1, int var2, int var3, int var4) {
        this.D = true;
        boolean var5 = var4 == 1;
        var4 = var2 == -999 && var4 == 0 ? 4 : var4;
        if (var1 == null && w != ace.m.a() && var4 != 5) {
            zf var15 = this.k.h.bm;
            if (var15.q() != null) {
                if (var3 == 0) {
                    this.k.h.a(var15.q(), true);
                    this.k.c.a(var15.q());
                    var15.b((ado)null);
                }

                if (var3 == 1) {
                    ado var17 = var15.q().a(1);
                    this.k.h.a(var17, true);
                    this.k.c.a(var17);
                    if (var15.q().b == 0) {
                        var15.b((ado)null);
                    }
                }
            }
        } else if (var1 == this.C && var5) {
            for (int var14 = 0; var14 < this.k.h.bn.a().size(); var14++) {
                this.k.c.a(null, var14);
            }
        } else if (w == ace.m.a()) {
            if (var1 == this.C) {
                this.k.h.bm.b((ado)null);
            } else if (var4 == 4 && var1 != null && var1.e()) {
                ado var6 = var1.a(var3 == 0 ? 1 : var1.d().e());
                this.k.h.a(var6, true);
                this.k.c.a(var6);
            } else if (var4 == 4 && this.k.h.bm.q() != null) {
                this.k.h.a(this.k.h.bm.q(), true);
                this.k.c.a(this.k.h.bm.q());
                this.k.h.bm.b((ado)null);
            } else {
                this.k.h.bn.a(var1 == null ? var2 : bgx.a((bgx)var1).e, var3, var4, this.k.h);
                this.k.h.bn.b();
            }
        } else if (var4 != 5 && var1.d == v) {
            zf var13 = this.k.h.bm;
            ado var7 = var13.q();
            ado var8 = var1.d();
            if (var4 == 2) {
                if (var8 != null && var3 >= 0 && var3 < 9) {
                    ado var19 = var8.m();
                    var19.b = var19.e();
                    this.k.h.bm.a(var3, var19);
                    this.k.h.bn.b();
                }

                return;
            }

            if (var4 == 3) {
                if (var13.q() == null && var1.e()) {
                    ado var18 = var1.d().m();
                    var18.b = var18.e();
                    var13.b(var18);
                }

                return;
            }

            if (var4 == 4) {
                if (var8 != null) {
                    ado var9 = var8.m();
                    var9.b = var3 == 0 ? 1 : var9.e();
                    this.k.h.a(var9, true);
                    this.k.c.a(var9);
                }

                return;
            }

            if (var7 != null && var8 != null && var7.a(var8)) {
                if (var3 == 0) {
                    if (var5) {
                        var7.b = var7.e();
                    } else if (var7.b < var7.e()) {
                        var7.b++;
                    }
                } else if (var7.b <= 1) {
                    var13.b((ado)null);
                } else {
                    var7.b--;
                }
            } else if (var8 != null && var7 == null) {
                var13.b(ado.b(var8));
                var7 = var13.q();
                if (var5) {
                    var7.b = var7.e();
                }
            } else {
                var13.b((ado)null);
            }
        } else {
            this.h.a(var1 == null ? var2 : var1.e, var3, var4, this.k.h);
            if (aac.c(var3) == 2) {
                for (int var11 = 0; var11 < 9; var11++) {
                    this.k.c.a(this.h.a(45 + var11).d(), 36 + var11);
                }
            } else if (var1 != null) {
                ado var12 = this.h.a(var1.e).d();
                this.k.c.a(var12, var1.e - this.h.c.size() + 9 + 36);
            }
        }
    }

    @Override
    public void t_() {
        if (this.k.c.h()) {
            super.t_();
            this.n.clear();
            Keyboard.enableRepeatEvents(true);
            this.A = new bdl(this.q, this.i + 82, this.r + 6, 89, this.q.a);
            this.A.f(15);
            this.A.a(false);
            this.A.e(false);
            this.A.g(16777215);
            int var1 = w;
            w = -1;
            this.b(ace.a[var1]);
            this.E = new bgu(this.k);
            this.k.h.bn.a(this.E);
        } else {
            this.k.a(new bhf(this.k.h));
        }
    }

    @Override
    public void b() {
        super.b();
        if (this.k.h != null && this.k.h.bm != null) {
            this.k.h.bn.b(this.E);
        }

        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(char var1, int var2) {
        if (w != ace.g.a()) {
            if (bcr.a(this.k.u.ag)) {
                this.b(ace.g);
            } else {
                super.a(var1, var2);
            }
        } else {
            if (this.D) {
                this.D = false;
                this.A.a("");
            }

            if (!this.a(var2)) {
                if (this.A.a(var1, var2)) {
                    this.i();
                } else {
                    super.a(var1, var2);
                }
            }
        }
    }

    private void i() {
        bgw var1 = (bgw)this.h;
        var1.a.clear();

        for (adm var3 : adm.e) {
            if (var3 != null && var3.p_() != null) {
                var3.a(var3, null, var1.a);
            }
        }

        for (agd var5 : agd.b) {
            if (var5 != null && var5.B != null) {
                adp.bR.a(var5, var1.a);
            }
        }

        Iterator var9 = var1.a.iterator();
        String var11 = this.A.b().toLowerCase();

        while (var9.hasNext()) {
            ado var12 = (ado)var9.next();
            boolean var13 = false;

            for (String var7 : var12.a(this.k.h, this.k.u.w)) {
                if (var7.toLowerCase().contains(var11)) {
                    var13 = true;
                    break;
                }
            }

            if (!var13) {
                var9.remove();
            }
        }

        this.x = 0.0F;
        var1.a(0.0F);
    }

    @Override
    protected void b(int var1, int var2) {
        ace var3 = ace.a[w];
        if (var3.h()) {
            GL11.glDisable(3042);
            this.q.b(bxe.a(var3.c()), 8, 6, 4210752);
        }
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        if (var3 == 0) {
            int var4 = var1 - this.i;
            int var5 = var2 - this.r;

            for (ace var9 : ace.a) {
                if (this.a(var9, var4, var5)) {
                    return;
                }
            }
        }

        super.a(var1, var2, var3);
    }

    @Override
    protected void b(int var1, int var2, int var3) {
        if (var3 == 0) {
            int var4 = var1 - this.i;
            int var5 = var2 - this.r;

            for (ace var9 : ace.a) {
                if (this.a(var9, var4, var5)) {
                    this.b(var9);
                    return;
                }
            }
        }

        super.b(var1, var2, var3);
    }

    private boolean p() {
        return w != ace.m.a() && ace.a[w].j() && ((bgw)this.h).e();
    }

    private void b(ace var1) {
        int var2 = w;
        w = var1.a();
        bgw var3 = (bgw)this.h;
        this.s.clear();
        var3.a.clear();
        var1.a(var3.a);
        if (var1 == ace.m) {
            aac var4 = this.k.h.bn;
            if (this.B == null) {
                this.B = var3.c;
            }

            var3.c = Lists.newArrayList();

            for (int var5 = 0; var5 < var4.c.size(); var5++) {
                bgx var6 = new bgx(this, (abk)var4.c.get(var5), var5);
                var3.c.add(var6);
                if (var5 >= 5 && var5 < 9) {
                    int var10 = var5 - 5;
                    int var11 = var10 / 2;
                    int var12 = var10 % 2;
                    var6.f = 9 + var11 * 54;
                    var6.g = 6 + var12 * 27;
                } else if (var5 >= 0 && var5 < 5) {
                    var6.g = -2000;
                    var6.f = -2000;
                } else if (var5 < var4.c.size()) {
                    int var7 = var5 - 9;
                    int var8 = var7 % 9;
                    int var9 = var7 / 9;
                    var6.f = 9 + var8 * 18;
                    if (var5 >= 36) {
                        var6.g = 112;
                    } else {
                        var6.g = 54 + var9 * 18;
                    }
                }
            }

            this.C = new abk(v, 0, 173, 112);
            var3.c.add(this.C);
        } else if (var2 == ace.m.a()) {
            var3.c = this.B;
            this.B = null;
        }

        if (this.A != null) {
            if (var1 == ace.g) {
                this.A.e(true);
                this.A.d(false);
                this.A.b(true);
                this.A.a("");
                this.i();
            } else {
                this.A.e(false);
                this.A.d(true);
                this.A.b(false);
            }
        }

        this.x = 0.0F;
        var3.a(0.0F);
    }

    @Override
    public void d() {
        super.d();
        int var1 = Mouse.getEventDWheel();
        if (var1 != 0 && this.p()) {
            int var2 = ((bgw)this.h).a.size() / 9 - 5 + 1;
            if (var1 > 0) {
                var1 = 1;
            }

            if (var1 < 0) {
                var1 = -1;
            }

            this.x = (float)(this.x - (double)var1 / var2);
            if (this.x < 0.0F) {
                this.x = 0.0F;
            }

            if (this.x > 1.0F) {
                this.x = 1.0F;
            }

            ((bgw)this.h).a(this.x);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        boolean var4 = Mouse.isButtonDown(0);
        int var5 = this.i;
        int var6 = this.r;
        int var7 = var5 + 175;
        int var8 = var6 + 18;
        int var9 = var7 + 14;
        int var10 = var8 + 112;
        if (!this.z && var4 && var1 >= var7 && var2 >= var8 && var1 < var9 && var2 < var10) {
            this.y = this.p();
        }

        if (!var4) {
            this.y = false;
        }

        this.z = var4;
        if (this.y) {
            this.x = (var2 - var8 - 7.5F) / (var10 - var8 - 15.0F);
            if (this.x < 0.0F) {
                this.x = 0.0F;
            }

            if (this.x > 1.0F) {
                this.x = 1.0F;
            }

            ((bgw)this.h).a(this.x);
        }

        super.a(var1, var2, var3);

        for (ace var14 : ace.a) {
            if (this.b(var14, var1, var2)) {
                break;
            }
        }

        if (this.C != null && w == ace.m.a() && this.c(this.C.f, this.C.g, 16, 16, var1, var2)) {
            this.a(bxe.a("inventory.binSlot"), var1, var2);
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
    }

    @Override
    protected void a(ado var1, int var2, int var3) {
        if (w == ace.g.a()) {
            List var4 = var1.a(this.k.h, this.k.u.w);
            ace var5 = var1.b().p_();
            if (var5 == null && var1.b() == adp.bR) {
                Map var6 = agf.a(var1);
                if (var6.size() == 1) {
                    agd var7 = agd.c((Integer)var6.keySet().iterator().next());

                    for (ace var11 : ace.a) {
                        if (var11.a(var7.B)) {
                            var5 = var11;
                            break;
                        }
                    }
                }
            }

            if (var5 != null) {
                var4.add(1, "" + a.r + a.j + bxe.a(var5.c()));
            }

            for (int var12 = 0; var12 < var4.size(); var12++) {
                if (var12 == 0) {
                    var4.set(var12, var1.w().e + (String)var4.get(var12));
                } else {
                    var4.set(var12, a.h + (String)var4.get(var12));
                }
            }

            this.a(var4, var2, var3);
        } else {
            super.a(var1, var2, var3);
        }
    }

    @Override
    protected void a(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bbw.c();
        ace var4 = ace.a[w];

        for (ace var8 : ace.a) {
            this.k.P().a(u);
            if (var8.a() != w) {
                this.a(var8);
            }
        }

        this.k.P().a(new bwp("textures/gui/container/creative_inventory/tab_" + var4.g()));
        this.b(this.i, this.r, 0, 0, this.f, this.g);
        this.A.f();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var9 = this.i + 175;
        int var10 = this.r + 18;
        int var11 = var10 + 112;
        this.k.P().a(u);
        if (var4.j()) {
            this.b(var9, var10 + (int)((var11 - var10 - 17) * this.x), 232 + (this.p() ? 0 : 12), 0, 12, 15);
        }

        this.a(var4);
        if (var4 == ace.m) {
            bhf.a(this.i + 43, this.r + 45, 20, this.i + 43 - var2, this.r + 45 - 30 - var3, this.k.h);
        }
    }

    protected boolean a(ace var1, int var2, int var3) {
        int var4 = var1.l();
        int var5 = 28 * var4;
        int var6 = 0;
        if (var4 == 5) {
            var5 = this.f - 28 + 2;
        } else if (var4 > 0) {
            var5 += var4;
        }

        if (var1.m()) {
            var6 -= 32;
        } else {
            var6 += this.g;
        }

        return var2 >= var5 && var2 <= var5 + 28 && var3 >= var6 && var3 <= var6 + 32;
    }

    protected boolean b(ace var1, int var2, int var3) {
        int var4 = var1.l();
        int var5 = 28 * var4;
        int var6 = 0;
        if (var4 == 5) {
            var5 = this.f - 28 + 2;
        } else if (var4 > 0) {
            var5 += var4;
        }

        if (var1.m()) {
            var6 -= 32;
        } else {
            var6 += this.g;
        }

        if (this.c(var5 + 3, var6 + 3, 23, 27, var2, var3)) {
            this.a(bxe.a(var1.c()), var2, var3);
            return true;
        } else {
            return false;
        }
    }

    protected void a(ace var1) {
        boolean var2 = var1.a() == w;
        boolean var3 = var1.m();
        int var4 = var1.l();
        int var5 = var4 * 28;
        byte var6 = 0;
        int var7 = this.i + 28 * var4;
        int var8 = this.r;
        byte var9 = 32;
        if (var2) {
            var6 += 32;
        }

        if (var4 == 5) {
            var7 = this.i + this.f - 28;
        } else if (var4 > 0) {
            var7 += var4;
        }

        if (var3) {
            var8 -= 28;
        } else {
            var6 += 64;
            var8 += this.g - 4;
        }

        GL11.glDisable(2896);
        this.b(var7, var8, var5, var6, 28, var9);
        this.e = 100.0F;
        j.e = 100.0F;
        var7 += 6;
        var8 += 8 + (var3 ? 1 : -1);
        GL11.glEnable(2896);
        GL11.glEnable(32826);
        ado var10 = var1.d();
        j.b(this.q, this.k.P(), var10, var7, var8);
        j.c(this.q, this.k.P(), var10, var7, var8);
        GL11.glDisable(2896);
        j.e = 0.0F;
        this.e = 0.0F;
    }

    @Override
    protected void a(bdj var1) {
        if (var1.k == 0) {
            this.k.a(new bfs(this, this.k.h.r()));
        }

        if (var1.k == 1) {
            this.k.a(new bft(this, this.k.h.r()));
        }
    }

    public int g() {
        return w;
    }
}

