import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class bjn extends bfc {
    private static final Logger a = LogManager.getLogger();
    private final bnf f = new bnf();
    private bfc g;
    private bjs h;
    private bne i;
    private bdj r;
    private bdj s;
    private bdj t;
    private boolean u;
    private boolean v;
    private boolean w;
    private boolean x;
    private String y;
    private bnd z;
    private byt A;
    private bys B;
    private boolean C;

    public bjn(bfc var1) {
        this.g = var1;
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        if (!this.C) {
            this.C = true;
            this.i = new bne(this.k);
            this.i.a();
            this.A = new byt();

            try {
                this.B = new bys(this.A);
                this.B.start();
            } catch (Exception var2) {
                a.warn("Unable to start LAN server detection: " + var2.getMessage());
            }

            this.h = new bjs(this, this.k, this.l, this.m, 32, this.m - 64, 36);
            this.h.a(this.i);
        } else {
            this.h.a(this.l, this.m, 32, this.m - 64);
        }

        this.g();
    }

    public void g() {
        this.n.add(this.r = new bdj(7, this.l / 2 - 154, this.m - 28, 70, 20, bxe.a("selectServer.edit")));
        this.n.add(this.t = new bdj(2, this.l / 2 - 74, this.m - 28, 70, 20, bxe.a("selectServer.delete")));
        this.n.add(this.s = new bdj(1, this.l / 2 - 154, this.m - 52, 100, 20, bxe.a("selectServer.select")));
        this.n.add(new bdj(4, this.l / 2 - 50, this.m - 52, 100, 20, bxe.a("selectServer.direct")));
        this.n.add(new bdj(3, this.l / 2 + 4 + 50, this.m - 52, 100, 20, bxe.a("selectServer.add")));
        this.n.add(new bdj(8, this.l / 2 + 4, this.m - 28, 70, 20, bxe.a("selectServer.refresh")));
        this.n.add(new bdj(0, this.l / 2 + 4 + 76, this.m - 28, 75, 20, bxe.a("gui.cancel")));
        this.a(this.h.k());
    }

    @Override
    public void c() {
        super.c();
        if (this.A.a()) {
            List var1 = this.A.c();
            this.A.b();
            this.h.a(var1);
        }

        this.f.a();
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
        if (this.B != null) {
            this.B.interrupt();
            this.B = null;
        }

        this.f.b();
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            bds var2 = this.h.k() < 0 ? null : this.h.b(this.h.k());
            if (var1.k == 2 && var2 instanceof bjq) {
                String var9 = ((bjq)var2).a().a;
                if (var9 != null) {
                    this.u = true;
                    String var4 = bxe.a("selectServer.deleteQuestion");
                    String var5 = "'" + var9 + "' " + bxe.a("selectServer.deleteWarning");
                    String var6 = bxe.a("selectServer.deleteButton");
                    String var7 = bxe.a("gui.cancel");
                    bec var8 = new bec(this, var4, var5, var6, var7, this.h.k());
                    this.k.a(var8);
                }
            } else if (var1.k == 1) {
                this.h();
            } else if (var1.k == 4) {
                this.x = true;
                this.k.a(new bek(this, this.z = new bnd(bxe.a("selectServer.defaultName"), "")));
            } else if (var1.k == 3) {
                this.v = true;
                this.k.a(new bem(this, this.z = new bnd(bxe.a("selectServer.defaultName"), "")));
            } else if (var1.k == 7 && var2 instanceof bjq) {
                this.w = true;
                bnd var3 = ((bjq)var2).a();
                this.z = new bnd(var3.a, var3.b);
                this.z.b(var3.d());
                this.k.a(new bem(this, this.z));
            } else if (var1.k == 0) {
                this.k.a(this.g);
            } else if (var1.k == 8) {
                this.q();
            }
        }
    }

    private void q() {
        this.k.a(new bjn(this.g));
    }

    @Override
    public void a(boolean var1, int var2) {
        bds var3 = this.h.k() < 0 ? null : this.h.b(this.h.k());
        if (this.u) {
            this.u = false;
            if (var1 && var3 instanceof bjq) {
                this.i.b(this.h.k());
                this.i.b();
                this.h.c(-1);
                this.h.a(this.i);
            }

            this.k.a(this);
        } else if (this.x) {
            this.x = false;
            if (var1) {
                this.a(this.z);
            } else {
                this.k.a(this);
            }
        } else if (this.v) {
            this.v = false;
            if (var1) {
                this.i.a(this.z);
                this.i.b();
                this.h.c(-1);
                this.h.a(this.i);
            }

            this.k.a(this);
        } else if (this.w) {
            this.w = false;
            if (var1 && var3 instanceof bjq) {
                bnd var4 = ((bjq)var3).a();
                var4.a = this.z.a;
                var4.b = this.z.b;
                var4.b(this.z.d());
                this.i.b();
                this.h.a(this.i);
            }

            this.k.a(this);
        }
    }

    @Override
    protected void a(char var1, int var2) {
        int var3 = this.h.k();
        bds var4 = var3 < 0 ? null : this.h.b(var3);
        if (var2 == 63) {
            this.q();
        } else {
            if (var3 >= 0) {
                if (var2 == 200) {
                    if (n()) {
                        if (var3 > 0 && var4 instanceof bjq) {
                            this.i.a(var3, var3 - 1);
                            this.a(this.h.k() - 1);
                            this.h.f(-this.h.j());
                            this.h.a(this.i);
                        }
                    } else if (var3 > 0) {
                        this.a(this.h.k() - 1);
                        this.h.f(-this.h.j());
                        if (this.h.b(this.h.k()) instanceof bjo) {
                            if (this.h.k() > 0) {
                                this.a(this.h.b() - 1);
                                this.h.f(-this.h.j());
                            } else {
                                this.a(-1);
                            }
                        }
                    } else {
                        this.a(-1);
                    }
                } else if (var2 == 208) {
                    if (n()) {
                        if (var3 < this.i.c() - 1) {
                            this.i.a(var3, var3 + 1);
                            this.a(var3 + 1);
                            this.h.f(this.h.j());
                            this.h.a(this.i);
                        }
                    } else if (var3 < this.h.b()) {
                        this.a(this.h.k() + 1);
                        this.h.f(this.h.j());
                        if (this.h.b(this.h.k()) instanceof bjo) {
                            if (this.h.k() < this.h.b() - 1) {
                                this.a(this.h.b() + 1);
                                this.h.f(this.h.j());
                            } else {
                                this.a(-1);
                            }
                        }
                    } else {
                        this.a(-1);
                    }
                } else if (var2 != 28 && var2 != 156) {
                    super.a(var1, var2);
                } else {
                    this.a((bdj)this.n.get(2));
                }
            } else {
                super.a(var1, var2);
            }
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.y = null;
        this.s_();
        this.h.a(var1, var2, (float)var3);
        this.a(this.q, bxe.a("multiplayer.title"), this.l / 2, 20, 16777215);
        super.a(var1, var2, var3);
        if (this.y != null) {
            this.a(Lists.newArrayList(Splitter.on("\n").split(this.y)), var1, var2);
        }
    }

    public void h() {
        bds var1 = this.h.k() < 0 ? null : this.h.b(this.h.k());
        if (var1 instanceof bjq) {
            this.a(((bjq)var1).a());
        } else if (var1 instanceof bjp) {
            byr var2 = ((bjp)var1).a();
            this.a(new bnd(var2.a(), var2.b()));
        }
    }

    private void a(bnd var1) {
        this.k.a(new bed(this, this.k, var1));
    }

    public void a(int var1) {
        this.h.c(var1);
        bds var2 = var1 < 0 ? null : this.h.b(var1);
        this.s.l = false;
        this.r.l = false;
        this.t.l = false;
        if (var2 != null && !(var2 instanceof bjo)) {
            this.s.l = true;
            if (var2 instanceof bjq) {
                this.r.l = true;
                this.t.l = true;
            }
        }
    }

    public bnf i() {
        return this.f;
    }

    public void a(String var1) {
        this.y = var1;
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        this.h.a(var1, var2, var3);
    }

    @Override
    protected void b(int var1, int var2, int var3) {
        super.b(var1, var2, var3);
        this.h.b(var1, var2, var3);
    }

    public bne p() {
        return this.i;
    }
}

