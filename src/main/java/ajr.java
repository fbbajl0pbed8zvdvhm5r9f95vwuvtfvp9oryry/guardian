import com.google.common.collect.Lists;
import java.util.List;

public class ajr {
    private final ahn b;
    private final cw c;
    private final boolean d;
    private final List e;

    public ajr(ajq var1, ahn var2, cw var3) {
        this.a = var1;
        this.e = Lists.newArrayList();
        this.b = var2;
        this.c = var3;
        aju var4 = var2.c(var3);
        int var5 = var2.g(var3);
        if (((ajq)var4).a) {
            this.d = true;
            var5 &= -9;
        } else {
            this.d = false;
        }

        this.a(var5);
    }

    private void a(int var1) {
        this.e.clear();
        if (var1 == 0) {
            this.e.add(this.c.c());
            this.e.add(this.c.d());
        } else if (var1 == 1) {
            this.e.add(this.c.e());
            this.e.add(this.c.f());
        } else if (var1 == 2) {
            this.e.add(this.c.e());
            this.e.add(this.c.f().a());
        } else if (var1 == 3) {
            this.e.add(this.c.e().a());
            this.e.add(this.c.f());
        } else if (var1 == 4) {
            this.e.add(this.c.c().a());
            this.e.add(this.c.d());
        } else if (var1 == 5) {
            this.e.add(this.c.c());
            this.e.add(this.c.d().a());
        } else if (var1 == 6) {
            this.e.add(this.c.f());
            this.e.add(this.c.d());
        } else if (var1 == 7) {
            this.e.add(this.c.e());
            this.e.add(this.c.d());
        } else if (var1 == 8) {
            this.e.add(this.c.e());
            this.e.add(this.c.c());
        } else if (var1 == 9) {
            this.e.add(this.c.f());
            this.e.add(this.c.c());
        }
    }

    private void b() {
        for (int var1 = 0; var1 < this.e.size(); var1++) {
            ajr var2 = this.b((cw)this.e.get(var1));
            if (var2 != null && var2.a(this)) {
                this.e.set(var1, var2.c);
            } else {
                this.e.remove(var1--);
            }
        }
    }

    private boolean a(cw var1) {
        return ajq.c_(this.b, var1) || ajq.c_(this.b, var1.a()) || ajq.c_(this.b, var1.b());
    }

    private ajr b(cw var1) {
        if (ajq.c_(this.b, var1)) {
            return new ajr(this.a, this.b, var1);
        } else if (ajq.c_(this.b, var1.a())) {
            return new ajr(this.a, this.b, var1.a());
        } else {
            return ajq.c_(this.b, var1.b()) ? new ajr(this.a, this.b, var1.b()) : null;
        }
    }

    private boolean a(ajr var1) {
        return this.c(var1.c);
    }

    private boolean c(cw var1) {
        for (int var2 = 0; var2 < this.e.size(); var2++) {
            cw var3 = (cw)this.e.get(var2);
            if (var3.n() == var1.n() && var3.p() == var1.p()) {
                return true;
            }
        }

        return false;
    }

    protected int a() {
        int var1 = 0;
        if (this.a(this.c.c())) {
            var1++;
        }

        if (this.a(this.c.d())) {
            var1++;
        }

        if (this.a(this.c.e())) {
            var1++;
        }

        if (this.a(this.c.f())) {
            var1++;
        }

        return var1;
    }

    private boolean b(ajr var1) {
        return this.a(var1) ? true : this.e.size() != 2;
    }

    private void c(ajr var1) {
        this.e.add(var1.c);
        cw var2 = this.c.c();
        cw var3 = this.c.d();
        cw var4 = this.c.e();
        cw var5 = this.c.f();
        boolean var6 = this.c(var2);
        boolean var7 = this.c(var3);
        boolean var8 = this.c(var4);
        boolean var9 = this.c(var5);
        byte var10 = -1;
        if (var6 || var7) {
            var10 = 0;
        }

        if (var8 || var9) {
            var10 = 1;
        }

        if (!this.d) {
            if (var7 && var9 && !var6 && !var8) {
                var10 = 6;
            }

            if (var7 && var8 && !var6 && !var9) {
                var10 = 7;
            }

            if (var6 && var8 && !var7 && !var9) {
                var10 = 8;
            }

            if (var6 && var9 && !var7 && !var8) {
                var10 = 9;
            }
        }

        if (var10 == 0) {
            if (ajq.c_(this.b, var2.a())) {
                var10 = 4;
            }

            if (ajq.c_(this.b, var3.a())) {
                var10 = 5;
            }
        }

        if (var10 == 1) {
            if (ajq.c_(this.b, var5.a())) {
                var10 = 2;
            }

            if (ajq.c_(this.b, var4.a())) {
                var10 = 3;
            }
        }

        if (var10 == -1) {
            var10 = 0;
        }

        int var11 = var10;
        if (this.d) {
            var11 = this.b.g(this.c) & 8 | var10;
        }

        this.b.a(this.c, var11, 3);
    }

    private boolean d(cw var1) {
        ajr var2 = this.b(var1);
        if (var2 == null) {
            return false;
        }

        var2.b();
        return var2.b(this);
    }

    public void a(boolean var1, boolean var2) {
        cw var3 = this.c.c();
        cw var4 = this.c.d();
        cw var5 = this.c.e();
        cw var6 = this.c.f();
        boolean var7 = this.d(var3);
        boolean var8 = this.d(var4);
        boolean var9 = this.d(var5);
        boolean var10 = this.d(var6);
        byte var11 = -1;
        if ((var7 || var8) && !var9 && !var10) {
            var11 = 0;
        }

        if ((var9 || var10) && !var7 && !var8) {
            var11 = 1;
        }

        if (!this.d) {
            if (var8 && var10 && !var7 && !var9) {
                var11 = 6;
            }

            if (var8 && var9 && !var7 && !var10) {
                var11 = 7;
            }

            if (var7 && var9 && !var8 && !var10) {
                var11 = 8;
            }

            if (var7 && var10 && !var8 && !var9) {
                var11 = 9;
            }
        }

        if (var11 == -1) {
            if (var7 || var8) {
                var11 = 0;
            }

            if (var9 || var10) {
                var11 = 1;
            }

            if (!this.d) {
                if (var1) {
                    if (var8 && var10) {
                        var11 = 6;
                    }

                    if (var9 && var8) {
                        var11 = 7;
                    }

                    if (var10 && var7) {
                        var11 = 9;
                    }

                    if (var7 && var9) {
                        var11 = 8;
                    }
                } else {
                    if (var7 && var9) {
                        var11 = 8;
                    }

                    if (var10 && var7) {
                        var11 = 9;
                    }

                    if (var9 && var8) {
                        var11 = 7;
                    }

                    if (var8 && var10) {
                        var11 = 6;
                    }
                }
            }
        }

        if (var11 == 0) {
            if (ajq.c_(this.b, var3.a())) {
                var11 = 4;
            }

            if (ajq.c_(this.b, var4.a())) {
                var11 = 5;
            }
        }

        if (var11 == 1) {
            if (ajq.c_(this.b, var6.a())) {
                var11 = 2;
            }

            if (ajq.c_(this.b, var5.a())) {
                var11 = 3;
            }
        }

        if (var11 < 0) {
            var11 = 0;
        }

        this.a(var11);
        int var12 = var11;
        if (this.d) {
            var12 = this.b.g(this.c) & 8 | var11;
        }

        if (var2 || this.b.g(this.c) != var12) {
            this.b.a(this.c, var12, 3);

            for (int var13 = 0; var13 < this.e.size(); var13++) {
                ajr var14 = this.b((cw)this.e.get(var13));
                if (var14 != null) {
                    var14.b();
                    if (var14.b(this)) {
                        var14.c(this);
                    }
                }
            }
        }
    }
}

