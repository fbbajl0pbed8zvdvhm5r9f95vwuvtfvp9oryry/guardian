public class vk extends ui {
    private int b;
    private yw c;

    public vk(yw var1) {
        super(var1, yw.class, 3.0F, 0.02F);
        this.c = var1;
    }

    @Override
    public void c() {
        super.c();
        if (this.c.ch() && this.a instanceof yw && ((yw)this.a).ci()) {
            this.b = 10;
        } else {
            this.b = 0;
        }
    }

    @Override
    public void e() {
        super.e();
        if (this.b > 0) {
            this.b--;
            if (this.b == 0) {
                rb var1 = this.c.cf();

                for (int var2 = 0; var2 < var1.k_(); var2++) {
                    ado var3 = var1.a(var2);
                    ado var4 = null;
                    if (var3 != null) {
                        adm var5 = var3.b();
                        if (var5 != adp.P && var5 != adp.bG && (var5 != adp.bF || var3.b <= 3)) {
                            if (var5 == adp.O && var3.b > 5) {
                                int var10 = var3.b / 2 / 3 * 3;
                                int var7 = var10 / 3;
                                var3.b -= var10;
                                var4 = new ado(adp.P, var7, 0);
                            }
                        } else {
                            int var6 = var3.b / 2;
                            var3.b -= var6;
                            var4 = new ado(var5, var6, var3.k());
                        }
                    }

                    if (var4 != null) {
                        xj var9 = new xj(this.c.o, this.c.s, this.c.t - 0.3F + this.c.h(), this.c.u, var4);
                        float var11 = 0.3F;
                        float var12 = this.c.aO;
                        float var8 = this.c.z;
                        var9.v = -py.a(var12 / 180.0F * (float) Math.PI) * py.b(var8 / 180.0F * (float) Math.PI) * var11;
                        var9.x = py.b(var12 / 180.0F * (float) Math.PI) * py.b(var8 / 180.0F * (float) Math.PI) * var11;
                        var9.w = -py.a(var8 / 180.0F * (float) Math.PI) * var11 + 0.1F;
                        var9.j();
                        this.c.o.d(var9);
                        break;
                    }
                }
            }
        }
    }
}

