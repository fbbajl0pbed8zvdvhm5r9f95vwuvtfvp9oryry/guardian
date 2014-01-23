import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class yw extends rr implements agw, yv {
    private int bs;
    private boolean bt;
    private boolean bu;
    vy br;
    private zh bv;
    private agy bw;
    private int bx;
    private boolean by;
    private boolean bz;
    private int bA;
    private String bB;
    private int bC;
    private int bD;
    private boolean bE;
    private boolean bF;
    private rb bG = new rb("Items", false, 8);
    private static final zc[][][][] bH = new zc[][][][]{
        {
                {
                        {new yx(adp.O, new zd(18, 22)), new yx(adp.bG, new zd(15, 19)), new yx(adp.bF, new zd(15, 19)), new zb(adp.P, new zd(-4, -2))},
                        {new yx(adm.a(ajz.aK), new zd(8, 13)), new zb(adp.bO, new zd(-3, -2))},
                        {new yx(adm.a(ajz.ba), new zd(7, 12)), new zb(adp.e, new zd(-5, -7))},
                        {new zb(adp.aX, new zd(-6, -10)), new zb(adp.aU, new zd(1, 1))}
                },
                {
                        {new yx(adp.F, new zd(15, 20)), new yx(adp.h, new zd(16, 24)), new za(adp.aP, new zd(6, 6), adp.aQ, new zd(6, 6))},
                        {new yz(adp.aM, new zd(7, 8))}
                },
                {
                        {new yx(adm.a(ajz.L), new zd(16, 22)), new zb(adp.aZ, new zd(3, 4))},
                        {
                                new zb(new ado(adm.a(ajz.L), 1, 0), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 1), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 2), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 3), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 4), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 5), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 6), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 7), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 8), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 9), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 10), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 11), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 12), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 13), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 14), new zd(1, 2)),
                                new zb(new ado(adm.a(ajz.L), 1, 15), new zd(1, 2))
                        }
                },
                {
                        {new yx(adp.F, new zd(15, 20)), new zb(adp.g, new zd(-12, -8))},
                        {new zb(adp.f, new zd(2, 3)), new za(adm.a(ajz.n), new zd(10, 10), adp.ak, new zd(6, 10))}
                }
        },
        {
                {
                        {new yx(adp.aF, new zd(24, 36)), new yy()},
                        {new yx(adp.aG, new zd(8, 10)), new zb(adp.aL, new zd(10, 12)), new zb(adm.a(ajz.X), new zd(3, 4))},
                        {new yx(adp.bB, new zd(2, 2)), new zb(adp.aN, new zd(10, 12)), new zb(adm.a(ajz.w), new zd(-5, -3))},
                        {new yy()},
                        {new yy()},
                        {new zb(adp.cb, new zd(20, 22))}
                }
        },
        {
                {
                        {new yx(adp.bh, new zd(36, 40)), new yx(adp.k, new zd(8, 10))},
                        {new zb(adp.ax, new zd(-4, -1)), new zb(new ado(adp.aR, 1, 4), new zd(-2, -1))},
                        {new zb(adp.bv, new zd(7, 11)), new zb(adm.a(ajz.aN), new zd(-3, -1))}
                }
        },
        {
                {
                        {new yx(adp.h, new zd(16, 24)), new zb(adp.Y, new zd(4, 6))},
                        {new yx(adp.j, new zd(7, 9)), new zb(adp.Z, new zd(10, 14))},
                        {new yx(adp.i, new zd(3, 4)), new yz(adp.ad, new zd(16, 19))},
                        {new zb(adp.X, new zd(5, 7)), new zb(adp.W, new zd(9, 11)), new zb(adp.U, new zd(5, 7)), new zb(adp.V, new zd(11, 15))}
                },
                {
                        {new yx(adp.h, new zd(16, 24)), new zb(adp.c, new zd(6, 8))},
                        {new yx(adp.j, new zd(7, 9)), new yz(adp.l, new zd(9, 10))},
                        {new yx(adp.i, new zd(3, 4)), new yz(adp.u, new zd(12, 15)), new yz(adp.x, new zd(9, 12))}
                },
                {
                        {new yx(adp.h, new zd(16, 24)), new yz(adp.a, new zd(5, 7))},
                        {new yx(adp.j, new zd(7, 9)), new yz(adp.b, new zd(9, 11))},
                        {new yx(adp.i, new zd(3, 4)), new yz(adp.w, new zd(12, 15))}
                }
        },
        {
                {
                        {new yx(adp.al, new zd(14, 18)), new yx(adp.bf, new zd(14, 18))},
                        {new yx(adp.h, new zd(16, 24)), new zb(adp.am, new zd(-7, -5)), new zb(adp.bg, new zd(-8, -6))}
                },
                {{new yx(adp.aA, new zd(9, 12)), new zb(adp.S, new zd(2, 4))}, {new yz(adp.R, new zd(7, 12))}, {new zb(adp.av, new zd(8, 10))}}
        }
    };

    public yw(ahn var1) {
        this(var1, 0);
    }

    public yw(ahn var1, int var2) {
        super(var1);
        this.r(var2);
        this.a((float)0.6F, 1.8F);
        this.o().b(true);
        this.o().a(true);
        this.e.a(0, new ub(this));
        this.e.a(1, new ts(this, yr.class, 8.0F, 0.6, 0.6));
        this.e.a(1, new vj(this));
        this.e.a(1, new ul(this));
        this.e.a(2, new uo(this));
        this.e.a(3, new vc(this));
        this.e.a(4, new uw(this, true));
        this.e.a(5, new ur(this, 0.6));
        this.e.a(6, new um(this));
        this.e.a(7, new vh(this));
        this.e.a(9, new ui(this, zh.class, 3.0F, 1.0F));
        this.e.a(9, new vk(this));
        this.e.a(9, new va(this, 0.6));
        this.e.a(10, new uk(this, ss.class, 8.0F));
        this.h(true);
    }

    private void ck() {
        if (!this.bF) {
            this.bF = true;
            if (this.g()) {
                this.e.a(8, new uy(this, 0.32));
            }

            if (this.ca() == 0) {
                this.e.a(6, new uh(this, 0.6));
            }
        }
    }

    @Override
    protected void f() {
        if (this.ca() == 0) {
            this.e.a(8, new uh(this, 0.6));
        }

        super.f();
    }

    @Override
    protected void aF() {
        super.aF();
        this.a(yk.d).a(0.5);
    }

    @Override
    public boolean bn() {
        return true;
    }

    @Override
    protected void bs() {
        if (--this.bs <= 0) {
            cw var1 = new cw(this);
            this.o.ae().a(var1);
            this.bs = 70 + this.Z.nextInt(50);
            this.br = this.o.ae().a(var1, 32);
            if (this.br == null) {
                this.bY();
            } else {
                cw var2 = this.br.a();
                this.a(var2, (int)(this.br.b() * 1.0F));
                if (this.bE) {
                    this.bE = false;
                    this.br.b(5);
                }
            }
        }

        if (!this.cd() && this.bx > 0) {
            this.bx--;
            if (this.bx <= 0) {
                if (this.by) {
                    for (agx var4 : this.bw) {
                        if (var4.h()) {
                            var4.a(this.Z.nextInt(6) + this.Z.nextInt(6) + 2);
                        }
                    }

                    this.cl();
                    this.by = false;
                    if (this.br != null && this.bB != null) {
                        this.o.a(this, (byte)14);
                        this.br.a(this.bB, 1);
                    }
                }

                this.c(new rq(rp.l.H, 200, 0));
            }
        }

        super.bs();
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        boolean var3 = var2 != null && var2.b() == adp.bx;
        if (!var3 && this.aa() && !this.cd() && !this.g()) {
            if (!this.o.C) {
                this.a_(var1);
                var1.a(this);
            }

            return true;
        } else {
            return super.a(var1);
        }
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, Integer.valueOf(0));
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Profession", this.ca());
        var1.a("Riches", this.bA);
        var1.a("Career", this.bC);
        var1.a("CareerLevel", this.bD);
        var1.a("Willing", this.bz);
        if (this.bw != null) {
            var1.a("Offers", this.bw.a());
        }

        ei var2 = new ei();

        for (int var3 = 0; var3 < this.bG.k_(); var3++) {
            ado var4 = this.bG.a(var3);
            if (var4 != null) {
                var2.a(var4.b(new ea()));
            }
        }

        var1.a("Inventory", var2);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.r(var1.f("Profession"));
        this.bA = var1.f("Riches");
        this.bC = var1.f("Career");
        this.bD = var1.f("CareerLevel");
        this.bz = var1.n("Willing");
        if (var1.b("Offers", 10)) {
            ea var2 = var1.m("Offers");
            this.bw = new agy(var2);
        }

        ei var5 = var1.c("Inventory", 10);

        for (int var3 = 0; var3 < var5.c(); var3++) {
            ado var4 = ado.a(var5.b(var3));
            if (var4 != null) {
                this.bG.a(var4);
            }
        }

        this.ck();
    }

    @Override
    protected boolean x() {
        return false;
    }

    @Override
    protected String v() {
        return this.cd() ? "mob.villager.haggle" : "mob.villager.idle";
    }

    @Override
    protected String aV() {
        return "mob.villager.hit";
    }

    @Override
    protected String aW() {
        return "mob.villager.death";
    }

    public void r(int var1) {
        this.af.b(16, var1);
    }

    public int ca() {
        return this.af.c(16) % 5;
    }

    public boolean cb() {
        return this.bt;
    }

    public void i(boolean var1) {
        this.bt = var1;
    }

    public void j(boolean var1) {
        this.bu = var1;
    }

    public boolean cc() {
        return this.bu;
    }

    @Override
    public void b(sr var1) {
        super.b(var1);
        if (this.br != null && var1 != null) {
            this.br.a(var1);
            if (var1 instanceof zh) {
                byte var2 = -1;
                if (this.g()) {
                    var2 = -3;
                }

                this.br.a(var1.b_(), var2);
                if (this.aa()) {
                    this.o.a(this, (byte)13);
                }
            }
        }
    }

    @Override
    public void a(ri var1) {
        if (this.br != null) {
            ru var2 = var1.j();
            if (var2 != null) {
                if (var2 instanceof zh) {
                    this.br.a(var2.b_(), -2);
                } else if (var2 instanceof yc) {
                    this.br.h();
                }
            } else if (var2 == null) {
                zh var3 = this.o.a(this, 16.0);
                if (var3 != null) {
                    this.br.h();
                }
            }
        }

        super.a(var1);
    }

    @Override
    public void a_(zh var1) {
        this.bv = var1;
    }

    @Override
    public zh n_() {
        return this.bv;
    }

    public boolean cd() {
        return this.bv != null;
    }

    public boolean k(boolean var1) {
        if (!this.bz && var1 && this.cg()) {
            boolean var2 = false;

            for (int var3 = 0; var3 < this.bG.k_(); var3++) {
                ado var4 = this.bG.a(var3);
                if (var4 != null) {
                    if (var4.b() == adp.P && var4.b >= 3) {
                        var2 = true;
                        this.bG.a(var3, 3);
                    } else if ((var4.b() == adp.bG || var4.b() == adp.bF) && var4.b >= 12) {
                        var2 = true;
                        this.bG.a(var3, 12);
                    }
                }

                if (var2) {
                    this.o.a(this, (byte)18);
                    this.bz = true;
                    System.out.println("consumed food in order to expand village");
                    break;
                }
            }
        }

        return this.bz;
    }

    public void l(boolean var1) {
        this.bz = var1;
    }

    @Override
    public void a(agx var1) {
        var1.g();
        this.a_ = -this.s();
        this.a("mob.villager.yes", (float)this.bi(), this.bj());
        int var2 = 3 + this.Z.nextInt(4);
        if (var1.e() == 1 || this.Z.nextInt(5) == 0) {
            this.bx = 40;
            this.by = true;
            this.bz = true;
            if (this.bv != null) {
                this.bB = this.bv.b_();
            } else {
                this.bB = null;
            }

            var2 += 5;
        }

        if (var1.a().b() == adp.bC) {
            this.bA = this.bA + var1.a().b;
        }

        this.o.d(new sm(this.o, this.s, this.t + 0.5, this.u, var2));
    }

    @Override
    public void a_(ado var1) {
        if (!this.o.C && this.a_ > -this.s() + 20) {
            this.a_ = -this.s();
            if (var1 != null) {
                this.a("mob.villager.yes", (float)this.bi(), this.bj());
            } else {
                this.a("mob.villager.no", (float)this.bi(), this.bj());
            }
        }
    }

    @Override
    public agy b(zh var1) {
        if (this.bw == null) {
            this.cl();
        }

        return this.bw;
    }

    private void cl() {
        zc[][][] var1 = bH[this.ca()];
        if (this.bC != 0 && this.bD != 0) {
            this.bD++;
        } else {
            this.bC = this.Z.nextInt(var1.length) + 1;
            this.bD = 1;
        }

        if (this.bw == null) {
            this.bw = new agy();
        }

        int var2 = this.bC - 1;
        int var3 = this.bD - 1;
        zc[][] var4 = var1[var2];
        if (var3 < var4.length) {
            zc[] var5 = var4[var3];

            for (zc var9 : var5) {
                var9.a(this.bw, this.Z);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(agy var1) {
    }

    @Override
    public fv c_() {
        String var1 = this.bH();
        if (var1 != null && var1.length() > 0) {
            return new gc(var1);
        }

        if (this.bw == null) {
            this.cl();
        }

        String var2 = null;
        switch (this.ca()) {
            case 0:
                if (this.bC == 1) {
                    var2 = "farmer";
                } else if (this.bC == 2) {
                    var2 = "fisherman";
                } else if (this.bC == 3) {
                    var2 = "shepherd";
                } else if (this.bC == 4) {
                    var2 = "fletcher";
                }
                break;
            case 1:
                var2 = "librarian";
                break;
            case 2:
                var2 = "cleric";
                break;
            case 3:
                if (this.bC == 1) {
                    var2 = "armor";
                } else if (this.bC == 2) {
                    var2 = "weapon";
                } else if (this.bC == 3) {
                    var2 = "tool";
                }
                break;
            case 4:
                if (this.bC == 1) {
                    var2 = "butcher";
                } else if (this.bC == 2) {
                    var2 = "leather";
                }
        }

        if (var2 != null) {
            gd var3 = new gd("entity.Villager." + var2);
            var3.b().a(this.aE());
            var3.b().a(this.aB().toString());
            return var3;
        } else {
            return super.c_();
        }
    }

    @Override
    public su a(su var1) {
        var1 = super.a(var1);
        this.r(this.o.r.nextInt(5));
        this.ck();
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 12) {
            this.b("heart");
        } else if (var1 == 13) {
            this.b("angryVillager");
        } else if (var1 == 14) {
            this.b("happyVillager");
        } else {
            super.a(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    private void b(String var1) {
        for (int var2 = 0; var2 < 5; var2++) {
            double var3 = this.Z.nextGaussian() * 0.02;
            double var5 = this.Z.nextGaussian() * 0.02;
            double var7 = this.Z.nextGaussian() * 0.02;
            this.o
                .a(
                    var1,
                    this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                    this.t + 1.0 + this.Z.nextFloat() * this.N,
                    this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                    var3,
                    var5,
                    var7
                );
        }
    }

    public void ce() {
        this.bE = true;
    }

    public yw b(rr var1) {
        yw var2 = new yw(this.o);
        var2.a((su)null);
        return var2;
    }

    @Override
    public boolean bN() {
        return false;
    }

    @Override
    public void a(xg var1) {
        if (!this.o.C) {
            yq var2 = new yq(this.o);
            var2.b(this.s, this.t, this.u, this.y, this.z);
            var2.a((su)null);
            this.o.d(var2);
            this.E();
        }
    }

    public rb cf() {
        return this.bG;
    }

    @Override
    protected void a(xj var1) {
        ado var2 = var1.f();
        adm var3 = var2.b();
        if (this.a(var3)) {
            ado var4 = this.bG.a(var2);
            if (var4 == null) {
                var1.E();
            } else {
                var2.b = var4.b;
            }
        }
    }

    private boolean a(adm var1) {
        return var1 == adp.P || var1 == adp.bG || var1 == adp.bF || var1 == adp.O || var1 == adp.N;
    }

    public boolean cg() {
        return this.s(1);
    }

    public boolean ch() {
        return this.s(2);
    }

    public boolean ci() {
        boolean var1 = this.ca() == 0;
        return var1 ? !this.s(5) : !this.s(1);
    }

    private boolean s(int var1) {
        boolean var2 = this.ca() == 0;

        for (int var3 = 0; var3 < this.bG.k_(); var3++) {
            ado var4 = this.bG.a(var3);
            if (var4 != null) {
                if (var4.b() == adp.P && var4.b >= 3 * var1 || var4.b() == adp.bG && var4.b >= 12 * var1 || var4.b() == adp.bF && var4.b >= 12 * var1) {
                    return true;
                }

                if (var2 && var4.b() == adp.O && var4.b >= 9 * var1) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean cj() {
        for (int var1 = 0; var1 < this.bG.k_(); var1++) {
            ado var2 = this.bG.a(var1);
            if (var2 != null && (var2.b() == adp.N || var2.b() == adp.bG || var2.b() == adp.bF)) {
                return true;
            }
        }

        return false;
    }
}

