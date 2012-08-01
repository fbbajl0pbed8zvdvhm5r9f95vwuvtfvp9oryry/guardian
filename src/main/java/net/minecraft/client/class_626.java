package net.minecraft.client;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;
import net.minecraft.stat.StatHandler;

@Environment(EnvType.CLIENT)
public class class_626 {
    private volatile boolean field_2284 = false;
    private volatile Map field_2285 = null;
    private volatile Map field_2286 = null;
    private StatHandler field_2287;
    private File field_2288;
    private File field_2289;
    private File field_2290;
    private File field_2291;
    private File field_2292;
    private File field_2293;
    private Session field_2294;
    private int field_2295 = 0;
    private int field_2296 = 0;

    public class_626(Session var1, StatHandler var2, File var3) {
        this.field_2288 = new File(var3, "stats_" + var1.username.toLowerCase() + "_unsent.dat");
        this.field_2289 = new File(var3, "stats_" + var1.username.toLowerCase() + ".dat");
        this.field_2292 = new File(var3, "stats_" + var1.username.toLowerCase() + "_unsent.old");
        this.field_2293 = new File(var3, "stats_" + var1.username.toLowerCase() + ".old");
        this.field_2290 = new File(var3, "stats_" + var1.username.toLowerCase() + "_unsent.tmp");
        this.field_2291 = new File(var3, "stats_" + var1.username.toLowerCase() + ".tmp");
        if (!var1.username.toLowerCase().equals(var1.username)) {
            this.method_1748(var3, "stats_" + var1.username + "_unsent.dat", this.field_2288);
            this.method_1748(var3, "stats_" + var1.username + ".dat", this.field_2289);
            this.method_1748(var3, "stats_" + var1.username + "_unsent.old", this.field_2292);
            this.method_1748(var3, "stats_" + var1.username + ".old", this.field_2293);
            this.method_1748(var3, "stats_" + var1.username + "_unsent.tmp", this.field_2290);
            this.method_1748(var3, "stats_" + var1.username + ".tmp", this.field_2291);
        }

        this.field_2287 = var2;
        this.field_2294 = var1;
        if (this.field_2288.exists()) {
            var2.method_1732(this.method_1747(this.field_2288, this.field_2290, this.field_2292));
        }

        this.method_1751();
    }

    private void method_1748(File var1, String var2, File var3) {
        File var4 = new File(var1, var2);
        if (var4.exists() && !var4.isDirectory() && !var3.exists()) {
            var4.renameTo(var3);
        }
    }

    private Map method_1747(File var1, File var2, File var3) {
        if (var1.exists()) {
            return this.method_1746(var1);
        } else if (var3.exists()) {
            return this.method_1746(var3);
        } else {
            return var2.exists() ? this.method_1746(var2) : null;
        }
    }

    private Map method_1746(File var1) {
        BufferedReader var2 = null;

        try {
            var2 = new BufferedReader(new FileReader(var1));
            String var3 = "";
            StringBuilder var4 = new StringBuilder();

            while ((var3 = var2.readLine()) != null) {
                var4.append(var3);
            }

            return StatHandler.method_1736(var4.toString());
        } catch (Exception var15) {
            var15.printStackTrace();
        } finally {
            if (var2 != null) {
                try {
                    var2.close();
                } catch (Exception var14) {
                    var14.printStackTrace();
                }
            }
        }

        return null;
    }

    private void method_1750(Map var1, File var2, File var3, File var4) {
        PrintWriter var5 = new PrintWriter(new FileWriter(var3, false));

        try {
            var5.print(StatHandler.method_1731(this.field_2294.username, "local", var1));
        } finally {
            var5.close();
        }

        if (var4.exists()) {
            var4.delete();
        }

        if (var2.exists()) {
            var2.renameTo(var4);
        }

        var3.renameTo(var2);
    }

    public void method_1751() {
        if (this.field_2284) {
            throw new IllegalStateException("Can't get stats from server while StatsSyncher is busy!");
        }

        this.field_2295 = 100;
        this.field_2284 = true;
        new class_627(this).start();
    }

    public void method_1749(Map var1) {
        if (this.field_2284) {
            throw new IllegalStateException("Can't save stats while StatsSyncher is busy!");
        }

        this.field_2295 = 100;
        this.field_2284 = true;
        new class_628(this, var1).start();
    }

    public void method_1755(Map var1) {
        int var2 = 30;

        while (this.field_2284 && --var2 > 0) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var10) {
                var10.printStackTrace();
            }
        }

        this.field_2284 = true;

        try {
            this.method_1750(var1, this.field_2288, this.field_2290, this.field_2292);
        } catch (Exception var8) {
            var8.printStackTrace();
        } finally {
            this.field_2284 = false;
        }
    }

    public boolean method_1753() {
        return this.field_2295 <= 0 && !this.field_2284 && this.field_2286 == null;
    }

    public void method_1757() {
        if (this.field_2295 > 0) {
            this.field_2295--;
        }

        if (this.field_2296 > 0) {
            this.field_2296--;
        }

        if (this.field_2286 != null) {
            this.field_2287.method_1738(this.field_2286);
            this.field_2286 = null;
        }

        if (this.field_2285 != null) {
            this.field_2287.method_1737(this.field_2285);
            this.field_2285 = null;
        }
    }
}

