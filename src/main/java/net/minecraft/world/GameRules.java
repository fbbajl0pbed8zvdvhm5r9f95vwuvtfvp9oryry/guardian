package net.minecraft.world;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.FunctionCommand;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;

public class GameRules {
    private static final TreeMap<String, GameRules.GameRule> BY_NAME = new TreeMap<>();
    private final TreeMap<String, GameRules.Value> values = new TreeMap<>();

    public GameRules() {
        for (Entry<String, GameRules.GameRule> entry : BY_NAME.entrySet()) {
            this.values.put(entry.getKey(), entry.getValue().getValue());
        }
    }

    public void set(String string, String string2) {
        GameRules.Value value = this.values.get(string);
        if (value != null) {
            value.set(string2);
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

    public GameRules.Value getValue(String string) {
        return this.values.get(string);
    }

    public static TreeMap<String, GameRules.GameRule> getAll() {
        return BY_NAME;
    }

    static {
        BY_NAME.put("doFireTick", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("mobGriefing", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("keepInventory", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("doMobSpawning", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("doMobLoot", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("doTileDrops", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("doEntityDrops", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("commandBlockOutput", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("naturalRegeneration", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("doDaylightCycle", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("logAdminCommands", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("showDeathMessages", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("randomTickSpeed", new GameRules.GameRule("3", GameRules.Type.NUMERICAL_VALUE));
        BY_NAME.put("sendCommandFeedback", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("reducedDebugInfo", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("spectatorsGenerateChunks", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("spawnRadius", new GameRules.GameRule("10", GameRules.Type.NUMERICAL_VALUE));
        BY_NAME.put("disableElytraMovementCheck", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("maxEntityCramming", new GameRules.GameRule("24", GameRules.Type.NUMERICAL_VALUE));
        BY_NAME.put("doWeatherCycle", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("doLimitedCrafting", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("maxCommandChainLength", new GameRules.GameRule("65536", GameRules.Type.NUMERICAL_VALUE));
        BY_NAME.put("announceAdvancements", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        BY_NAME.put("gameLoopFunction", new GameRules.GameRule("-", GameRules.Type.FUNCTION));
    }

    public static class GameRule {
        private final GameRules.Type type;
        private final String name;

        public GameRule(String string, GameRules.Type type) {
            this.type = type;
            this.name = string;
        }

        public GameRules.Value getValue() {
            return new GameRules.Value(this.name, this.type);
        }

        public GameRules.Type getType() {
            return this.type;
        }
    }

    public enum Type {
        ANY_VALUE(StringArgumentType::greedyString, (commandContext, string) -> commandContext.getArgument(string, String.class)),
        BOOLEAN_VALUE(BoolArgumentType::bool, (commandContext, string) -> commandContext.getArgument(string, Boolean.class).toString()),
        NUMERICAL_VALUE(IntegerArgumentType::integer, (commandContext, string) -> commandContext.getArgument(string, Integer.class).toString()),
        FUNCTION(IdentifierArgument::identifier, (commandContext, string) -> commandContext.getArgument(string, Identifier.class).toString()) {
            @Override
            public RequiredArgumentBuilder<CommandSourceStack, ?> argument(String string) {
                return super.argument(string).suggests(FunctionCommand.SUGGESTIONS);
            }
        };

        private final Supplier<ArgumentType<?>> argument;
        private final BiFunction<CommandContext<CommandSourceStack>, String, String> value;

        Type(Supplier<ArgumentType<?>> supplier, BiFunction<CommandContext<CommandSourceStack>, String, String> biFunction) {
            this.argument = supplier;
            this.value = biFunction;
        }

        public RequiredArgumentBuilder<CommandSourceStack, ?> argument(String string) {
            return CommandManager.argument(string, this.argument.get());
        }

        public void set(CommandContext<CommandSourceStack> commandContext, String string, GameRules.Value value) {
            value.set(this.value.apply(commandContext, string));
        }
    }

    public static class Value {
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

