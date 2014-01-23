import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
abstract class bga extends bdw {
    protected int l;
    protected List m;
    protected Comparator n;
    protected int o;
    protected int p;

    protected bga(bft var1) {
        super(bft.f(var1), var1.l, var1.m, 32, var1.m - 64, 20);
        this.q = var1;
        this.l = -1;
        this.o = -1;
        this.a(false);
        this.a(true, 20);
    }

    @Override
    protected void a(int var1, boolean var2, int var3, int var4) {
    }

    @Override
    protected boolean a(int var1) {
        return false;
    }

    @Override
    protected void a() {
        this.q.s_();
    }

    @Override
    protected void a(int var1, int var2, bpw var3) {
        if (!Mouse.isButtonDown(0)) {
            this.l = -1;
        }

        if (this.l == 0) {
            bft.a(this.q, var1 + 115 - 18, var2 + 1, 0, 0);
        } else {
            bft.a(this.q, var1 + 115 - 18, var2 + 1, 0, 18);
        }

        if (this.l == 1) {
            bft.a(this.q, var1 + 165 - 18, var2 + 1, 0, 0);
        } else {
            bft.a(this.q, var1 + 165 - 18, var2 + 1, 0, 18);
        }

        if (this.l == 2) {
            bft.a(this.q, var1 + 215 - 18, var2 + 1, 0, 0);
        } else {
            bft.a(this.q, var1 + 215 - 18, var2 + 1, 0, 18);
        }

        if (this.o != -1) {
            short var4 = 79;
            byte var5 = 18;
            if (this.o == 1) {
                var4 = 129;
            } else if (this.o == 2) {
                var4 = 179;
            }

            if (this.p == 1) {
                var5 = 36;
            }

            bft.a(this.q, var1 + var4, var2 + 1, var5, 0);
        }
    }

    @Override
    protected void a(int var1, int var2) {
        this.l = -1;
        if (var1 >= 79 && var1 < 115) {
            this.l = 0;
        } else if (var1 >= 129 && var1 < 165) {
            this.l = 1;
        } else if (var1 >= 179 && var1 < 215) {
            this.l = 2;
        }

        if (this.l >= 0) {
            this.h(this.l);
            bft.g(this.q).X().a(byd.a(new bwp("gui.button.press"), 1.0F));
        }
    }

    @Override
    protected final int b() {
        return this.m.size();
    }

    protected final ow c(int var1) {
        return (ow)this.m.get(var1);
    }

    protected abstract String b(int i);

    protected void a(oy var1, int var2, int var3, boolean var4) {
        if (var1 != null) {
            String var5 = var1.a(bft.c(this.q).a(var1));
            this.q.b(bft.h(this.q), var5, var2 - bft.i(this.q).a(var5), var3 + 5, var4 ? 16777215 : 9474192);
        } else {
            String var6 = "-";
            this.q.b(bft.j(this.q), var6, var2 - bft.k(this.q).a(var6), var3 + 5, var4 ? 16777215 : 9474192);
        }
    }

    @Override
    protected void b(int var1, int var2) {
        if (var2 >= this.b && var2 <= this.c) {
            int var3 = this.c(var1, var2);
            int var4 = this.a / 2 - 92 - 16;
            if (var3 >= 0) {
                if (var1 < var4 + 40 || var1 > var4 + 40 + 20) {
                    return;
                }

                ow var11 = this.c(var3);
                this.a(var11, var1, var2);
            } else {
                String var5 = "";
                if (var1 >= var4 + 115 - 18 && var1 <= var4 + 115) {
                    var5 = this.b(0);
                } else if (var1 >= var4 + 165 - 18 && var1 <= var4 + 165) {
                    var5 = this.b(1);
                } else {
                    if (var1 < var4 + 215 - 18 || var1 > var4 + 215) {
                        return;
                    }

                    var5 = this.b(2);
                }

                var5 = ("" + bxe.a(var5)).trim();
                if (var5.length() > 0) {
                    int var6 = var1 + 12;
                    int var7 = var2 - 12;
                    int var8 = bft.l(this.q).a(var5);
                    bft.a(this.q, var6 - 3, var7 - 3, var6 + var8 + 3, var7 + 8 + 3, -1073741824, -1073741824);
                    bft.m(this.q).a(var5, var6, var7, -1);
                }
            }
        }
    }

    protected void a(ow var1, int var2, int var3) {
        if (var1 != null) {
            adm var4 = var1.a();
            String var5 = ("" + bxe.a(var4.a() + ".name")).trim();
            if (var5.length() > 0) {
                int var6 = var2 + 12;
                int var7 = var3 - 12;
                int var8 = bft.n(this.q).a(var5);
                bft.b(this.q, var6 - 3, var7 - 3, var6 + var8 + 3, var7 + 8 + 3, -1073741824, -1073741824);
                bft.o(this.q).a(var5, var6, var7, -1);
            }
        }
    }

    protected void h(int var1) {
        if (var1 != this.o) {
            this.o = var1;
            this.p = -1;
        } else if (this.p == -1) {
            this.p = 1;
        } else {
            this.o = -1;
            this.p = 0;
        }

        Collections.sort(this.m, this.n);
    }
}

