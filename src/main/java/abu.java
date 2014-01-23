import java.util.List;

public class abu extends adm {
    public abu() {
        this.h = 1;
        this.a(ace.e);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        float var4 = 1.0F;
        float var5 = var3.B + (var3.z - var3.B) * var4;
        float var6 = var3.A + (var3.y - var3.A) * var4;
        double var7 = var3.p + (var3.s - var3.p) * var4;
        double var9 = var3.q + (var3.t - var3.q) * var4 + 1.62 - var3.L;
        double var11 = var3.r + (var3.u - var3.r) * var4;
        bbg var13 = new bbg(var7, var9, var11);
        float var14 = py.b(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var15 = py.a(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var16 = -py.b(-var5 * (float) (Math.PI / 180.0));
        float var17 = py.a(-var5 * (float) (Math.PI / 180.0));
        float var18 = var15 * var16;
        float var19 = var17;
        float var20 = var14 * var16;
        double var21 = 5.0;
        bbg var23 = var13.b(var18 * var21, var19 * var21, var20 * var21);
        bbe var24 = var2.a(var13, var23, true);
        if (var24 == null) {
            return var1;
        }

        bbg var25 = var3.i(var4);
        boolean var26 = false;
        float var27 = 1.0F;
        List var28 = var2.b(var3, var3.C.a(var25.a * var21, var25.b * var21, var25.c * var21).b(var27, var27, var27));

        for (int var29 = 0; var29 < var28.size(); var29++) {
            ru var30 = (ru)var28.get(var29);
            if (var30.U()) {
                float var31 = var30.ag();
                bbd var32 = var30.C.b(var31, var31, var31);
                if (var32.a(var13)) {
                    var26 = true;
                }
            }
        }

        if (var26) {
            return var1;
        }

        if (var24.a == bbf.b) {
            cw var33 = var24.a();
            if (var2.c(var33) == ajz.aC) {
                var33 = var33.b();
            }

            xh var34 = new xh(var2, var33.n() + 0.5F, var33.o() + 1.0F, var33.p() + 0.5F);
            var34.y = ((py.c(var3.y * 4.0F / 360.0F + 0.5) & 3) - 1) * 90;
            if (!var2.a(var34, var34.C.b(-0.1, -0.1, -0.1)).isEmpty()) {
                return var1;
            }

            if (!var2.C) {
                var2.d(var34);
            }

            if (!var3.bE.d) {
                var1.b--;
            }
        }

        return var1;
    }
}

