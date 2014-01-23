import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.server.MinecraftServer;

public class cc extends v {
    @Override
    public String c() {
        return "spreadplayers";
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public String c(aa var1) {
        return "commands.spreadplayers.usage";
    }

    @Override
    public void b(aa var1, String[] var2) {
        if (var2.length < 6) {
            throw new cu("commands.spreadplayers.usage");
        }

        int var3 = 0;
        double var4 = b(Double.NaN, var2[var3++], true);
        double var6 = b(Double.NaN, var2[var3++], true);
        double var8 = a(var2[var3++], (double)0.0);
        double var10 = a(var2[var3++], (double)(var8 + 1.0));
        boolean var12 = c(var2[var3++]);
        ArrayList var13 = Lists.newArrayList();

        while (var3 < var2.length) {
            String var14 = var2[var3++];
            if (ab.b(var14)) {
                List var15 = ab.b(var1, var14, sr.class);
                if (var15.size() == 0) {
                    throw new cp();
                }

                var13.addAll(var15);
            } else {
                np var21 = MinecraftServer.H().ag().e(var14);
                if (var21 == null) {
                    throw new cs();
                }

                var13.add(var21);
            }
        }

        if (var13.isEmpty()) {
            throw new cp();
        }

        var1.a(new gd("commands.spreadplayers.spreading." + (var12 ? "teams" : "players"), var13.size(), var10, var4, var6, var8));
        this.a(var1, var13, new cd(var4, var6), var8, var10, ((sr)var13.get(0)).o, var12);
    }

    private void a(aa var1, List var2, cd var3, double var4, double var6, ahn var8, boolean var9) {
        Random var10 = new Random();
        double var11 = var3.a - var6;
        double var13 = var3.b - var6;
        double var15 = var3.a + var6;
        double var17 = var3.b + var6;
        cd[] var19 = this.a(var10, var9 ? this.b(var2) : var2.size(), var11, var13, var15, var17);
        int var20 = this.a(var3, var4, var8, var10, var11, var13, var15, var17, var19, var9);
        double var21 = this.a(var2, var8, var19, var9);
        a(var1, "commands.spreadplayers.success." + (var9 ? "teams" : "players"), var19.length, var3.a, var3.b);
        if (var19.length > 1) {
            var1.a(new gd("commands.spreadplayers.info." + (var9 ? "teams" : "players"), String.format("%.2f", var21), var20));
        }
    }

    private int b(List var1) {
        HashSet var2 = Sets.newHashSet();

        for (sr var4 : var1) {
            if (var4 instanceof zh) {
                var2.add(var4.bw());
            } else {
                var2.add(null);
            }
        }

        return var2.size();
    }

    private int a(cd var1, double var2, ahn var4, Random var5, double var6, double var8, double var10, double var12, cd[] var14, boolean var15) {
        boolean var16 = true;
        double var18 = Float.MAX_VALUE;

        int var17;
        for (var17 = 0; var17 < 10000 && var16; var17++) {
            var16 = false;
            var18 = Float.MAX_VALUE;

            for (int var20 = 0; var20 < var14.length; var20++) {
                cd var21 = var14[var20];
                int var22 = 0;
                cd var23 = new cd();

                for (int var24 = 0; var24 < var14.length; var24++) {
                    if (var20 != var24) {
                        cd var25 = var14[var24];
                        double var26 = var21.a(var25);
                        var18 = Math.min(var26, var18);
                        if (var26 < var2) {
                            var22++;
                            var23.a = var23.a + (var25.a - var21.a);
                            var23.b = var23.b + (var25.b - var21.b);
                        }
                    }
                }

                if (var22 > 0) {
                    var23.a /= var22;
                    var23.b /= var22;
                    double var32 = var23.b();
                    if (var32 > 0.0) {
                        var23.a();
                        var21.b(var23);
                    } else {
                        var21.a(var5, var6, var8, var10, var12);
                    }

                    var16 = true;
                }

                if (var21.a(var6, var8, var10, var12)) {
                    var16 = true;
                }
            }

            if (!var16) {
                for (cd var31 : var14) {
                    if (!var31.b(var4)) {
                        var31.a(var5, var6, var8, var10, var12);
                        var16 = true;
                    }
                }
            }
        }

        if (var17 >= 10000) {
            throw new co("commands.spreadplayers.failure." + (var15 ? "teams" : "players"), var14.length, var1.a, var1.b, String.format("%.2f", var18));
        } else {
            return var17;
        }
    }

    private double a(List var1, ahn var2, cd[] var3, boolean var4) {
        double var5 = 0.0;
        int var7 = 0;
        HashMap var8 = Maps.newHashMap();

        for (int var9 = 0; var9 < var1.size(); var9++) {
            sr var10 = (sr)var1.get(var9);
            cd var11;
            if (var4) {
                bbo var12 = var10 instanceof zh ? var10.bw() : null;
                if (!var8.containsKey(var12)) {
                    var8.put(var12, var3[var7++]);
                }

                var11 = (cd)var8.get(var12);
            } else {
                var11 = var3[var7++];
            }

            var10.a(py.c(var11.a) + 0.5F, var11.a(var2), py.c(var11.b) + 0.5);
            double var17 = Double.MAX_VALUE;

            for (int var14 = 0; var14 < var3.length; var14++) {
                if (var11 != var3[var14]) {
                    double var15 = var11.a(var3[var14]);
                    var17 = Math.min(var15, var17);
                }
            }

            var5 += var17;
        }

        return var5 / var1.size();
    }

    private cd[] a(Random var1, int var2, double var3, double var5, double var7, double var9) {
        cd[] var11 = new cd[var2];

        for (int var12 = 0; var12 < var11.length; var12++) {
            cd var13 = new cd();
            var13.a(var1, var3, var5, var7, var9);
            var11[var12] = var13;
        }

        return var11;
    }
}

