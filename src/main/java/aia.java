import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class aia {
    private final nm a;
    private final Random b;
    private final pu c = new pu();
    private final List d = Lists.newArrayList();

    public aia(nm var1) {
        this.a = var1;
        this.b = new Random(var1.I());
    }

    public void a(ru var1, float var2) {
        if (this.a.s.r() != 1) {
            if (!this.b(var1, var2)) {
                this.a(var1);
                this.b(var1, var2);
            }
        } else {
            int var3 = py.c(var1.s);
            int var4 = py.c(var1.t) - 1;
            int var5 = py.c(var1.u);
            byte var6 = 1;
            byte var7 = 0;

            for (int var8 = -2; var8 <= 2; var8++) {
                for (int var9 = -2; var9 <= 2; var9++) {
                    for (int var10 = -1; var10 < 3; var10++) {
                        int var11 = var3 + var9 * var6 + var8 * var7;
                        int var12 = var4 + var10;
                        int var13 = var5 + var9 * var7 - var8 * var6;
                        boolean var14 = var10 < 0;
                        this.a.b(new cw(var11, var12, var13), var14 ? ajz.Z : ajz.a);
                    }
                }
            }

            var1.b(var3, var4, var5, var1.y, 0.0F);
            var1.v = var1.w = var1.x = 0.0;
        }
    }

    public boolean b(ru var1, float var2) {
        short var3 = 128;
        double var4 = -1.0;
        int var6 = py.c(var1.s);
        int var7 = py.c(var1.u);
        boolean var8 = true;
        cw var9 = cw.a;
        long var10 = ahg.a(var6, var7);
        if (this.c.b(var10)) {
            aib var12 = (aib)this.c.a(var10);
            var4 = 0.0;
            var9 = var12;
            var12.f = this.a.J();
            var8 = false;
        } else {
            cw var34 = new cw(var1);

            for (int var13 = -128; var13 <= 128; var13++) {
                for (int var14 = -128; var14 <= 128; var14++) {
                    cw var15 = var34.a(var13, this.a.U() - 1 - var34.o(), var14);

                    while (var15.o() >= 0) {
                        cw var16 = var15.b();
                        if (this.a.c(var15) == ajz.aO) {
                            while (this.a.c(var16 = var15.b()) == ajz.aO) {
                                var15 = var16;
                            }

                            double var17 = var15.e(var34);
                            if (var4 < 0.0 || var17 < var4) {
                                var4 = var17;
                                var9 = var15;
                            }
                        }

                        var15 = var16;
                    }
                }
            }
        }

        if (var4 >= 0.0) {
            if (var8) {
                this.c.a(var10, new aib(this, var9, this.a.J()));
                this.d.add(var10);
            }

            double var35 = var9.n() + 0.5;
            double var37 = var9.o() + 0.5;
            double var38 = var9.p() + 0.5;
            de var18 = null;
            if (this.a.c(var9.e()) == ajz.aO) {
                var18 = de.c;
            }

            if (this.a.c(var9.f()) == ajz.aO) {
                var18 = de.d;
            }

            if (this.a.c(var9.c()) == ajz.aO) {
                var18 = de.f;
            }

            if (this.a.c(var9.d()) == ajz.aO) {
                var18 = de.e;
            }

            de var19 = de.b(var1.ay());
            if (var18 != null) {
                de var20 = var18.e();
                cw var21 = var9.a(var18);
                boolean var22 = this.a(var21);
                boolean var23 = this.a(var21.a(var20));
                if (var23 && var22) {
                    var9 = var9.a(var20);
                    var18 = var18.c();
                    var20 = var20.c();
                    cw var24 = var9.a(var18);
                    var22 = this.a(var24);
                    var23 = this.a(var24.a(var20));
                }

                float var40 = 0.5F;
                float var25 = 0.5F;
                if (!var23 && var22) {
                    var40 = 1.0F;
                } else if (var23 && !var22) {
                    var40 = 0.0F;
                } else if (var23) {
                    var25 = 0.0F;
                }

                var35 = var9.n() + 0.5;
                var37 = var9.o() + 0.5;
                var38 = var9.p() + 0.5;
                var35 += var20.f() * var40 + var18.f() * var25;
                var38 += var20.h() * var40 + var18.h() * var25;
                float var26 = 0.0F;
                float var27 = 0.0F;
                float var28 = 0.0F;
                float var29 = 0.0F;
                if (var18 == var19) {
                    var26 = 1.0F;
                    var27 = 1.0F;
                } else if (var18 == var19.c()) {
                    var26 = -1.0F;
                    var27 = -1.0F;
                } else if (var18 == var19.d()) {
                    var28 = 1.0F;
                    var29 = -1.0F;
                } else {
                    var28 = -1.0F;
                    var29 = 1.0F;
                }

                double var30 = var1.v;
                double var32 = var1.x;
                var1.v = var30 * var26 + var32 * var29;
                var1.x = var30 * var28 + var32 * var27;
                var1.y = var2 - var19.b() * 90 + var18.b() * 90;
            } else {
                var1.v = var1.w = var1.x = 0.0;
            }

            var1.b(var35, var37, var38, var1.y, var1.z);
            return true;
        } else {
            return false;
        }
    }

    private boolean a(cw var1) {
        return !this.a.d(var1) || !this.a.d(var1.a());
    }

    public boolean a(ru var1) {
        byte var2 = 16;
        double var3 = -1.0;
        int var5 = py.c(var1.s);
        int var6 = py.c(var1.t);
        int var7 = py.c(var1.u);
        int var8 = var5;
        int var9 = var6;
        int var10 = var7;
        int var11 = 0;
        int var12 = this.b.nextInt(4);

        for (int var13 = var5 - var2; var13 <= var5 + var2; var13++) {
            double var14 = var13 + 0.5 - var1.s;

            for (int var16 = var7 - var2; var16 <= var7 + var2; var16++) {
                double var17 = var16 + 0.5 - var1.u;

                label299:
                for (int var19 = this.a.U() - 1; var19 >= 0; var19--) {
                    if (this.a.d(new cw(var13, var19, var16))) {
                        while (var19 > 0 && this.a.d(new cw(var13, var19 - 1, var16))) {
                            var19--;
                        }

                        for (int var20 = var12; var20 < var12 + 4; var20++) {
                            int var21 = var20 % 2;
                            int var22 = 1 - var21;
                            if (var20 % 4 >= 2) {
                                var21 = -var21;
                                var22 = -var22;
                            }

                            for (int var23 = 0; var23 < 3; var23++) {
                                for (int var24 = 0; var24 < 4; var24++) {
                                    for (int var25 = -1; var25 < 4; var25++) {
                                        int var26 = var13 + (var24 - 1) * var21 + var23 * var22;
                                        int var27 = var19 + var25;
                                        int var28 = var16 + (var24 - 1) * var22 - var23 * var21;
                                        if (var25 < 0 && !this.a.c(new cw(var26, var27, var28)).o().a() || var25 >= 0 && !this.a.d(new cw(var26, var27, var28))
                                            )
                                         {
                                            continue label299;
                                        }
                                    }
                                }
                            }

                            double var52 = var19 + 0.5 - var1.t;
                            double var62 = var14 * var14 + var52 * var52 + var17 * var17;
                            if (var3 < 0.0 || var62 < var3) {
                                var3 = var62;
                                var8 = var13;
                                var9 = var19;
                                var10 = var16;
                                var11 = var20 % 4;
                            }
                        }
                    }
                }
            }
        }

        if (var3 < 0.0) {
            for (int var29 = var5 - var2; var29 <= var5 + var2; var29++) {
                double var31 = var29 + 0.5 - var1.s;

                for (int var33 = var7 - var2; var33 <= var7 + var2; var33++) {
                    double var35 = var33 + 0.5 - var1.u;

                    label236:
                    for (int var37 = this.a.U() - 1; var37 >= 0; var37--) {
                        if (this.a.d(new cw(var29, var37, var33))) {
                            while (var37 > 0 && this.a.d(new cw(var29, var37 - 1, var33))) {
                                var37--;
                            }

                            for (int var40 = var12; var40 < var12 + 2; var40++) {
                                int var44 = var40 % 2;
                                int var48 = 1 - var44;

                                for (int var53 = 0; var53 < 4; var53++) {
                                    for (int var58 = -1; var58 < 4; var58++) {
                                        int var63 = var29 + (var53 - 1) * var44;
                                        int var67 = var37 + var58;
                                        int var68 = var33 + (var53 - 1) * var48;
                                        if (var58 < 0 && !this.a.c(new cw(var63, var67, var68)).o().a() || var58 >= 0 && !this.a.d(new cw(var63, var67, var68))
                                            )
                                         {
                                            continue label236;
                                        }
                                    }
                                }

                                double var54 = var37 + 0.5 - var1.t;
                                double var64 = var31 * var31 + var54 * var54 + var35 * var35;
                                if (var3 < 0.0 || var64 < var3) {
                                    var3 = var64;
                                    var8 = var29;
                                    var9 = var37;
                                    var10 = var33;
                                    var11 = var40 % 2;
                                }
                            }
                        }
                    }
                }
            }
        }

        int var30 = var11;
        int var32 = var8;
        int var15 = var9;
        int var34 = var10;
        int var36 = var30 % 2;
        int var18 = 1 - var36;
        if (var30 % 4 >= 2) {
            var36 = -var36;
            var18 = -var18;
        }

        if (var3 < 0.0) {
            if (var9 < 70) {
                var9 = 70;
            }

            if (var9 > this.a.U() - 10) {
                var9 = this.a.U() - 10;
            }

            var15 = var9;

            for (int var38 = -1; var38 <= 1; var38++) {
                for (int var41 = 1; var41 < 3; var41++) {
                    for (int var45 = -1; var45 < 3; var45++) {
                        int var49 = var32 + (var41 - 1) * var36 + var38 * var18;
                        int var55 = var15 + var45;
                        int var59 = var34 + (var41 - 1) * var18 - var38 * var36;
                        boolean var65 = var45 < 0;
                        this.a.b(new cw(var49, var55, var59), var65 ? ajz.Z : ajz.a);
                    }
                }
            }
        }

        for (int var39 = 0; var39 < 4; var39++) {
            for (int var42 = 0; var42 < 4; var42++) {
                for (int var46 = -1; var46 < 4; var46++) {
                    int var50 = var32 + (var42 - 1) * var36;
                    int var56 = var15 + var46;
                    int var60 = var34 + (var42 - 1) * var18;
                    boolean var66 = var42 == 0 || var42 == 3 || var46 == -1 || var46 == 3;
                    this.a.d(new cw(var50, var56, var60), var66 ? ajz.Z : ajz.aO, 0, 2);
                }
            }

            for (int var43 = 0; var43 < 4; var43++) {
                for (int var47 = -1; var47 < 4; var47++) {
                    int var51 = var32 + (var43 - 1) * var36;
                    int var57 = var15 + var47;
                    int var61 = var34 + (var43 - 1) * var18;
                    this.a.d(new cw(var51, var57, var61), this.a.c(new cw(var51, var57, var61)));
                }
            }
        }

        return true;
    }

    public void a(long var1) {
        if (var1 % 100L == 0L) {
            Iterator var3 = this.d.iterator();
            long var4 = var1 - 600L;

            while (var3.hasNext()) {
                Long var6 = (Long)var3.next();
                aib var7 = (aib)this.c.a(var6);
                if (var7 == null || var7.f < var4) {
                    var3.remove();
                    this.c.d(var6);
                }
            }
        }
    }
}

