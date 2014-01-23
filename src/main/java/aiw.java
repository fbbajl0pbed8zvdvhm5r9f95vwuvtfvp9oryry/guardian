import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aiw extends aif {
    private byte[] aD;
    private long aE;
    private axu aF;
    private axu aG;
    private axu aH;
    private boolean aI;
    private boolean aJ;

    public aiw(int var1, boolean var2, boolean var3) {
        super(var1);
        this.aI = var2;
        this.aJ = var3;
        this.b();
        this.a(2.0F, 0.0F);
        this.au.clear();
        this.aj = ajz.m;
        this.ak = 1;
        this.al = ajz.ce;
        this.as.z = -999;
        this.as.C = 20;
        this.as.E = 3;
        this.as.F = 5;
        this.as.A = 0;
        this.au.clear();
        if (var3) {
            this.as.z = 5;
        }
    }

    @Override
    public asf a(Random var1) {
        return this.aA;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int c(cw var1) {
        return 10387789;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(cw var1) {
        return 9470285;
    }

    @Override
    public void a(ahn var1, Random var2, cw var3) {
        super.a(var1, var2, var3);
    }

    @Override
    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        if (this.aD == null || this.aE != var1.I()) {
            this.a(var1.I());
        }

        if (this.aF == null || this.aG == null || this.aE != var1.I()) {
            Random var9 = new Random(this.aE);
            this.aF = new axu(var9, 4);
            this.aG = new axu(var9, 1);
        }

        this.aE = var1.I();
        double var25 = 0.0;
        if (this.aI) {
            int var11 = (var5 & -16) + (var6 & 15);
            int var12 = (var6 & -16) + (var5 & 15);
            double var13 = Math.min(Math.abs(var7), this.aF.a(var11 * 0.25, var12 * 0.25));
            if (var13 > 0.0) {
                double var15 = 0.001953125;
                double var17 = Math.abs(this.aG.a(var11 * var15, var12 * var15));
                var25 = var13 * var13 * 2.5;
                double var19 = Math.ceil(var17 * 50.0) + 14.0;
                if (var25 > var19) {
                    var25 = var19;
                }

                var25 += 64.0;
            }
        }

        int var27 = var5 & 15;
        int var28 = var6 & 15;
        byte var29 = 63;
        aju var14 = ajz.ce;
        aju var30 = this.al;
        int var16 = (int)(var7 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
        boolean var31 = Math.cos(var7 / 3.0 * Math.PI) > 0.0;
        int var18 = -1;
        boolean var32 = false;
        int var20 = var3.length / 256;

        for (int var21 = 255; var21 >= 0; var21--) {
            int var22 = (var28 * 16 + var27) * var20 + var21;
            if ((var3[var22] == null || var3[var22].o() == ayc.a) && var21 < (int)var25) {
                var3[var22] = ajz.b;
            }

            if (var21 <= 0 + var2.nextInt(5)) {
                var3[var22] = ajz.h;
            } else {
                aju var23 = var3[var22];
                if (var23 == null || var23.o() == ayc.a) {
                    var18 = -1;
                } else if (var23 == ajz.b) {
                    if (var18 == -1) {
                        var32 = false;
                        if (var16 <= 0) {
                            var14 = null;
                            var30 = ajz.b;
                        } else if (var21 >= 59 && var21 <= 64) {
                            var14 = ajz.ce;
                            var30 = this.al;
                        }

                        if (var21 < 63 && (var14 == null || var14.o() == ayc.a)) {
                            var14 = ajz.j;
                        }

                        var18 = var16 + Math.max(0, var21 - 63);
                        if (var21 >= 62) {
                            if (this.aJ && var21 > 86 + var16 * 2) {
                                if (var31) {
                                    var3[var22] = ajz.d;
                                    var4[var22] = 1;
                                } else {
                                    var3[var22] = ajz.c;
                                }
                            } else if (var21 > 66 + var16) {
                                byte var24 = 16;
                                if (var21 < 64 || var21 > 127) {
                                    var24 = 1;
                                } else if (!var31) {
                                    var24 = this.a(var5, var21, var6);
                                }

                                if (var24 < 16) {
                                    var3[var22] = ajz.ce;
                                    var4[var22] = (byte)var24;
                                } else {
                                    var3[var22] = ajz.ch;
                                }
                            } else {
                                var3[var22] = this.aj;
                                var4[var22] = (byte)this.ak;
                                var32 = true;
                            }
                        } else {
                            var3[var22] = var30;
                            if (var30 == ajz.ce) {
                                var4[var22] = 1;
                            }
                        }
                    } else if (var18 > 0) {
                        var18--;
                        if (var32) {
                            var3[var22] = ajz.ce;
                            var4[var22] = 1;
                        } else {
                            byte var33 = this.a(var5, var21, var6);
                            if (var33 < 16) {
                                var3[var22] = ajz.ce;
                                var4[var22] = var33;
                            } else {
                                var3[var22] = ajz.ch;
                            }
                        }
                    }
                }
            }
        }
    }

    private void a(long var1) {
        this.aD = new byte[64];
        Arrays.fill(this.aD, (byte)16);
        Random var3 = new Random(var1);
        this.aH = new axu(var3, 1);

        for (int var12 = 0; var12 < 64; var12++) {
            var12 += var3.nextInt(5) + 1;
            if (var12 < 64) {
                this.aD[var12] = 1;
            }
        }

        int var13 = var3.nextInt(4) + 2;

        for (int var5 = 0; var5 < var13; var5++) {
            int var6 = var3.nextInt(3) + 1;
            int var7 = var3.nextInt(64);

            for (int var8 = 0; var7 + var8 < 64 && var8 < var6; var8++) {
                this.aD[var7 + var8] = 4;
            }
        }

        int var14 = var3.nextInt(4) + 2;

        for (int var15 = 0; var15 < var14; var15++) {
            int var17 = var3.nextInt(3) + 2;
            int var20 = var3.nextInt(64);

            for (int var9 = 0; var20 + var9 < 64 && var9 < var17; var9++) {
                this.aD[var20 + var9] = 12;
            }
        }

        int var16 = var3.nextInt(4) + 2;

        for (int var18 = 0; var18 < var16; var18++) {
            int var21 = var3.nextInt(3) + 1;
            int var23 = var3.nextInt(64);

            for (int var10 = 0; var23 + var10 < 64 && var10 < var21; var10++) {
                this.aD[var23 + var10] = 14;
            }
        }

        int var19 = var3.nextInt(3) + 3;
        int var22 = 0;

        for (int var24 = 0; var24 < var19; var24++) {
            byte var25 = 1;
            var22 += var3.nextInt(16) + 4;

            for (int var11 = 0; var22 + var11 < 64 && var11 < var25; var11++) {
                this.aD[var22 + var11] = 0;
                if (var22 + var11 > 1 && var3.nextBoolean()) {
                    this.aD[var22 + var11 - 1] = 8;
                }

                if (var22 + var11 < 63 && var3.nextBoolean()) {
                    this.aD[var22 + var11 + 1] = 8;
                }
            }
        }
    }

    private byte a(int var1, int var2, int var3) {
        int var4 = (int)Math.round(this.aH.a(var1 * 1.0 / 512.0, var1 * 1.0 / 512.0) * 2.0);
        return this.aD[(var2 + var4 + 64) % 64];
    }

    @Override
    protected aif k() {
        boolean var1 = this.az == aif.Z.az;
        aiw var2 = new aiw(this.az + 128, var1, this.aJ);
        if (!var1) {
            var2.a(g);
            var2.a(this.ag + " M");
        } else {
            var2.a(this.ag + " (Bryce)");
        }

        var2.a(this.ah, true);
        return var2;
    }
}

