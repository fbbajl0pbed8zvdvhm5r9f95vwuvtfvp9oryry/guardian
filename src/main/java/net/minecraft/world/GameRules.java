package net.minecraft.world;

import java.util.Set;
import java.util.TreeMap;
import net.minecraft.nbt.NbtCompound;

public class GameRules {
    private final TreeMap<String, GameRules.Value> values = new TreeMap<>();

    public GameRules() {
        this.add("doFireTick", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("mobGriefing", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("keepInventory", "false", GameRules.Type.BOOLEAN_VALUE);
        this.add("doMobSpawning", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("doMobLoot", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("doTileDrops", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("doEntityDrops", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("commandBlockOutput", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("naturalRegeneration", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("doDaylightCycle", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("logAdminCommands", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("showDeathMessages", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("randomTickSpeed", "3", GameRules.Type.NUMERICAL_VALUE);
        this.add("sendCommandFeedback", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("reducedDebugInfo", "false", GameRules.Type.BOOLEAN_VALUE);
        this.add("spectatorsGenerateChunks", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("spawnRadius", "10", GameRules.Type.NUMERICAL_VALUE);
        this.add("disableElytraMovementCheck", "false", GameRules.Type.BOOLEAN_VALUE);
        this.add("maxEntityCramming", "24", GameRules.Type.NUMERICAL_VALUE);
        this.add("doWeatherCycle", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("doLimitedCrafting", "false", GameRules.Type.BOOLEAN_VALUE);
        this.add("maxCommandChainLength", "65536", GameRules.Type.NUMERICAL_VALUE);
        this.add("announceAdvancements", "true", GameRules.Type.BOOLEAN_VALUE);
        this.add("gameLoopFunction", "-", GameRules.Type.FUNCTION);
    }

    public void add(String string, String string2, GameRules.Type type) {
        this.values.put(string, new GameRules.Value(string2, type));
    }

    public void set(String string, String string2) {
        GameRules.Value value = this.values.get(string);
        if (value != null) {
            value.set(string2);
        } else {
            this.add(string, string2, GameRules.Type.ANY_VALUE);
        }
    }

    public String get(String string) {
        GameRules.Value value = this.values.get(string);
        return value != null ? value.get() : "";
    }

    public boolean getBoolean(String string) {
        GameRules.Value value = this.values.get(string);
        return value != null ? value.getBoolean() : false;
    }

    public int getInt(String string) {
        GameRules.Value value = this.values.get(string);
        return value != null ? value.getInt() : 0;
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();

        for (String string : this.values.keySet()) {
            GameRules.Value value = this.values.get(string);
            nbtCompound.putString(string, value.get());
        }

        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        for (String string : nbtCompound.getKeys()) {
            this.set(string, nbtCompound.getString(string));
        }
    }

    public String[] getAll() {
        Set<String> set = this.values.keySet();
        return set.toArray(new String[set.size()]);
    }

    public boolean contains(String string) {
        return this.values.containsKey(string);
    }

    public boolean isType(String string, GameRules.Type type) {
        GameRules.Value value = this.values.get(string);
        return value != null && (value.getType() == type || type == GameRules.Type.ANY_VALUE);
    }

    public enum Type {
        ANY_VALUE,
        BOOLEAN_VALUE,
        NUMERICAL_VALUE,
        FUNCTION;
    }

    static class Value {
        private String value;
        private boolean booleanValue;
        private int intValue;
        private double doubleValue;
        private final GameRules.Type type;

        public Value(String string, GameRules.Type type) {
            this.type = type;
            this.set(string);
        }

        public void set(String string) {
            this.value = string;
            this.booleanValue = Boolean.parseBoolean(string);
            this.intValue = this.booleanValue ? 1 : 0;

            try {
                this.intValue = Integer.parseInt(string);
            } catch (NumberFormatException var4) {
            }

            try {
                this.doubleValue = Double.parseDouble(string);
            } catch (NumberFormatException var3) {
            }
        }

        public String get() {
            return this.value;
        }

        public boolean getBoolean() {
            return this.booleanValue;
        }

        public int getInt() {
            return this.intValue;
        }

        public GameRules.Type getType() {
            return this.type;
        }
    }
}

