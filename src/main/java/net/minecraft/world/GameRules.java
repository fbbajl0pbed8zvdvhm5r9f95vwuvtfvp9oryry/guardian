package net.minecraft.world;

import java.util.Set;
import java.util.TreeMap;
import net.minecraft.nbt.NbtCompound;

public class GameRules {
    private TreeMap values = new TreeMap();

    public GameRules() {
        this.add("doFireTick", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("mobGriefing", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("keepInventory", "false", GameRules__Type.BOOLEAN_VALUE);
        this.add("doMobSpawning", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("doMobLoot", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("doTileDrops", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("doEntityDrops", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("commandBlockOutput", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("naturalRegeneration", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("doDaylightCycle", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("logAdminCommands", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("showDeathMessages", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("randomTickSpeed", "3", GameRules__Type.NUMERICAL_VALUE);
        this.add("sendCommandFeedback", "true", GameRules__Type.BOOLEAN_VALUE);
        this.add("reducedDebugInfo", "false", GameRules__Type.BOOLEAN_VALUE);
    }

    public void add(String var1, String var2, GameRules__Type var3) {
        this.values.put(var1, new GameRules__Value(var2, var3));
    }

    public void set(String var1, String var2) {
        GameRules__Value var3 = (GameRules__Value)this.values.get(var1);
        if (var3 != null) {
            var3.set(var2);
        } else {
            this.add(var1, var2, GameRules__Type.ANY_VALUE);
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
        Set var1 = this.values.keySet();
        return var1.toArray(new String[var1.size()]);
    }

    public boolean contains(String var1) {
        return this.values.containsKey(var1);
    }

    public boolean isType(String var1, GameRules__Type var2) {
        GameRules__Value var3 = (GameRules__Value)this.values.get(var1);
        return var3 != null && (var3.getType() == var2 || var2 == GameRules__Type.ANY_VALUE);
    }
}

