package net.minecraft.stat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Session;
import net.minecraft.stat.StatsSyncer$net.minecraft.stat.StatsSyncer__1;
import net.minecraft.stat.StatsSyncer$net.minecraft.stat.StatsSyncer__2;

@Environment(EnvType.CLIENT)
public class StatsSyncer {
    private volatile boolean busy = false;
    private volatile Map<Stat, Integer> stats = null;
    private volatile Map<Stat, Integer> unsentStats = null;
    private PlayerStats statHandler;
    private File unsentStatsFile;
    private File statsFile;
    private File tempUnsentStatsFile;
    private File tempStatsFile;
    private File oldUnsentStatsFile;
    private File oldStatsFile;
    private Session session;
    private int saveCooldown = 0;
    private int saveUnsentCooldown = 0;

    public StatsSyncer(Session var1, PlayerStats var2, File var3) {
        this.unsentStatsFile = new File(var3, "stats_" + var1.username.toLowerCase() + "_unsent.dat");
        this.statsFile = new File(var3, "stats_" + var1.username.toLowerCase() + ".dat");
        this.oldUnsentStatsFile = new File(var3, "stats_" + var1.username.toLowerCase() + "_unsent.old");
        this.oldStatsFile = new File(var3, "stats_" + var1.username.toLowerCase() + ".old");
        this.tempUnsentStatsFile = new File(var3, "stats_" + var1.username.toLowerCase() + "_unsent.tmp");
        this.tempStatsFile = new File(var3, "stats_" + var1.username.toLowerCase() + ".tmp");
        if (!var1.username.toLowerCase().equals(var1.username)) {
            this.renameFile(var3, "stats_" + var1.username + "_unsent.dat", this.unsentStatsFile);
            this.renameFile(var3, "stats_" + var1.username + ".dat", this.statsFile);
            this.renameFile(var3, "stats_" + var1.username + "_unsent.old", this.oldUnsentStatsFile);
            this.renameFile(var3, "stats_" + var1.username + ".old", this.oldStatsFile);
            this.renameFile(var3, "stats_" + var1.username + "_unsent.tmp", this.tempUnsentStatsFile);
            this.renameFile(var3, "stats_" + var1.username + ".tmp", this.tempStatsFile);
        }

        this.statHandler = var2;
        this.session = var1;
        if (this.unsentStatsFile.exists()) {
            var2.increment(this.loadStats(this.unsentStatsFile, this.tempUnsentStatsFile, this.oldUnsentStatsFile));
        }

        this.load();
    }

    private void renameFile(File var1, String var2, File var3) {
        File var4 = new File(var1, var2);
        if (var4.exists() && !var4.isDirectory() && !var3.exists()) {
            var4.renameTo(var3);
        }
    }

    private Map<Stat, Integer> loadStats(File var1, File var2, File var3) {
        if (var1.exists()) {
            return this.loadStats(var1);
        } else if (var3.exists()) {
            return this.loadStats(var3);
        } else {
            return var2.exists() ? this.loadStats(var2) : null;
        }
    }

    private Map<Stat, Integer> loadStats(File var1) {
        BufferedReader var2 = null;

        try {
            var2 = new BufferedReader(new FileReader(var1));
            String var3 = "";
            StringBuilder var4 = new StringBuilder();

            while ((var3 = var2.readLine()) != null) {
                var4.append(var3);
            }

            return PlayerStats.deserialize(var4.toString());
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

    private void save(Map<Stat, Integer> var1, File var2, File var3, File var4) {
        PrintWriter var5 = new PrintWriter(new FileWriter(var3, false));

        try {
            var5.print(PlayerStats.serialize(this.session.username, "local", var1));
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

    public void load() {
        if (this.busy) {
            throw new IllegalStateException("Can't get stats from server while StatsSyncher is busy!");
        }

        this.saveCooldown = 100;
        this.busy = true;
        new StatsSyncer__1(this).start();
    }

    public void save(Map<Stat, Integer> var1) {
        if (this.busy) {
            throw new IllegalStateException("Can't save stats while StatsSyncher is busy!");
        }

        this.saveCooldown = 100;
        this.busy = true;
        new StatsSyncer__2(this, var1).start();
    }

    public void saveUnsent(Map<Stat, Integer> var1) {
        int var2 = 30;

        while (this.busy && --var2 > 0) {
            try {
                Thread.sleep(100L);
            } catch (InterruptedException var10) {
                var10.printStackTrace();
            }
        }

        this.busy = true;

        try {
            this.save(var1, this.unsentStatsFile, this.tempUnsentStatsFile, this.oldUnsentStatsFile);
        } catch (Exception var8) {
            var8.printStackTrace();
        } finally {
            this.busy = false;
        }
    }

    public boolean canSave() {
        return this.saveCooldown <= 0 && !this.busy && this.unsentStats == null;
    }

    public void tick() {
        if (this.saveCooldown > 0) {
            this.saveCooldown--;
        }

        if (this.saveUnsentCooldown > 0) {
            this.saveUnsentCooldown--;
        }

        if (this.unsentStats != null) {
            this.statHandler.tickUnsent(this.unsentStats);
            this.unsentStats = null;
        }

        if (this.stats != null) {
            this.statHandler.tick(this.stats);
            this.stats = null;
        }
    }
}

