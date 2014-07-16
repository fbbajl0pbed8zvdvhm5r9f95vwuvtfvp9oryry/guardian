package net.minecraft.world;

import java.util.TreeMap;
import net.minecraft.nbt.NbtCompound;

public class GameRules {
    private TreeMap values = new TreeMap();

    public GameRules() {
        this.add("doFireTick", "true");
        this.add("mobGriefing", "true");
        this.add("keepInventory", "false");
        this.add("doMobSpawning", "true");
        this.add("doMobLoot", "true");
        this.add("doTileDrops", "true");
        this.add("commandBlockOutput", "true");
        this.add("naturalRegeneration", "true");
        this.add("doDaylightCycle", "true");
        this.add("logAdminCommands", "true");
        this.add("showDeathMessages", "true");
        this.add("randomTickSpeed", "3");
        this.add("sendCommandFeedback", "true");
        this.add("reducedDebugInfo", "false");
    }

    public void add(String var1, String var2) {
        this.values.put(var1, new GameRules__Value(var2));
    }

    public void set(String var1, String var2) {
        GameRules__Value var3 = (GameRules__Value)this.values.get(var1);
        if (var3 != null) {
            var3.set(var2);
        } else {
            this.add(var1, var2);
        }
    }

    public String get(String var1) {
        GameRules__Value var2 = (GameRules__Value)this.values.get(var1);
        return var2 != null ? var2.get() : "";
    }

    public boolean getBoolean(String var1) {
        GameRules__Value var2 = (GameRules__Value)this.values.get(var1);
        return var2 != null ? var2.getBoolean() : false;
    }

    public int getInt(String var1) {
        GameRules__Value var2 = (GameRules__Value)this.values.get(var1);
        return var2 != null ? var2.getInt() : 0;
    }

    public NbtCompound toNbt() {
        NbtCompound var1 = new NbtCompound();

        for (String var3 : this.values.keySet()) {
            GameRules__Value var4 = (GameRules__Value)this.values.get(var3);
            var1.putString(var3, var4.get());
        }

        return var1;
    }

    public void readNbt(NbtCompound var1) {
        for (String var4 : var1.getKeys()) {
            String var5 = var4;
            String var6 = var1.getString(var4);
            this.set(var5, var6);
        }
    }

    public String[] getAll() {
        return this.values.keySet().toArray(new String[0]);
    }

    public boolean contains(String var1) {
        return this.values.containsKey(var1);
    }
}

