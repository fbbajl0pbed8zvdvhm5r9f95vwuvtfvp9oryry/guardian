package net.minecraft.stat;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.client.class_1551;
import net.minecraft.client.class_276;
import net.minecraft.client.class_287;
import net.minecraft.client.class_311;
import net.minecraft.client.class_312;
import net.minecraft.client.class_315;
import net.minecraft.client.class_626;
import net.minecraft.client.class_827;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class StatHandler {
    private Map field_2280 = new HashMap();
    private Map field_2281 = new HashMap();
    private boolean field_2282 = false;
    private class_626 field_2283;

    public StatHandler(Session var1, File var2) {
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

        this.field_2283 = new class_626(var1, this, var3);
    }

    public void method_1730(Stat var1, int var2) {
        this.method_1733(this.field_2281, var1, var2);
        this.method_1733(this.field_2280, var1, var2);
        this.field_2282 = true;
    }

    private void method_1733(Map var1, Stat var2, int var3) {
        Integer var4 = (Integer)var1.get(var2);
        int var5 = var4 == null ? 0 : var4;
        var1.put(var2, var5 + var3);
    }

    public Map method_1734() {
        return new HashMap(this.field_2281);
    }

    public void method_1732(Map var1) {
        if (var1 != null) {
            this.field_2282 = true;

            for (Stat var3 : var1.keySet()) {
                this.method_1733(this.field_2281, var3, (Integer)var1.get(var3));
                this.method_1733(this.field_2280, var3, (Integer)var1.get(var3));
            }
        }
    }

    public void method_1737(Map var1) {
        if (var1 != null) {
            for (Stat var3 : var1.keySet()) {
                Integer var4 = (Integer)this.field_2281.get(var3);
                int var5 = var4 == null ? 0 : var4;
                this.field_2280.put(var3, (Integer)var1.get(var3) + var5);
            }
        }
    }

    public void method_1738(Map var1) {
        if (var1 != null) {
            this.field_2282 = true;

            for (Stat var3 : var1.keySet()) {
                this.method_1733(this.field_2281, var3, (Integer)var1.get(var3));
            }
        }
    }

    public static Map method_1736(String var0) {
        HashMap var1 = new HashMap();

        try {
            String var2 = "local";
            StringBuilder var3 = new StringBuilder();
            class_311 var4 = new class_276().method_688(var0);

            for (class_287 var7 : var4.method_706("stats-change")) {
                Map var8 = var7.method_708();
                Entry var9 = (Entry)var8.entrySet().iterator().next();
                int var10 = Integer.parseInt(((class_312)var9.getKey()).method_707());
                int var11 = Integer.parseInt(((class_287)var9.getValue()).method_707());
                Stat var12 = Stats.getStat(var10);
                if (var12 == null) {
                    System.out.println(var10 + " is not a valid stat, creating place-holder");
                    var12 = new class_1551(var10).addStat();
                }

                var3.append(Stats.getStat(var10).field_3013).append(",");
                var3.append(var11).append(",");
                var1.put(var12, var11);
            }

            class_827 var14 = new class_827(var2);
            String var15 = var14.method_2293(var3.toString());
            if (!var15.equals(var4.method_704("checksum"))) {
                System.out.println("CHECKSUM MISMATCH");
                return null;
            }
        } catch (class_315 var13) {
            var13.printStackTrace();
        }

        return var1;
    }

    public static String method_1731(String var0, String var1, Map var2) {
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
            var4.append(var7.field_3013).append(",");
            var4.append(var2.get(var7)).append(",");
        }

        if (!var5) {
            var3.append("}");
        }

        class_827 var8 = new class_827(var1);
        var3.append("\r\n  ],\r\n");
        var3.append("  \"checksum\":\"").append(var8.method_2293(var4.toString())).append("\"\r\n");
        var3.append("}");
        return var3.toString();
    }

    public boolean method_1728(Achievement var1) {
        return this.field_2280.containsKey(var1);
    }

    public boolean hasParentAchievement(Achievement var1) {
        return var1.parent == null || this.method_1728(var1.parent);
    }

    public int getStatLevel(Stat var1) {
        Integer var2 = (Integer)this.field_2280.get(var1);
        return var2 == null ? 0 : var2;
    }

    public void method_1739() {
        this.field_2283.method_1755(this.method_1734());
    }

    public void method_1740() {
        if (this.field_2282 && this.field_2283.method_1753()) {
            this.field_2283.method_1749(this.method_1734());
        }

        this.field_2283.method_1757();
    }
}

