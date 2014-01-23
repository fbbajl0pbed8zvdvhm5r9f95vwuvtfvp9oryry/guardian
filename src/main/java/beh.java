import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class beh extends bfc {
    private bfc f;
    private bdl g;
    private bdl h;
    private String i;
    private String r = "survival";
    private boolean s = true;
    private boolean t;
    private boolean u;
    private boolean v;
    private boolean w;
    private boolean x;
    private boolean y;
    private bdj z;
    private bdj A;
    private bdj B;
    private bdj C;
    private bdj D;
    private bdj E;
    private bdj F;
    private String G;
    private String H;
    private String I;
    private String J;
    private int K;
    public String a = "";
    private static final String[] L = new String[]{
        "CON",
        "COM",
        "PRN",
        "AUX",
        "CLOCK$",
        "NUL",
        "COM1",
        "COM2",
        "COM3",
        "COM4",
        "COM5",
        "COM6",
        "COM7",
        "COM8",
        "COM9",
        "LPT1",
        "LPT2",
        "LPT3",
        "LPT4",
        "LPT5",
        "LPT6",
        "LPT7",
        "LPT8",
        "LPT9"
    };

    public beh(bfc var1) {
        this.f = var1;
        this.I = "";
        this.J = bxe.a("selectWorld.newWorld");
    }

    @Override
    public void c() {
        this.g.a();
        this.h.a();
    }

    @Override
    public void t_() {
        Keyboard.enableRepeatEvents(true);
        this.n.clear();
        this.n.add(new bdj(0, this.l / 2 - 155, this.m - 28, 150, 20, bxe.a("selectWorld.create")));
        this.n.add(new bdj(1, this.l / 2 + 5, this.m - 28, 150, 20, bxe.a("gui.cancel")));
        this.n.add(this.z = new bdj(2, this.l / 2 - 75, 115, 150, 20, bxe.a("selectWorld.gameMode")));
        this.n.add(this.A = new bdj(3, this.l / 2 - 75, 187, 150, 20, bxe.a("selectWorld.moreWorldOptions")));
        this.n.add(this.B = new bdj(4, this.l / 2 - 155, 100, 150, 20, bxe.a("selectWorld.mapFeatures")));
        this.B.m = false;
        this.n.add(this.C = new bdj(7, this.l / 2 + 5, 151, 150, 20, bxe.a("selectWorld.bonusItems")));
        this.C.m = false;
        this.n.add(this.D = new bdj(5, this.l / 2 + 5, 100, 150, 20, bxe.a("selectWorld.mapType")));
        this.D.m = false;
        this.n.add(this.E = new bdj(6, this.l / 2 - 155, 151, 150, 20, bxe.a("selectWorld.allowCommands")));
        this.E.m = false;
        this.n.add(this.F = new bdj(8, this.l / 2 + 5, 120, 150, 20, bxe.a("selectWorld.customizeType")));
        this.F.m = false;
        this.g = new bdl(this.q, this.l / 2 - 100, 60, 200, 20);
        this.g.b(true);
        this.g.a(this.J);
        this.h = new bdl(this.q, this.l / 2 - 100, 60, 200, 20);
        this.h.a(this.I);
        this.a(this.y);
        this.g();
        this.h();
    }

    private void g() {
        this.i = this.g.b().trim();

        for (char var4 : r.a) {
            this.i = this.i.replace(var4, '_');
        }

        if (py.a(this.i)) {
            this.i = "World";
        }

        this.i = a(this.k.d(), this.i);
    }

    private void h() {
        this.z.j = bxe.a("selectWorld.gameMode") + ": " + bxe.a("selectWorld.gameMode." + this.r);
        this.G = bxe.a("selectWorld.gameMode." + this.r + ".line1");
        this.H = bxe.a("selectWorld.gameMode." + this.r + ".line2");
        this.B.j = bxe.a("selectWorld.mapFeatures") + " ";
        if (this.s) {
            this.B.j = this.B.j + bxe.a("options.on");
        } else {
            this.B.j = this.B.j + bxe.a("options.off");
        }

        this.C.j = bxe.a("selectWorld.bonusItems") + " ";
        if (this.v && !this.w) {
            this.C.j = this.C.j + bxe.a("options.on");
        } else {
            this.C.j = this.C.j + bxe.a("options.off");
        }

        this.D.j = bxe.a("selectWorld.mapType") + " " + bxe.a(ahx.a[this.K].b());
        this.E.j = bxe.a("selectWorld.allowCommands") + " ";
        if (this.t && !this.w) {
            this.E.j = this.E.j + bxe.a("options.on");
        } else {
            this.E.j = this.E.j + bxe.a("options.off");
        }
    }

    public static String a(ban var0, String var1) {
        var1 = var1.replaceAll("[\\./\"]", "_");

        for (String var5 : L) {
            if (var1.equalsIgnoreCase(var5)) {
                var1 = "_" + var1 + "_";
            }
        }

        while (var0.c(var1) != null) {
            var1 = var1 + "-";
        }

        return var1;
    }

    @Override
    public void b() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void a(bdj var1) {
        if (var1.l) {
            if (var1.k == 1) {
                this.k.a(this.f);
            } else if (var1.k == 0) {
                this.k.a((bfc)null);
                if (this.x) {
                    return;
                }

                this.x = true;
                long var2 = new Random().nextLong();
                String var4 = this.h.b();
                if (!py.a(var4)) {
                    try {
                        long var5 = Long.parseLong(var4);
                        if (var5 != 0L) {
                            var2 = var5;
                        }
                    } catch (NumberFormatException var7) {
                        var2 = var4.hashCode();
                    }
                }

                ahv var8 = ahv.a(this.r);
                ahu var6 = new ahu(var2, var8, this.s, this.w, ahx.a[this.K]);
                var6.a(this.a);
                if (this.v && !this.w) {
                    var6.a();
                }

                if (this.t && !this.w) {
                    var6.b();
                }

                this.k.a(this.i, this.g.b().trim(), var6);
            } else if (var1.k == 3) {
                this.i();
            } else if (var1.k == 2) {
                if (this.r.equals("survival")) {
                    if (!this.u) {
                        this.t = false;
                    }

                    this.w = false;
                    this.r = "hardcore";
                    this.w = true;
                    this.E.l = false;
                    this.C.l = false;
                    this.h();
                } else if (this.r.equals("hardcore")) {
                    if (!this.u) {
                        this.t = true;
                    }

                    this.w = false;
                    this.r = "creative";
                    this.h();
                    this.w = false;
                    this.E.l = true;
                    this.C.l = true;
                } else {
                    if (!this.u) {
                        this.t = false;
                    }

                    this.r = "survival";
                    this.h();
                    this.E.l = true;
                    this.C.l = true;
                    this.w = false;
                }

                this.h();
            } else if (var1.k == 4) {
                this.s = !this.s;
                this.h();
            } else if (var1.k == 7) {
                this.v = !this.v;
                this.h();
            } else if (var1.k == 5) {
                this.K++;
                if (this.K >= ahx.a.length) {
                    this.K = 0;
                }

                while (ahx.a[this.K] == null || !ahx.a[this.K].e()) {
                    this.K++;
                    if (this.K >= ahx.a.length) {
                        this.K = 0;
                    }
                }

                this.a = "";
                this.h();
                this.a(this.y);
            } else if (var1.k == 6) {
                this.u = true;
                this.t = !this.t;
                this.h();
            } else if (var1.k == 8) {
                this.k.a(new bef(this, this.a));
            }
        }
    }

    private void i() {
        this.a(!this.y);
    }

    private void a(boolean var1) {
        this.y = var1;
        this.z.m = !this.y;
        this.B.m = this.y;
        this.C.m = this.y;
        this.D.m = this.y;
        this.E.m = this.y;
        this.F.m = this.y && ahx.a[this.K] == ahx.c;
        if (this.y) {
            this.A.j = bxe.a("gui.done");
        } else {
            this.A.j = bxe.a("selectWorld.moreWorldOptions");
        }
    }

    @Override
    protected void a(char var1, int var2) {
        if (this.g.l() && !this.y) {
            this.g.a(var1, var2);
            this.J = this.g.b();
        } else if (this.h.l() && this.y) {
            this.h.a(var1, var2);
            this.I = this.h.b();
        }

        if (var2 == 28 || var2 == 156) {
            this.a((bdj)this.n.get(0));
        }

        ((bdj)this.n.get(0)).l = this.g.b().length() > 0;
        this.g();
    }

    @Override
    protected void a(int var1, int var2, int var3) {
        super.a(var1, var2, var3);
        if (this.y) {
            this.h.a(var1, var2, var3);
        } else {
            this.g.a(var1, var2, var3);
        }
    }

    @Override
    public void a(int var1, int var2, float var3) {
        this.s_();
        this.a(this.q, bxe.a("selectWorld.create"), this.l / 2, 20, -1);
        if (this.y) {
            this.b(this.q, bxe.a("selectWorld.enterSeed"), this.l / 2 - 100, 47, -6250336);
            this.b(this.q, bxe.a("selectWorld.seedInfo"), this.l / 2 - 100, 85, -6250336);
            this.b(this.q, bxe.a("selectWorld.mapFeatures.info"), this.l / 2 - 150, 122, -6250336);
            this.b(this.q, bxe.a("selectWorld.allowCommands.info"), this.l / 2 - 150, 172, -6250336);
            this.h.f();
            if (ahx.a[this.K].h()) {
                this.q.a(bxe.a(ahx.a[this.K].c()), this.D.h + 2, this.D.i + 22, this.D.b(), 10526880);
            }
        } else {
            this.b(this.q, bxe.a("selectWorld.enterName"), this.l / 2 - 100, 47, -6250336);
            this.b(this.q, bxe.a("selectWorld.resultFolder") + " " + this.i, this.l / 2 - 100, 85, -6250336);
            this.g.f();
            this.b(this.q, this.G, this.l / 2 - 100, 137, -6250336);
            this.b(this.q, this.H, this.l / 2 - 100, 149, -6250336);
        }

        super.a(var1, var2, var3);
    }

    public void a(bab var1) {
        this.J = bxe.a("selectWorld.newWorld.copyOf", var1.k());
        this.I = var1.b() + "";
        this.K = var1.u().g();
        this.a = var1.A();
        this.s = var1.s();
        this.t = var1.v();
        if (var1.t()) {
            this.r = "hardcore";
        } else if (var1.r().e()) {
            this.r = "survival";
        } else if (var1.r().d()) {
            this.r = "creative";
        }
    }
}

