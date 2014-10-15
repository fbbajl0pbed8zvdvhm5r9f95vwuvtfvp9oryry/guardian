package net.minecraft.world;

import java.util.Set;
import java.util.TreeMap;
import net.minecraft.class_2166;
import net.minecraft.nbt.NbtCompound;

public class GameRuleManager {
    private TreeMap gameRules = new TreeMap();

    public GameRuleManager() {
        this.method_4669("doFireTick", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("mobGriefing", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("keepInventory", "false", class_2166.BOOLEAN_VALUE);
        this.method_4669("doMobSpawning", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("doMobLoot", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("doTileDrops", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("doEntityDrops", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("commandBlockOutput", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("naturalRegeneration", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("doDaylightCycle", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("logAdminCommands", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("showDeathMessages", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("randomTickSpeed", "3", class_2166.NUMERICAL_VALUE);
        this.method_4669("sendCommandFeedback", "true", class_2166.BOOLEAN_VALUE);
        this.method_4669("reducedDebugInfo", "false", class_2166.BOOLEAN_VALUE);
    }

    public void method_4669(String var1, String var2, class_2166 var3) {
        this.gameRules.put(var1, new class_1440(var2, var3));
    }

    public void setGameRule(String var1, String var2) {
        class_1440 var3 = (class_1440)this.gameRules.get(var1);
        if (var3 != null) {
            var3.method_4676(var2);
        } else {
            this.method_4669(var1, var2, class_2166.ANY_VALUE);
        }
    }

    public String getString(String var1) {
        class_1440 var2 = (class_1440)this.gameRules.get(var1);
        return var2 != null ? var2.method_4675() : "";
    }

    public boolean getBoolean(String var1) {
        class_1440 var2 = (class_1440)this.gameRules.get(var1);
        return var2 != null ? var2.method_4677() : false;
    }

    public int getInt(String var1) {
        class_1440 var2 = (class_1440)this.gameRules.get(var1);
        return var2 != null ? var2.method_8476() : 0;
    }

    public NbtCompound getNbt() {
        NbtCompound var1 = new NbtCompound();

        for (String var3 : this.gameRules.keySet()) {
            class_1440 var4 = (class_1440)this.gameRules.get(var3);
            var1.putString(var3, var4.method_4675());
        }

        return var1;
    }

    public void setNbt(NbtCompound var1) {
        for (String var4 : var1.getKeys()) {
            String var5 = var4;
            String var6 = var1.getString(var4);
            this.setGameRule(var5, var6);
        }
    }

    public String[] method_4670() {
        Set var1 = this.gameRules.keySet();
        return var1.toArray(new String[var1.size()]);
    }

    public boolean contains(String var1) {
        return this.gameRules.containsKey(var1);
    }

    public boolean method_8474(String var1, class_2166 var2) {
        class_1440 var3 = (class_1440)this.gameRules.get(var1);
        return var3 != null && (var3.method_8477() == var2 || var2 == class_2166.ANY_VALUE);
    }
}

