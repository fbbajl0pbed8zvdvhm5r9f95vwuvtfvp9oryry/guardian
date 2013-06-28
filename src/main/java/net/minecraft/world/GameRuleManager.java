package net.minecraft.world;

import java.util.TreeMap;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

public class GameRuleManager {
    private TreeMap gameRules = new TreeMap();

    public GameRuleManager() {
        this.method_4669("doFireTick", "true");
        this.method_4669("mobGriefing", "true");
        this.method_4669("keepInventory", "false");
        this.method_4669("doMobSpawning", "true");
        this.method_4669("doMobLoot", "true");
        this.method_4669("doTileDrops", "true");
        this.method_4669("commandBlockOutput", "true");
        this.method_4669("naturalRegeneration", "true");
        this.method_4669("doDaylightCycle", "true");
    }

    public void method_4669(String var1, String var2) {
        this.gameRules.put(var1, new class_1440(var2));
    }

    public void setGameRule(String var1, String var2) {
        class_1440 var3 = (class_1440)this.gameRules.get(var1);
        if (var3 != null) {
            var3.method_4676(var2);
        } else {
            this.method_4669(var1, var2);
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

    public NbtCompound getNbt() {
        NbtCompound var1 = new NbtCompound("GameRules");

        for (String var3 : this.gameRules.keySet()) {
            class_1440 var4 = (class_1440)this.gameRules.get(var3);
            var1.putString(var3, var4.method_4675());
        }

        return var1;
    }

    public void setNbt(NbtCompound var1) {
        for (NbtElement var4 : var1.values()) {
            String var5 = var4.getName();
            String var6 = var1.getString(var4.getName());
            this.setGameRule(var5, var6);
        }
    }

    public String[] method_4670() {
        return this.gameRules.keySet().toArray(new String[0]);
    }

    public boolean contains(String var1) {
        return this.gameRules.containsKey(var1);
    }
}

