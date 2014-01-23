import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bdl extends bde {
    private final bdc a;
    private final int f;
    private final int g;
    private final int h;
    private final int i;
    private String j = "";
    private int k = 32;
    private int l;
    private boolean m = true;
    private boolean n = true;
    private boolean o;
    private boolean p = true;
    private int q;
    private int r;
    private int s;
    private int t = 14737632;
    private int u = 7368816;
    private boolean v = true;

    public bdl(bdc var1, int var2, int var3, int var4, int var5) {
        this.a = var1;
        this.f = var2;
        this.g = var3;
        this.h = var4;
        this.i = var5;
    }

    public void a() {
        this.l++;
    }

    public void a(String var1) {
        if (var1.length() > this.k) {
            this.j = var1.substring(0, this.k);
        } else {
            this.j = var1;
        }

        this.e();
    }

    public String b() {
        return this.j;
    }

    public String c() {
        int var1 = this.r < this.s ? this.r : this.s;
        int var2 = this.r < this.s ? this.s : this.r;
        return this.j.substring(var1, var2);
    }

    public void b(String var1) {
        String var2 = "";
        String var3 = r.a(var1);
        int var4 = this.r < this.s ? this.r : this.s;
        int var5 = this.r < this.s ? this.s : this.r;
        int var6 = this.k - this.j.length() - (var4 - this.s);
        int var7 = 0;
        if (this.j.length() > 0) {
            var2 = var2 + this.j.substring(0, var4);
        }

        if (var6 < var3.length()) {
            var2 = var2 + var3.substring(0, var6);
            var7 = var6;
        } else {
            var2 = var2 + var3;
            var7 = var3.length();
        }

        if (this.j.length() > 0 && var5 < this.j.length()) {
            var2 = var2 + this.j.substring(var5);
        }

        this.j = var2;
        this.d(var4 - this.s + var7);
    }

    public void a(int var1) {
        if (this.j.length() != 0) {
            if (this.s != this.r) {
                this.b("");
            } else {
                this.b(this.c(var1) - this.r);
            }
        }
    }

    public void b(int var1) {
        if (this.j.length() != 0) {
            if (this.s != this.r) {
                this.b("");
            } else {
                boolean var2 = var1 < 0;
                int var3 = var2 ? this.r + var1 : this.r;
                int var4 = var2 ? this.r : this.r + var1;
                String var5 = "";
                if (var3 >= 0) {
                    var5 = this.j.substring(0, var3);
                }

                if (var4 < this.j.length()) {
                    var5 = var5 + this.j.substring(var4);
                }

                this.j = var5;
                if (var2) {
                    this.d(var1);
                }
            }
        }
    }

    public int c(int var1) {
        return this.a(var1, this.h());
    }

    public int a(int var1, int var2) {
        return this.a(var1, var2, true);
    }

    public int a(int var1, int var2, boolean var3) {
        int var4 = var2;
        boolean var5 = var1 < 0;
        int var6 = Math.abs(var1);

        for (int var7 = 0; var7 < var6; var7++) {
            if (!var5) {
                int var8 = this.j.length();
                var4 = this.j.indexOf(32, var4);
                if (var4 == -1) {
                    var4 = var8;
                } else {
                    while (var3 && var4 < var8 && this.j.charAt(var4) == ' ') {
                        var4++;
                    }
                }
            } else {
                while (var3 && var4 > 0 && this.j.charAt(var4 - 1) == ' ') {
                    var4--;
                }

                while (var4 > 0 && this.j.charAt(var4 - 1) != ' ') {
                    var4--;
                }
            }
        }

        return var4;
    }

    public void d(int var1) {
        this.e(this.s + var1);
    }

    public void e(int var1) {
        this.r = var1;
        int var2 = this.j.length();
        if (this.r < 0) {
            this.r = 0;
        }

        if (this.r > var2) {
            this.r = var2;
        }

        this.i(this.r);
    }

    public void d() {
        this.e(0);
    }

    public void e() {
        this.e(this.j.length());
    }

    public boolean a(char var1, int var2) {
        if (!this.o) {
            return false;
        }

        switch (var1) {
            case '\u0001':
                this.e();
                this.i(0);
                return true;
            case '\u0003':
                bfc.d(this.c());
                return true;
            case '\u0016':
                if (this.p) {
                    this.b(bfc.j());
                }

                return true;
            case '\u0018':
                bfc.d(this.c());
                if (this.p) {
                    this.b("");
                }

                return true;
            default:
                switch (var2) {
                    case 14:
                        if (bfc.m()) {
                            if (this.p) {
                                this.a(-1);
                            }
                        } else if (this.p) {
                            this.b(-1);
                        }

                        return true;
                    case 199:
                        if (bfc.n()) {
                            this.i(0);
                        } else {
                            this.d();
                        }

                        return true;
                    case 203:
                        if (bfc.n()) {
                            if (bfc.m()) {
                                this.i(this.a(-1, this.n()));
                            } else {
                                this.i(this.n() - 1);
                            }
                        } else if (bfc.m()) {
                            this.e(this.c(-1));
                        } else {
                            this.d(-1);
                        }

                        return true;
                    case 205:
                        if (bfc.n()) {
                            if (bfc.m()) {
                                this.i(this.a(1, this.n()));
                            } else {
                                this.i(this.n() + 1);
                            }
                        } else if (bfc.m()) {
                            this.e(this.c(1));
                        } else {
                            this.d(1);
                        }

                        return true;
                    case 207:
                        if (bfc.n()) {
                            this.i(this.j.length());
                        } else {
                            this.e();
                        }

                        return true;
                    case 211:
                        if (bfc.m()) {
                            if (this.p) {
                                this.a(1);
                            }
                        } else if (this.p) {
                            this.b(1);
                        }

                        return true;
                    default:
                        if (r.a(var1)) {
                            if (this.p) {
                                this.b(Character.toString(var1));
                            }

                            return true;
                        } else {
                            return false;
                        }
                }
        }
    }

    public void a(int var1, int var2, int var3) {
        boolean var4 = var1 >= this.f && var1 < this.f + this.h && var2 >= this.g && var2 < this.g + this.i;
        if (this.n) {
            this.b(var4);
        }

        if (this.o && var4 && var3 == 0) {
            int var5 = var1 - this.f;
            if (this.m) {
                var5 -= 4;
            }

            String var6 = this.a.a(this.j.substring(this.q), this.o());
            this.e(this.a.a(var6, var5).length() + this.q);
        }
    }

    public void f() {
        if (this.q()) {
            if (this.i()) {
                a(this.f - 1, this.g - 1, this.f + this.h + 1, this.g + this.i + 1, -6250336);
                a(this.f, this.g, this.f + this.h, this.g + this.i, -16777216);
            }

            int var1 = this.p ? this.t : this.u;
            int var2 = this.r - this.q;
            int var3 = this.s - this.q;
            String var4 = this.a.a(this.j.substring(this.q), this.o());
            boolean var5 = var2 >= 0 && var2 <= var4.length();
            boolean var6 = this.o && this.l / 6 % 2 == 0 && var5;
            int var7 = this.m ? this.f + 4 : this.f;
            int var8 = this.m ? this.g + (this.i - 8) / 2 : this.g;
            int var9 = var7;
            if (var3 > var4.length()) {
                var3 = var4.length();
            }

            if (var4.length() > 0) {
                String var10 = var5 ? var4.substring(0, var2) : var4;
                var9 = this.a.a(var10, var9, var8, var1);
            }

            boolean var14 = this.r < this.j.length() || this.j.length() >= this.g();
            int var11 = var9;
            if (!var5) {
                var11 = var2 > 0 ? var7 + this.h : var7;
            } else if (var14) {
                var11--;
                var9--;
            }

            if (var4.length() > 0 && var5 && var2 < var4.length()) {
                var9 = this.a.a(var4.substring(var2), var9, var8, var1);
            }

            if (var6) {
                if (var14) {
                    bde.a(var11, var8 - 1, var11 + 1, var8 + 1 + this.a.a, -3092272);
                } else {
                    this.a.a("_", var11, var8, var1);
                }
            }

            if (var3 != var2) {
                int var12 = var7 + this.a.a(var4.substring(0, var3));
                this.c(var11, var8 - 1, var12 - 1, var8 + 1 + this.a.a);
            }
        }
    }

    private void c(int var1, int var2, int var3, int var4) {
        if (var1 < var3) {
            int var5 = var1;
            var1 = var3;
            var3 = var5;
        }

        if (var2 < var4) {
            int var6 = var2;
            var2 = var4;
            var4 = var6;
        }

        if (var3 > this.f + this.h) {
            var3 = this.f + this.h;
        }

        if (var1 > this.f + this.h) {
            var1 = this.f + this.h;
        }

        bpw var7 = bpw.a;
        GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
        GL11.glDisable(3553);
        GL11.glEnable(3058);
        GL11.glLogicOp(5387);
        var7.b();
        var7.a(var1, var4, 0.0);
        var7.a(var3, var4, 0.0);
        var7.a(var3, var2, 0.0);
        var7.a(var1, var2, 0.0);
        var7.a();
        GL11.glDisable(3058);
        GL11.glEnable(3553);
    }

    public void f(int var1) {
        this.k = var1;
        if (this.j.length() > var1) {
            this.j = this.j.substring(0, var1);
        }
    }

    public int g() {
        return this.k;
    }

    public int h() {
        return this.r;
    }

    public boolean i() {
        return this.m;
    }

    public void a(boolean var1) {
        this.m = var1;
    }

    public void g(int var1) {
        this.t = var1;
    }

    public void h(int var1) {
        this.u = var1;
    }

    public void b(boolean var1) {
        if (var1 && !this.o) {
            this.l = 0;
        }

        this.o = var1;
    }

    public boolean l() {
        return this.o;
    }

    public void c(boolean var1) {
        this.p = var1;
    }

    public int n() {
        return this.s;
    }

    public int o() {
        return this.i() ? this.h - 8 : this.h;
    }

    public void i(int var1) {
        int var2 = this.j.length();
        if (var1 > var2) {
            var1 = var2;
        }

        if (var1 < 0) {
            var1 = 0;
        }

        this.s = var1;
        if (this.a != null) {
            if (this.q > var2) {
                this.q = var2;
            }

            int var3 = this.o();
            String var4 = this.a.a(this.j.substring(this.q), var3);
            int var5 = var4.length() + this.q;
            if (var1 == this.q) {
                this.q = this.q - this.a.a(this.j, var3, true).length();
            }

            if (var1 > var5) {
                this.q += var1 - var5;
            } else if (var1 <= this.q) {
                this.q = this.q - (this.q - var1);
            }

            if (this.q < 0) {
                this.q = 0;
            }

            if (this.q > var2) {
                this.q = var2;
            }
        }
    }

    public void d(boolean var1) {
        this.n = var1;
    }

    public boolean q() {
        return this.v;
    }

    public void e(boolean var1) {
        this.v = var1;
    }
}

