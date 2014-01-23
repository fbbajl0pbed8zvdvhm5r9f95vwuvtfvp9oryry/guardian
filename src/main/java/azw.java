import com.google.common.collect.Lists;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class azw extends baa {
    private static final Logger b = LogManager.getLogger();

    public azw(File var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List b() {
        if (this.a != null && this.a.exists() && this.a.isDirectory()) {
            ArrayList var1 = Lists.newArrayList();
            File[] var2 = this.a.listFiles();

            for (File var6 : var2) {
                if (var6.isDirectory()) {
                    String var7 = var6.getName();
                    bab var8 = this.c(var7);
                    if (var8 != null && (var8.l() == 19132 || var8.l() == 19133)) {
                        boolean var9 = var8.l() != this.c();
                        String var10 = var8.k();
                        if (var10 == null || py.a(var10)) {
                            var10 = var7;
                        }

                        long var11 = 0L;
                        var1.add(new bao(var7, var10, var8.m(), var11, var8.r(), var9, var8.t(), var8.v()));
                    }
                }
            }

            return var1;
        } else {
            throw new bam("Unable to read or access folder where game worlds are saved!");
        }
    }

    protected int c() {
        return 19133;
    }

    @Override
    public void d() {
        arm.a();
    }

    @Override
    public bal a(String var1, boolean var2) {
        return new azv(this.a, var1, var2);
    }

    @Override
    public boolean b(String var1) {
        bab var2 = this.c(var1);
        return var2 != null && var2.l() != this.c();
    }

    @Override
    public boolean a(String var1, qb var2) {
        var2.a(0);
        ArrayList var3 = Lists.newArrayList();
        ArrayList var4 = Lists.newArrayList();
        ArrayList var5 = Lists.newArrayList();
        File var6 = new File(this.a, var1);
        File var7 = new File(var6, "DIM-1");
        File var8 = new File(var6, "DIM1");
        b.info("Scanning folders...");
        this.a(var6, var3);
        if (var7.exists()) {
            this.a(var7, var4);
        }

        if (var8.exists()) {
            this.a(var8, var5);
        }

        int var9 = var3.size() + var4.size() + var5.size();
        b.info("Total conversion count is " + var9);
        bab var10 = this.c(var1);
        aim var11 = null;
        if (var10.u() == ahx.c) {
            var11 = new aip(aif.p, 0.5F);
        } else {
            var11 = new aim(var10.b(), var10.u());
        }

        this.a(new File(var6, "region"), var3, var11, 0, var9, var2);
        this.a(new File(var7, "region"), var4, new aip(aif.w, 0.0F), var3.size(), var9, var2);
        this.a(new File(var8, "region"), var5, new aip(aif.x, 0.0F), var3.size() + var4.size(), var9, var2);
        var10.e(19133);
        if (var10.u() == ahx.f) {
            var10.a(ahx.b);
        }

        this.g(var1);
        bal var12 = this.a(var1, false);
        var12.a(var10);
        return true;
    }

    private void g(String var1) {
        File var2 = new File(this.a, var1);
        if (!var2.exists()) {
            b.warn("Unable to create level.dat_mcr backup");
        } else {
            File var3 = new File(var2, "level.dat");
            if (!var3.exists()) {
                b.warn("Unable to create level.dat_mcr backup");
            } else {
                File var4 = new File(var2, "level.dat_mcr");
                if (!var3.renameTo(var4)) {
                    b.warn("Unable to create level.dat_mcr backup");
                }
            }
        }
    }

    private void a(File var1, Iterable var2, aim var3, int var4, int var5, qb var6) {
        for (File var8 : var2) {
            this.a(var1, var8, var3, var4, var5, var6);
            var4++;
            int var9 = (int)Math.round(100.0 * var4 / var5);
            var6.a(var9);
        }
    }

    private void a(File var1, File var2, aim var3, int var4, int var5, qb var6) {
        try {
            String var7 = var2.getName();
            ark var8 = new ark(var2);
            ark var9 = new ark(new File(var1, var7.substring(0, var7.length() - ".mcr".length()) + ".mca"));

            for (int var10 = 0; var10 < 32; var10++) {
                for (int var11 = 0; var11 < 32; var11++) {
                    if (var8.c(var10, var11) && !var9.c(var10, var11)) {
                        DataInputStream var12 = var8.a(var10, var11);
                        if (var12 == null) {
                            b.warn("Failed to fetch input stream");
                        } else {
                            ea var13 = em.a(var12);
                            var12.close();
                            ea var14 = var13.m("Level");
                            arj var15 = ari.a(var14);
                            ea var16 = new ea();
                            ea var17 = new ea();
                            var16.a("Level", var17);
                            ari.a(var15, var17, var3);
                            DataOutputStream var18 = var9.b(var10, var11);
                            em.a(var16, var18);
                            var18.close();
                        }
                    }
                }

                int var20 = (int)Math.round(100.0 * (var4 * 1024) / (var5 * 1024));
                int var21 = (int)Math.round(100.0 * ((var10 + 1) * 32 + var4 * 1024) / (var5 * 1024));
                if (var21 > var20) {
                    var6.a(var21);
                }
            }

            var8.c();
            var9.c();
        } catch (IOException var19) {
            var19.printStackTrace();
        }
    }

    private void a(File var1, Collection var2) {
        File var3 = new File(var1, "region");
        File[] var4 = var3.listFiles(new azx(this));
        if (var4 != null) {
            Collections.addAll(var2, var4);
        }
    }
}

