import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class aza extends ayw {
    private static final Logger c = LogManager.getLogger();
    private ayw d;

    public aza(long var1, ayw var3, ayw var4) {
        super(var1);
        this.a = var3;
        this.d = var4;
    }

    @Override
    public int[] a(int var1, int var2, int var3, int var4) {
        int[] var5 = this.a.a(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
        int[] var6 = this.d.a(var1 - 1, var2 - 1, var3 + 2, var4 + 2);
        int[] var7 = ayu.a(var3 * var4);

        for (int var8 = 0; var8 < var4; var8++) {
            for (int var9 = 0; var9 < var3; var9++) {
                this.a((long)(var9 + var1), (long)(var8 + var2));
                int var10 = var5[var9 + 1 + (var8 + 1) * (var3 + 2)];
                int var11 = var6[var9 + 1 + (var8 + 1) * (var3 + 2)];
                boolean var12 = (var11 - 2) % 29 == 0;
                if (var10 > 255) {
                    c.debug("old! " + var10);
                }

                if (var10 != 0 && var11 >= 2 && (var11 - 2) % 29 == 1 && var10 < 128) {
                    if (aif.d(var10 + 128) != null) {
                        var7[var9 + var8 * var3] = var10 + 128;
                    } else {
                        var7[var9 + var8 * var3] = var10;
                    }
                } else if (this.a(3) != 0 && !var12) {
                    var7[var9 + var8 * var3] = var10;
                } else {
                    int var13 = var10;
                    if (var10 == aif.q.az) {
                        var13 = aif.F.az;
                    } else if (var10 == aif.s.az) {
                        var13 = aif.G.az;
                    } else if (var10 == aif.P.az) {
                        var13 = aif.Q.az;
                    } else if (var10 == aif.R.az) {
                        var13 = aif.p.az;
                    } else if (var10 == aif.t.az) {
                        var13 = aif.H.az;
                    } else if (var10 == aif.U.az) {
                        var13 = aif.V.az;
                    } else if (var10 == aif.S.az) {
                        var13 = aif.T.az;
                    } else if (var10 == aif.p.az) {
                        if (this.a(3) == 0) {
                            var13 = aif.G.az;
                        } else {
                            var13 = aif.s.az;
                        }
                    } else if (var10 == aif.A.az) {
                        var13 = aif.B.az;
                    } else if (var10 == aif.J.az) {
                        var13 = aif.K.az;
                    } else if (var10 == aif.o.az) {
                        var13 = aif.M.az;
                    } else if (var10 == aif.r.az) {
                        var13 = aif.W.az;
                    } else if (var10 == aif.X.az) {
                        var13 = aif.Y.az;
                    } else if (a(var10, aif.aa.az)) {
                        var13 = aif.Z.az;
                    } else if (var10 == aif.M.az && this.a(3) == 0) {
                        int var14 = this.a(2);
                        if (var14 == 0) {
                            var13 = aif.p.az;
                        } else {
                            var13 = aif.s.az;
                        }
                    }

                    if (var12 && var13 != var10) {
                        if (aif.d(var13 + 128) != null) {
                            var13 += 128;
                        } else {
                            var13 = var10;
                        }
                    }

                    if (var13 == var10) {
                        var7[var9 + var8 * var3] = var10;
                    } else {
                        int var19 = var5[var9 + 1 + (var8 + 1 - 1) * (var3 + 2)];
                        int var15 = var5[var9 + 1 + 1 + (var8 + 1) * (var3 + 2)];
                        int var16 = var5[var9 + 1 - 1 + (var8 + 1) * (var3 + 2)];
                        int var17 = var5[var9 + 1 + (var8 + 1 + 1) * (var3 + 2)];
                        int var18 = 0;
                        if (a(var19, var10)) {
                            var18++;
                        }

                        if (a(var15, var10)) {
                            var18++;
                        }

                        if (a(var16, var10)) {
                            var18++;
                        }

                        if (a(var17, var10)) {
                            var18++;
                        }

                        if (var18 >= 3) {
                            var7[var9 + var8 * var3] = var13;
                        } else {
                            var7[var9 + var8 * var3] = var10;
                        }
                    }
                }
            }
        }

        return var7;
    }
}

