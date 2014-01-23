import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brs extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        int var3 = this.a.T();
        bpw var4 = bpw.a;
        var4.b(var1.c(this.a, var2));
        int var5 = var1.d(this.a, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var4.b(var6, var7, var8);
        boolean var71 = var1 instanceof aoo;
        qu var69;
        qu var70;
        if (this.b()) {
            var69 = this.b;
            var70 = this.b;
        } else {
            int var12 = this.a.g(var2);
            var69 = this.a(var1, de.a, var12);
            var70 = var71 ? ((aoo)var1).b(var12) : ((aox)var1).h();
        }

        double var72 = var69.c();
        double var14 = var69.a(7.0);
        double var16 = var69.a(9.0);
        double var18 = var69.d();
        double var20 = var69.e();
        double var22 = var69.f();
        double var24 = var70.a(7.0);
        double var26 = var70.a(9.0);
        double var28 = var70.e();
        double var30 = var70.f();
        double var32 = var70.b(7.0);
        double var34 = var70.b(9.0);
        double var36 = var2.n();
        double var38 = var2.o();
        double var40 = var2.p();
        double var42 = var36;
        double var44 = var36 + 1.0;
        double var46 = var40;
        double var48 = var40 + 1.0;
        double var50 = var36 + 0.5 - 0.0625;
        double var52 = var36 + 0.5 + 0.0625;
        double var54 = var40 + 0.5 - 0.0625;
        double var56 = var40 + 0.5 + 0.0625;
        boolean var58 = var71 ? ((aoo)var1).a(this.a.c(var2.c())) : ((aox)var1).a(this.a.c(var2.c()));
        boolean var59 = var71 ? ((aoo)var1).a(this.a.c(var2.d())) : ((aox)var1).a(this.a.c(var2.d()));
        boolean var60 = var71 ? ((aoo)var1).a(this.a.c(var2.e())) : ((aox)var1).a(this.a.c(var2.e()));
        boolean var61 = var71 ? ((aoo)var1).a(this.a.c(var2.f())) : ((aox)var1).a(this.a.c(var2.f()));
        double var62 = 0.001;
        double var64 = 0.999;
        double var66 = 0.001;
        boolean var68 = !var58 && !var59 && !var60 && !var61;
        if (!var60 && !var68) {
            if (!var58 && !var59) {
                var4.a(var50, var38 + 0.999, var54, var14, var20);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var50, var38 + 0.001, var56, var16, var22);
                var4.a(var50, var38 + 0.999, var56, var16, var20);
            }
        } else if (var60 && var61) {
            if (!var58) {
                var4.a(var44, var38 + 0.999, var54, var18, var20);
                var4.a(var44, var38 + 0.001, var54, var18, var22);
                var4.a(var42, var38 + 0.001, var54, var72, var22);
                var4.a(var42, var38 + 0.999, var54, var72, var20);
            } else {
                var4.a(var50, var38 + 0.999, var54, var14, var20);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var42, var38 + 0.001, var54, var72, var22);
                var4.a(var42, var38 + 0.999, var54, var72, var20);
                var4.a(var44, var38 + 0.999, var54, var18, var20);
                var4.a(var44, var38 + 0.001, var54, var18, var22);
                var4.a(var52, var38 + 0.001, var54, var16, var22);
                var4.a(var52, var38 + 0.999, var54, var16, var20);
            }

            if (!var59) {
                var4.a(var42, var38 + 0.999, var56, var72, var20);
                var4.a(var42, var38 + 0.001, var56, var72, var22);
                var4.a(var44, var38 + 0.001, var56, var18, var22);
                var4.a(var44, var38 + 0.999, var56, var18, var20);
            } else {
                var4.a(var42, var38 + 0.999, var56, var72, var20);
                var4.a(var42, var38 + 0.001, var56, var72, var22);
                var4.a(var50, var38 + 0.001, var56, var14, var22);
                var4.a(var50, var38 + 0.999, var56, var14, var20);
                var4.a(var52, var38 + 0.999, var56, var16, var20);
                var4.a(var52, var38 + 0.001, var56, var16, var22);
                var4.a(var44, var38 + 0.001, var56, var18, var22);
                var4.a(var44, var38 + 0.999, var56, var18, var20);
            }

            var4.a(var42, var38 + 0.999, var56, var26, var28);
            var4.a(var44, var38 + 0.999, var56, var26, var30);
            var4.a(var44, var38 + 0.999, var54, var24, var30);
            var4.a(var42, var38 + 0.999, var54, var24, var28);
            var4.a(var44, var38 + 0.001, var56, var24, var30);
            var4.a(var42, var38 + 0.001, var56, var24, var28);
            var4.a(var42, var38 + 0.001, var54, var26, var28);
            var4.a(var44, var38 + 0.001, var54, var26, var30);
        } else {
            if (!var58 && !var68) {
                var4.a(var52, var38 + 0.999, var54, var16, var20);
                var4.a(var52, var38 + 0.001, var54, var16, var22);
                var4.a(var42, var38 + 0.001, var54, var72, var22);
                var4.a(var42, var38 + 0.999, var54, var72, var20);
            } else {
                var4.a(var50, var38 + 0.999, var54, var14, var20);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var42, var38 + 0.001, var54, var72, var22);
                var4.a(var42, var38 + 0.999, var54, var72, var20);
            }

            if (!var59 && !var68) {
                var4.a(var42, var38 + 0.999, var56, var72, var20);
                var4.a(var42, var38 + 0.001, var56, var72, var22);
                var4.a(var52, var38 + 0.001, var56, var16, var22);
                var4.a(var52, var38 + 0.999, var56, var16, var20);
            } else {
                var4.a(var42, var38 + 0.999, var56, var72, var20);
                var4.a(var42, var38 + 0.001, var56, var72, var22);
                var4.a(var50, var38 + 0.001, var56, var14, var22);
                var4.a(var50, var38 + 0.999, var56, var14, var20);
            }

            var4.a(var42, var38 + 0.999, var56, var26, var28);
            var4.a(var50, var38 + 0.999, var56, var26, var32);
            var4.a(var50, var38 + 0.999, var54, var24, var32);
            var4.a(var42, var38 + 0.999, var54, var24, var28);
            var4.a(var50, var38 + 0.001, var56, var24, var32);
            var4.a(var42, var38 + 0.001, var56, var24, var28);
            var4.a(var42, var38 + 0.001, var54, var26, var28);
            var4.a(var50, var38 + 0.001, var54, var26, var32);
        }

        if ((var61 || var68) && !var60) {
            if (!var59 && !var68) {
                var4.a(var50, var38 + 0.999, var56, var14, var20);
                var4.a(var50, var38 + 0.001, var56, var14, var22);
                var4.a(var44, var38 + 0.001, var56, var18, var22);
                var4.a(var44, var38 + 0.999, var56, var18, var20);
            } else {
                var4.a(var52, var38 + 0.999, var56, var16, var20);
                var4.a(var52, var38 + 0.001, var56, var16, var22);
                var4.a(var44, var38 + 0.001, var56, var18, var22);
                var4.a(var44, var38 + 0.999, var56, var18, var20);
            }

            if (!var58 && !var68) {
                var4.a(var44, var38 + 0.999, var54, var18, var20);
                var4.a(var44, var38 + 0.001, var54, var18, var22);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var50, var38 + 0.999, var54, var14, var20);
            } else {
                var4.a(var44, var38 + 0.999, var54, var18, var20);
                var4.a(var44, var38 + 0.001, var54, var18, var22);
                var4.a(var52, var38 + 0.001, var54, var16, var22);
                var4.a(var52, var38 + 0.999, var54, var16, var20);
            }

            var4.a(var52, var38 + 0.999, var56, var26, var34);
            var4.a(var44, var38 + 0.999, var56, var26, var28);
            var4.a(var44, var38 + 0.999, var54, var24, var28);
            var4.a(var52, var38 + 0.999, var54, var24, var34);
            var4.a(var44, var38 + 0.001, var56, var24, var30);
            var4.a(var52, var38 + 0.001, var56, var24, var34);
            var4.a(var52, var38 + 0.001, var54, var26, var34);
            var4.a(var44, var38 + 0.001, var54, var26, var30);
        } else if (!var61 && !var58 && !var59) {
            var4.a(var52, var38 + 0.999, var56, var14, var20);
            var4.a(var52, var38 + 0.001, var56, var14, var22);
            var4.a(var52, var38 + 0.001, var54, var16, var22);
            var4.a(var52, var38 + 0.999, var54, var16, var20);
        }

        if (!var58 && !var68) {
            if (!var61 && !var60) {
                var4.a(var52, var38 + 0.999, var54, var16, var20);
                var4.a(var52, var38 + 0.001, var54, var16, var22);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var50, var38 + 0.999, var54, var14, var20);
            }
        } else if (var58 && var59) {
            if (!var60) {
                var4.a(var50, var38 + 0.999, var46, var72, var20);
                var4.a(var50, var38 + 0.001, var46, var72, var22);
                var4.a(var50, var38 + 0.001, var48, var18, var22);
                var4.a(var50, var38 + 0.999, var48, var18, var20);
            } else {
                var4.a(var50, var38 + 0.999, var46, var72, var20);
                var4.a(var50, var38 + 0.001, var46, var72, var22);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var50, var38 + 0.999, var54, var14, var20);
                var4.a(var50, var38 + 0.999, var56, var16, var20);
                var4.a(var50, var38 + 0.001, var56, var16, var22);
                var4.a(var50, var38 + 0.001, var48, var18, var22);
                var4.a(var50, var38 + 0.999, var48, var18, var20);
            }

            if (!var61) {
                var4.a(var52, var38 + 0.999, var48, var18, var20);
                var4.a(var52, var38 + 0.001, var48, var18, var22);
                var4.a(var52, var38 + 0.001, var46, var72, var22);
                var4.a(var52, var38 + 0.999, var46, var72, var20);
            } else {
                var4.a(var52, var38 + 0.999, var54, var14, var20);
                var4.a(var52, var38 + 0.001, var54, var14, var22);
                var4.a(var52, var38 + 0.001, var46, var72, var22);
                var4.a(var52, var38 + 0.999, var46, var72, var20);
                var4.a(var52, var38 + 0.999, var48, var18, var20);
                var4.a(var52, var38 + 0.001, var48, var18, var22);
                var4.a(var52, var38 + 0.001, var56, var16, var22);
                var4.a(var52, var38 + 0.999, var56, var16, var20);
            }

            var4.a(var52, var38 + 0.999, var46, var26, var28);
            var4.a(var50, var38 + 0.999, var46, var24, var28);
            var4.a(var50, var38 + 0.999, var48, var24, var30);
            var4.a(var52, var38 + 0.999, var48, var26, var30);
            var4.a(var50, var38 + 0.001, var46, var24, var28);
            var4.a(var52, var38 + 0.001, var46, var26, var28);
            var4.a(var52, var38 + 0.001, var48, var26, var30);
            var4.a(var50, var38 + 0.001, var48, var24, var30);
        } else {
            if (!var60 && !var68) {
                var4.a(var50, var38 + 0.999, var46, var72, var20);
                var4.a(var50, var38 + 0.001, var46, var72, var22);
                var4.a(var50, var38 + 0.001, var56, var16, var22);
                var4.a(var50, var38 + 0.999, var56, var16, var20);
            } else {
                var4.a(var50, var38 + 0.999, var46, var72, var20);
                var4.a(var50, var38 + 0.001, var46, var72, var22);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var50, var38 + 0.999, var54, var14, var20);
            }

            if (!var61 && !var68) {
                var4.a(var52, var38 + 0.999, var56, var16, var20);
                var4.a(var52, var38 + 0.001, var56, var16, var22);
                var4.a(var52, var38 + 0.001, var46, var72, var22);
                var4.a(var52, var38 + 0.999, var46, var72, var20);
            } else {
                var4.a(var52, var38 + 0.999, var54, var14, var20);
                var4.a(var52, var38 + 0.001, var54, var14, var22);
                var4.a(var52, var38 + 0.001, var46, var72, var22);
                var4.a(var52, var38 + 0.999, var46, var72, var20);
            }

            var4.a(var52, var38 + 0.999, var46, var26, var28);
            var4.a(var50, var38 + 0.999, var46, var24, var28);
            var4.a(var50, var38 + 0.999, var54, var24, var32);
            var4.a(var52, var38 + 0.999, var54, var26, var32);
            var4.a(var50, var38 + 0.001, var46, var24, var28);
            var4.a(var52, var38 + 0.001, var46, var26, var28);
            var4.a(var52, var38 + 0.001, var54, var26, var32);
            var4.a(var50, var38 + 0.001, var54, var24, var32);
        }

        if ((var59 || var68) && !var58) {
            if (!var60 && !var68) {
                var4.a(var50, var38 + 0.999, var54, var14, var20);
                var4.a(var50, var38 + 0.001, var54, var14, var22);
                var4.a(var50, var38 + 0.001, var48, var18, var22);
                var4.a(var50, var38 + 0.999, var48, var18, var20);
            } else {
                var4.a(var50, var38 + 0.999, var56, var16, var20);
                var4.a(var50, var38 + 0.001, var56, var16, var22);
                var4.a(var50, var38 + 0.001, var48, var18, var22);
                var4.a(var50, var38 + 0.999, var48, var18, var20);
            }

            if (!var61 && !var68) {
                var4.a(var52, var38 + 0.999, var48, var18, var20);
                var4.a(var52, var38 + 0.001, var48, var18, var22);
                var4.a(var52, var38 + 0.001, var54, var14, var22);
                var4.a(var52, var38 + 0.999, var54, var14, var20);
            } else {
                var4.a(var52, var38 + 0.999, var48, var18, var20);
                var4.a(var52, var38 + 0.001, var48, var18, var22);
                var4.a(var52, var38 + 0.001, var56, var16, var22);
                var4.a(var52, var38 + 0.999, var56, var16, var20);
            }

            var4.a(var52, var38 + 0.999, var56, var26, var34);
            var4.a(var50, var38 + 0.999, var56, var24, var34);
            var4.a(var50, var38 + 0.999, var48, var24, var30);
            var4.a(var52, var38 + 0.999, var48, var26, var30);
            var4.a(var50, var38 + 0.001, var56, var24, var34);
            var4.a(var52, var38 + 0.001, var56, var26, var34);
            var4.a(var52, var38 + 0.001, var48, var26, var30);
            var4.a(var50, var38 + 0.001, var48, var24, var30);
        } else if (!var59 && !var61 && !var60) {
            var4.a(var50, var38 + 0.999, var56, var14, var20);
            var4.a(var50, var38 + 0.001, var56, var14, var22);
            var4.a(var52, var38 + 0.001, var56, var16, var22);
            var4.a(var52, var38 + 0.999, var56, var16, var20);
        }

        var4.a(var52, var38 + 0.999, var54, var26, var32);
        var4.a(var50, var38 + 0.999, var54, var24, var32);
        var4.a(var50, var38 + 0.999, var56, var24, var34);
        var4.a(var52, var38 + 0.999, var56, var26, var34);
        var4.a(var50, var38 + 0.001, var54, var24, var32);
        var4.a(var52, var38 + 0.001, var54, var26, var32);
        var4.a(var52, var38 + 0.001, var56, var26, var34);
        var4.a(var50, var38 + 0.001, var56, var24, var34);
        if (var68) {
            var4.a(var42, var38 + 0.999, var54, var14, var20);
            var4.a(var42, var38 + 0.001, var54, var14, var22);
            var4.a(var42, var38 + 0.001, var56, var16, var22);
            var4.a(var42, var38 + 0.999, var56, var16, var20);
            var4.a(var44, var38 + 0.999, var56, var14, var20);
            var4.a(var44, var38 + 0.001, var56, var14, var22);
            var4.a(var44, var38 + 0.001, var54, var16, var22);
            var4.a(var44, var38 + 0.999, var54, var16, var20);
            var4.a(var52, var38 + 0.999, var46, var16, var20);
            var4.a(var52, var38 + 0.001, var46, var16, var22);
            var4.a(var50, var38 + 0.001, var46, var14, var22);
            var4.a(var50, var38 + 0.999, var46, var14, var20);
            var4.a(var50, var38 + 0.999, var48, var14, var20);
            var4.a(var50, var38 + 0.001, var48, var14, var22);
            var4.a(var52, var38 + 0.001, var48, var16, var22);
            var4.a(var52, var38 + 0.999, var48, var16, var20);
        }

        return true;
    }
}

