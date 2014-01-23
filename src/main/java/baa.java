import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class baa implements ban {
    private static final Logger b = LogManager.getLogger();
    protected final File a;

    public baa(File var1) {
        if (!var1.exists()) {
            var1.mkdirs();
        }

        this.a = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List b() {
        ArrayList var1 = Lists.newArrayList();

        for (int var2 = 0; var2 < 5; var2++) {
            String var3 = "World" + (var2 + 1);
            bab var4 = this.c(var3);
            if (var4 != null) {
                var1.add(new bao(var3, "", var4.m(), var4.h(), var4.r(), false, var4.t(), var4.v()));
            }
        }

        return var1;
    }

    @Override
    public void d() {
    }

    @Override
    public bab c(String var1) {
        File var2 = new File(this.a, var1);
        if (!var2.exists()) {
            return null;
        }

        File var3 = new File(var2, "level.dat");
        if (var3.exists()) {
            try {
                ea var9 = em.a(new FileInputStream(var3));
                ea var10 = var9.m("Data");
                return new bab(var10);
            } catch (Exception var7) {
                b.error("Exception reading " + var3, var7);
            }
        }

        var3 = new File(var2, "level.dat_old");
        if (var3.exists()) {
            try {
                ea var4 = em.a(new FileInputStream(var3));
                ea var5 = var4.m("Data");
                return new bab(var5);
            } catch (Exception var6) {
                b.error("Exception reading " + var3, var6);
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(String var1, String var2) {
        File var3 = new File(this.a, var1);
        if (var3.exists()) {
            File var4 = new File(var3, "level.dat");
            if (var4.exists()) {
                try {
                    ea var5 = em.a(new FileInputStream(var4));
                    ea var6 = var5.m("Data");
                    var6.a("LevelName", var2);
                    em.a(var5, new FileOutputStream(var4));
                } catch (Exception var7) {
                    var7.printStackTrace();
                }
            }
        }
    }

    @Override
    public boolean e(String var1) {
        File var2 = new File(this.a, var1);
        if (!var2.exists()) {
            return true;
        }

        b.info("Deleting level " + var1);

        for (int var3 = 1; var3 <= 5; var3++) {
            b.info("Attempt " + var3 + "...");
            if (a(var2.listFiles())) {
                break;
            }

            b.warn("Unsuccessful in deleting contents.");
            if (var3 < 5) {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException var5) {
                }
            }
        }

        return var2.delete();
    }

    protected static boolean a(File[] var0) {
        for (int var1 = 0; var1 < var0.length; var1++) {
            File var2 = var0[var1];
            b.debug("Deleting " + var2);
            if (var2.isDirectory() && !a(var2.listFiles())) {
                b.warn("Couldn't delete directory " + var2);
                return false;
            }

            if (!var2.delete()) {
                b.warn("Couldn't delete file " + var2);
                return false;
            }
        }

        return true;
    }

    @Override
    public bal a(String var1, boolean var2) {
        return new azz(this.a, var1, var2);
    }

    @Override
    public boolean b(String var1) {
        return false;
    }

    @Override
    public boolean a(String var1, qb var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean f(String var1) {
        File var2 = new File(this.a, var1);
        return var2.isDirectory();
    }
}

