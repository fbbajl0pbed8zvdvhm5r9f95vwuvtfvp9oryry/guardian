import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brv extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((apd)var1, var2);
    }

    public boolean a(apd var1, cw var2) {
        bpw var3 = bpw.a;
        int var4 = this.a.g(var2);
        de var5 = de.b(var4 & 3);
        boolean var6 = (var4 & 4) == 4;
        boolean var7 = (var4 & 8) == 8;
        boolean var8 = !ahn.a(this.a, var2.b());
        boolean var9 = this.b();
        if (!var9) {
            this.a(this.b(ajz.f));
        }

        float var10 = 0.25F;
        float var11 = 0.125F;
        float var12 = 0.125F;
        float var13 = 0.3F - var10;
        float var14 = 0.3F + var10;
        if (var5 == de.c) {
            this.a(0.5F - var11, var13, 1.0F - var12, 0.5F + var11, var14, 1.0);
        } else if (var5 == de.d) {
            this.a(0.5F - var11, var13, 0.0, 0.5F + var11, var14, var12);
        } else if (var5 == de.e) {
            this.a(1.0F - var12, var13, 0.5F - var11, 1.0, var14, 0.5F + var11);
        } else if (var5 == de.f) {
            this.a(0.0, var13, 0.5F - var11, var12, var14, 0.5F + var11);
        }

        this.c(var1, var2);
        if (!var9) {
            this.a();
        }

        var3.b(var1.c((ahw)this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        qu var15 = this.a(var1, de.a);
        if (this.b()) {
            var15 = this.b;
        }

        double var16 = var15.c();
        double var18 = var15.e();
        double var20 = var15.d();
        double var22 = var15.f();
        bbg[] var24 = new bbg[8];
        float var25 = 0.046875F;
        float var26 = 0.046875F;
        float var27 = 0.3125F;
        var24[0] = new bbg(-var25, 0.0, -var26);
        var24[1] = new bbg(var25, 0.0, -var26);
        var24[2] = new bbg(var25, 0.0, var26);
        var24[3] = new bbg(-var25, 0.0, var26);
        var24[4] = new bbg(-var25, var27, -var26);
        var24[5] = new bbg(var25, var27, -var26);
        var24[6] = new bbg(var25, var27, var26);
        var24[7] = new bbg(-var25, var27, var26);
        double var28 = var2.n();
        double var30 = var2.o();
        double var32 = var2.p();

        for (int var34 = 0; var34 < 8; var34++) {
            var24[var34] = var24[var34].b(0.0, 0.0, 0.0625);
            if (var7) {
                var24[var34] = var24[var34].a((float) (Math.PI / 6));
                var24[var34] = var24[var34].a(0.0, 0.4375, 0.0);
            } else if (var6) {
                var24[var34] = var24[var34].a(0.08726647F);
                var24[var34] = var24[var34].a(0.0, 0.4375, 0.0);
            } else {
                var24[var34] = var24[var34].a((float) -Math.PI * 2.0F / 9.0F);
                var24[var34] = var24[var34].a(0.0, 0.375, 0.0);
            }

            var24[var34] = var24[var34].a((float) (Math.PI / 2));
            if (var5 == de.c) {
                var24[var34] = var24[var34].b(0.0F);
            }

            if (var5 == de.d) {
                var24[var34] = var24[var34].b((float) Math.PI);
            }

            if (var5 == de.e) {
                var24[var34] = var24[var34].b((float) (Math.PI / 2));
            }

            if (var5 == de.f) {
                var24[var34] = var24[var34].b((float) (-Math.PI / 2));
            }

            var24[var34] = var24[var34].b(var28 + 0.5, var30 + 0.3125, var32 + 0.5);
        }

        bbg var64 = null;
        bbg var35 = null;
        bbg var36 = null;
        bbg var37 = null;
        byte var38 = 7;
        byte var39 = 9;
        byte var40 = 9;
        byte var41 = 16;

        for (int var42 = 0; var42 < 6; var42++) {
            if (var42 == 0) {
                var64 = var24[0];
                var35 = var24[1];
                var36 = var24[2];
                var37 = var24[3];
                var16 = var15.a(var38);
                var18 = var15.b(var40);
                var20 = var15.a(var39);
                var22 = var15.b(var40 + 2);
            } else if (var42 == 1) {
                var64 = var24[7];
                var35 = var24[6];
                var36 = var24[5];
                var37 = var24[4];
            } else if (var42 == 2) {
                var64 = var24[1];
                var35 = var24[0];
                var36 = var24[4];
                var37 = var24[5];
                var16 = var15.a(var38);
                var18 = var15.b(var40);
                var20 = var15.a(var39);
                var22 = var15.b(var41);
            } else if (var42 == 3) {
                var64 = var24[2];
                var35 = var24[1];
                var36 = var24[5];
                var37 = var24[6];
            } else if (var42 == 4) {
                var64 = var24[3];
                var35 = var24[2];
                var36 = var24[6];
                var37 = var24[7];
            } else if (var42 == 5) {
                var64 = var24[0];
                var35 = var24[3];
                var36 = var24[7];
                var37 = var24[4];
            }

            var3.a(var64.a, var64.b, var64.c, var16, var22);
            var3.a(var35.a, var35.b, var35.c, var20, var22);
            var3.a(var36.a, var36.b, var36.c, var20, var18);
            var3.a(var37.a, var37.b, var37.c, var16, var18);
        }

        float var65 = 0.09375F;
        float var43 = 0.09375F;
        float var44 = 0.03125F;
        var24[0] = new bbg(-var65, 0.0, -var43);
        var24[1] = new bbg(var65, 0.0, -var43);
        var24[2] = new bbg(var65, 0.0, var43);
        var24[3] = new bbg(-var65, 0.0, var43);
        var24[4] = new bbg(-var65, var44, -var43);
        var24[5] = new bbg(var65, var44, -var43);
        var24[6] = new bbg(var65, var44, var43);
        var24[7] = new bbg(-var65, var44, var43);

        for (int var45 = 0; var45 < 8; var45++) {
            var24[var45] = var24[var45].b(0.0, 0.0, 0.21875);
            if (var7) {
                var24[var45] = var24[var45].a(0.0, 0.09375, 0.1625);
                var24[var45] = var24[var45].a(0.0F);
            } else if (var6) {
                var24[var45] = var24[var45].b(0.0, 0.015625, -0.171875);
                var24[var45] = var24[var45].a(0.17453294F);
            } else {
                var24[var45] = var24[var45].a(0.87266463F);
            }

            if (var5 == de.c) {
                var24[var45] = var24[var45].b(0.0F);
            }

            if (var5 == de.d) {
                var24[var45] = var24[var45].b((float) Math.PI);
            }

            if (var5 == de.e) {
                var24[var45] = var24[var45].b((float) (Math.PI / 2));
            }

            if (var5 == de.f) {
                var24[var45] = var24[var45].b((float) (-Math.PI / 2));
            }

            var24[var45] = var24[var45].b(var28 + 0.5, var30 + 0.3125, var32 + 0.5);
        }

        byte var66 = 5;
        byte var46 = 11;
        byte var47 = 3;
        byte var48 = 9;

        for (int var49 = 0; var49 < 6; var49++) {
            if (var49 == 0) {
                var64 = var24[0];
                var35 = var24[1];
                var36 = var24[2];
                var37 = var24[3];
                var16 = var15.a(var66);
                var18 = var15.b(var47);
                var20 = var15.a(var46);
                var22 = var15.b(var48);
            } else if (var49 == 1) {
                var64 = var24[7];
                var35 = var24[6];
                var36 = var24[5];
                var37 = var24[4];
            } else if (var49 == 2) {
                var64 = var24[1];
                var35 = var24[0];
                var36 = var24[4];
                var37 = var24[5];
                var16 = var15.a(var66);
                var18 = var15.b(var47);
                var20 = var15.a(var46);
                var22 = var15.b(var47 + 2);
            } else if (var49 == 3) {
                var64 = var24[2];
                var35 = var24[1];
                var36 = var24[5];
                var37 = var24[6];
            } else if (var49 == 4) {
                var64 = var24[3];
                var35 = var24[2];
                var36 = var24[6];
                var37 = var24[7];
            } else if (var49 == 5) {
                var64 = var24[0];
                var35 = var24[3];
                var36 = var24[7];
                var37 = var24[4];
            }

            var3.a(var64.a, var64.b, var64.c, var16, var22);
            var3.a(var35.a, var35.b, var35.c, var20, var22);
            var3.a(var36.a, var36.b, var36.c, var20, var18);
            var3.a(var37.a, var37.b, var37.c, var16, var18);
        }

        if (var6) {
            double var67 = var24[0].b;
            float var51 = 0.03125F;
            float var52 = 0.5F - var51 / 2.0F;
            float var53 = var52 + var51;
            double var54 = var15.c();
            double var56 = var15.b(2.0);
            double var58 = var15.d();
            double var60 = var15.b(4.0);
            double var62 = (var8 ? 3.5F : 1.5F) / 16.0;
            var3.b(0.75F, 0.75F, 0.75F);
            if (var5 == de.c) {
                var3.a(var28 + var52, var30 + var62, var32 + 0.25, var54, var56);
                var3.a(var28 + var53, var30 + var62, var32 + 0.25, var54, var60);
                var3.a(var28 + var53, var30 + var62, var32, var58, var60);
                var3.a(var28 + var52, var30 + var62, var32, var58, var56);
                var3.a(var28 + var52, var67, var32 + 0.5, var54, var56);
                var3.a(var28 + var53, var67, var32 + 0.5, var54, var60);
                var3.a(var28 + var53, var30 + var62, var32 + 0.25, var58, var60);
                var3.a(var28 + var52, var30 + var62, var32 + 0.25, var58, var56);
            } else if (var5 == de.d) {
                var3.a(var28 + var52, var30 + var62, var32 + 0.75, var54, var56);
                var3.a(var28 + var53, var30 + var62, var32 + 0.75, var54, var60);
                var3.a(var28 + var53, var67, var32 + 0.5, var58, var60);
                var3.a(var28 + var52, var67, var32 + 0.5, var58, var56);
                var3.a(var28 + var52, var30 + var62, var32 + 1.0, var54, var56);
                var3.a(var28 + var53, var30 + var62, var32 + 1.0, var54, var60);
                var3.a(var28 + var53, var30 + var62, var32 + 0.75, var58, var60);
                var3.a(var28 + var52, var30 + var62, var32 + 0.75, var58, var56);
            } else if (var5 == de.e) {
                var3.a(var28, var30 + var62, var32 + var53, var54, var60);
                var3.a(var28 + 0.25, var30 + var62, var32 + var53, var58, var60);
                var3.a(var28 + 0.25, var30 + var62, var32 + var52, var58, var56);
                var3.a(var28, var30 + var62, var32 + var52, var54, var56);
                var3.a(var28 + 0.25, var30 + var62, var32 + var53, var54, var60);
                var3.a(var28 + 0.5, var67, var32 + var53, var58, var60);
                var3.a(var28 + 0.5, var67, var32 + var52, var58, var56);
                var3.a(var28 + 0.25, var30 + var62, var32 + var52, var54, var56);
            } else {
                var3.a(var28 + 0.5, var67, var32 + var53, var54, var60);
                var3.a(var28 + 0.75, var30 + var62, var32 + var53, var58, var60);
                var3.a(var28 + 0.75, var30 + var62, var32 + var52, var58, var56);
                var3.a(var28 + 0.5, var67, var32 + var52, var54, var56);
                var3.a(var28 + 0.75, var30 + var62, var32 + var53, var54, var60);
                var3.a(var28 + 1.0, var30 + var62, var32 + var53, var58, var60);
                var3.a(var28 + 1.0, var30 + var62, var32 + var52, var58, var56);
                var3.a(var28 + 0.75, var30 + var62, var32 + var52, var54, var56);
            }
        }

        return true;
    }
}

