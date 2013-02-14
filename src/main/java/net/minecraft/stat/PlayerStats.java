package net.minecraft.stat;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.jdom.JsonRootNode;
import argo.jdom.JsonStringNode;
import argo.saj.InvalidSyntaxException;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Session;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.util.MD5MessageDigest;

@Environment(EnvType.CLIENT)
public class PlayerStats {
    private Map<Stat, Integer> stats = new HashMap<>();
    private Map<Stat, Integer> unsentStats = new HashMap<>();
    private boolean dirty = false;
    private StatsSyncer syncer;

    public PlayerStats(Session var1, File var2) {
        File var3 = new File(var2, "stats");
        if (!var3.exists()) {
            var3.mkdir();
        }

        for (File var7 : var2.listFiles()) {
            if (var7.getName().startsWith("stats_") && var7.getName().endsWith(".dat")) {
                File var8 = new File(var3, var7.getName());
                if (!var8.exists()) {
                    System.out.println("Relocating " + var7.getName());
                    var7.renameTo(var8);
                }
            }
        }

        this.syncer = new StatsSyncer(var1, this, var3);
    }

    public void increment(Stat var1, int var2) {
        this.doIncrement(this.unsentStats, var1, var2);
        this.doIncrement(this.stats, var1, var2);
        this.dirty = true;
    }

    private void doIncrement(Map<Stat, Integer> var1, Stat var2, int var3) {
        Integer var4 = (Integer)var1.get(var2);
        int var5 = var4 == null ? 0 : var4;
        var1.put(var2, var5 + var3);
    }

    public Map<Stat, Integer> getUnsent() {
        return new HashMap<>(this.unsentStats);
    }

    public void increment(Map<Stat, Integer> var1) {
        if (var1 != null) {
            this.dirty = true;

            for (Stat var3 : var1.keySet()) {
                this.doIncrement(this.unsentStats, var3, (Integer)var1.get(var3));
                this.doIncrement(this.stats, var3, (Integer)var1.get(var3));
            }
        }
    }

    public void tick(Map<Stat, Integer> var1) {
        if (var1 != null) {
            for (Stat var3 : var1.keySet()) {
                Integer var4 = this.unsentStats.get(var3);
                int var5 = var4 == null ? 0 : var4;
                this.stats.put(var3, (Integer)var1.get(var3) + var5);
            }
        }
    }

    public void tickUnsent(Map<Stat, Integer> var1) {
        if (var1 != null) {
            this.dirty = true;

            for (Stat var3 : var1.keySet()) {
                this.doIncrement(this.unsentStats, var3, (Integer)var1.get(var3));
            }
        }
    }

    public static Map<Stat, Integer> deserialize(String var0) {
        HashMap var1 = new HashMap();

        try {
            String var2 = "local";
            StringBuilder var3 = new StringBuilder();
            JsonRootNode var4 = new JdomParser().parse(var0);

            for (JsonNode var7 : var4.getArrayNode("stats-change")) {
                Map var8 = var7.getFields();
                Entry var9 = (Entry)var8.entrySet().iterator().next();
                int var10 = Integer.parseInt(((JsonStringNode)var9.getKey()).getText());
                int var11 = Integer.parseInt(((JsonNode)var9.getValue()).getText());
                Stat var12 = Stats.byKey(var10);
                if (var12 == null) {
                    System.out.println(var10 + " is not a valid stat, creating place-holder");
                    var12 = new UnknownStat(var10).register();
                }

                var3.append(Stats.byKey(var10).uuid).append(",");
                var3.append(var11).append(",");
                var1.put(var12, var11);
            }

            MD5MessageDigest var14 = new MD5MessageDigest(var2);
            String var15 = var14.digest(var3.toString());
            if (!var15.equals(var4.getStringValue("checksum"))) {
                System.out.println("CHECKSUM MISMATCH");
                return null;
            }
        } catch (InvalidSyntaxException var13) {
            var13.printStackTrace();
        }

        return var1;
    }

    public static String serialize(String var0, String var1, Map<Stat, Integer> var2) {
        StringBuilder var3 = new StringBuilder();
        StringBuilder var4 = new StringBuilder();
        boolean var5 = true;
        var3.append("{\r\n");
        if (var0 != null && var1 != null) {
            var3.append("  \"user\":{\r\n");
            var3.append("    \"name\":\"").append(var0).append("\",\r\n");
            var3.append("    \"sessionid\":\"").append(var1).append("\"\r\n");
            var3.append("  },\r\n");
        }

        var3.append("  \"stats-change\":[");

        for (Stat var7 : var2.keySet()) {
            if (var5) {
                var5 = false;
            } else {
                var3.append("},");
            }

            var3.append("\r\n    {\"").append(var7.id).append("\":").append(var2.get(var7));
            var4.append(var7.uuid).append(",");
            var4.append(var2.get(var7)).append(",");
        }

        if (!var5) {
            var3.append("}");
        }

        MD5MessageDigest var8 = new MD5MessageDigest(var1);
        var3.append("\r\n  ],\r\n");
        var3.append("  \"checksum\":\"").append(var8.digest(var4.toString())).append("\"\r\n");
        var3.append("}");
        return var3.toString();
    }

    public boolean hasAchievement(AchievementStat var1) {
        return this.stats.containsKey(var1);
    }

    public boolean hasParentAchievement(AchievementStat var1) {
        return var1.parent == null || this.hasAchievement(var1.parent);
    }

    public int get(Stat var1) {
        Integer var2 = this.stats.get(var1);
        return var2 == null ? 0 : var2;
    }

    public void save() {
        this.syncer.saveUnsent(this.getUnsent());
    }

    public void tick() {
        if (this.dirty && this.syncer.canSave()) {
            this.syncer.save(this.getUnsent());
        }

        this.syncer.tick();
    }
}

