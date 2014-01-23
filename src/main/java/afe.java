import com.google.common.collect.Lists;
import java.util.ArrayList;

public class afe implements afq {
    @Override
    public boolean a(aao var1, ahn var2) {
        ado var3 = null;
        ArrayList var4 = Lists.newArrayList();

        for (int var5 = 0; var5 < var1.k_(); var5++) {
            ado var6 = var1.a(var5);
            if (var6 != null) {
                if (var6.b() instanceof abm) {
                    abm var7 = (abm)var6.b();
                    if (var7.o_() != abo.a || var3 != null) {
                        return false;
                    }

                    var3 = var6;
                } else {
                    if (var6.b() != adp.aR) {
                        return false;
                    }

                    var4.add(var6);
                }
            }
        }

        return var3 != null && !var4.isEmpty();
    }

    @Override
    public ado a(aao var1) {
        ado var2 = null;
        int[] var3 = new int[3];
        int var4 = 0;
        int var5 = 0;
        abm var6 = null;

        for (int var7 = 0; var7 < var1.k_(); var7++) {
            ado var8 = var1.a(var7);
            if (var8 != null) {
                if (var8.b() instanceof abm) {
                    var6 = (abm)var8.b();
                    if (var6.o_() != abo.a || var2 != null) {
                        return null;
                    }

                    var2 = var8.m();
                    var2.b = 1;
                    if (var6.c_(var8)) {
                        int var9 = var6.b(var2);
                        float var10 = (var9 >> 16 & 0xFF) / 255.0F;
                        float var11 = (var9 >> 8 & 0xFF) / 255.0F;
                        float var12 = (var9 & 0xFF) / 255.0F;
                        var4 = (int)(var4 + Math.max(var10, Math.max(var11, var12)) * 255.0F);
                        var3[0] = (int)(var3[0] + var10 * 255.0F);
                        var3[1] = (int)(var3[1] + var11 * 255.0F);
                        var3[2] = (int)(var3[2] + var12 * 255.0F);
                        var5++;
                    }
                } else {
                    if (var8.b() != adp.aR) {
                        return null;
                    }

                    float[] var17 = wo.br[ako.b(var8.k())];
                    int var20 = (int)(var17[0] * 255.0F);
                    int var22 = (int)(var17[1] * 255.0F);
                    int var24 = (int)(var17[2] * 255.0F);
                    var4 += Math.max(var20, Math.max(var22, var24));
                    var3[0] += var20;
                    var3[1] += var22;
                    var3[2] += var24;
                    var5++;
                }
            }
        }

        if (var6 == null) {
            return null;
        }

        int var13 = var3[0] / var5;
        int var15 = var3[1] / var5;
        int var18 = var3[2] / var5;
        float var21 = (float)var4 / var5;
        float var23 = Math.max(var13, Math.max(var15, var18));
        var13 = (int)(var13 * var21 / var23);
        var15 = (int)(var15 * var21 / var23);
        var18 = (int)(var18 * var21 / var23);
        int var25 = var13;
        var25 = (var25 << 8) + var15;
        var25 = (var25 << 8) + var18;
        var6.b(var2, var25);
        return var2;
    }

    @Override
    public int a() {
        return 10;
    }

    @Override
    public ado b() {
        return null;
    }
}

