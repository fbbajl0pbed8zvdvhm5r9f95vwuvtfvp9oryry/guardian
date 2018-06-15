package net.minecraft.world;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.Utils;

public class GameRules {
    private static final TreeMap<String, GameRules.GameRule> BY_NAME = Utils.make(new TreeMap<>(), treeMap -> {
        treeMap.put("doFireTick", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("mobGriefing", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("keepInventory", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("doMobSpawning", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("doMobLoot", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("doTileDrops", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("doEntityDrops", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("commandBlockOutput", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("naturalRegeneration", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("doDaylightCycle", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("logAdminCommands", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("showDeathMessages", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("randomTickSpeed", new GameRules.GameRule("3", GameRules.Type.NUMERICAL_VALUE));
        treeMap.put("sendCommandFeedback", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("reducedDebugInfo", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE, (minecraftServer, value) -> {
            byte b = (byte)(value.getBoolean() ? 22 : 23);

            for (ServerPlayerEntity serverPlayerEntity : minecraftServer.getPlayerManager().getAll()) {
                serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, b));
            }
        }));
        treeMap.put("spectatorsGenerateChunks", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("spawnRadius", new GameRules.GameRule("10", GameRules.Type.NUMERICAL_VALUE));
        treeMap.put("disableElytraMovementCheck", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("maxEntityCramming", new GameRules.GameRule("24", GameRules.Type.NUMERICAL_VALUE));
        treeMap.put("doWeatherCycle", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("doLimitedCrafting", new GameRules.GameRule("false", GameRules.Type.BOOLEAN_VALUE));
        treeMap.put("maxCommandChainLength", new GameRules.GameRule("65536", GameRules.Type.NUMERICAL_VALUE));
        treeMap.put("announceAdvancements", new GameRules.GameRule("true", GameRules.Type.BOOLEAN_VALUE));
    });
    private final TreeMap<String, GameRules.Value> values = new TreeMap<>();

    public GameRules() {
        for (Entry<String, GameRules.GameRule> entry : BY_NAME.entrySet()) {
            this.values.put(entry.getKey(), entry.getValue().getValue());
        }
    }

    public void set(String string, String string2, @Nullable MinecraftServer minecraftServer) {
        GameRules.Value value = this.values.get(string);
        if (value != null) {
            value.set(string2, minecraftServer);
        }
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
            this.set(string, nbtCompound.getString(string), null);
        }
    }

    public GameRules.Value getValue(String string) {
        return this.values.get(string);
    }

    public static TreeMap<String, GameRules.GameRule> getAll() {
        return BY_NAME;
    }

    public static class GameRule {
        private final GameRules.Type type;
        private final String name;
        private final BiConsumer<MinecraftServer, GameRules.Value> callback;

        public GameRule(String string, GameRules.Type type) {
            this(string, type, (minecraftServer, value) -> {});
        }

        public GameRule(String string, GameRules.Type type, BiConsumer<MinecraftServer, GameRules.Value> biConsumer) {
            this.type = type;
            this.name = string;
            this.callback = biConsumer;
        }

        public GameRules.Value getValue() {
            return new GameRules.Value(this.name, this.type, this.callback);
        }

        public GameRules.Type getType() {
            return this.type;
        }
    }

    public enum Type {
        ANY_VALUE(StringArgumentType::greedyString, (commandContext, string) -> commandContext.getArgument(string, String.class)),
        BOOLEAN_VALUE(BoolArgumentType::bool, (commandContext, string) -> commandContext.getArgument(string, Boolean.class).toString()),
        NUMERICAL_VALUE(IntegerArgumentType::integer, (commandContext, string) -> commandContext.getArgument(string, Integer.class).toString());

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
            value.set(this.value.apply(commandContext, string), commandContext.getSource().getServer());
        }
    }

    public static class Value {
        private String value;
        private boolean booleanValue;
        private int intValue;
        private double doubleValue;
        private final GameRules.Type type;
        private final BiConsumer<MinecraftServer, GameRules.Value> listener;

        public Value(String string, GameRules.Type type, BiConsumer<MinecraftServer, GameRules.Value> biConsumer) {
            this.type = type;
            this.listener = biConsumer;
            this.set(string, null);
        }

        public void set(String string, @Nullable MinecraftServer minecraftServer) {
            this.value = string;
            this.booleanValue = Boolean.parseBoolean(string);
            this.intValue = this.booleanValue ? 1 : 0;

            try {
                this.intValue = Integer.parseInt(string);
            } catch (NumberFormatException var5) {
            }

            try {
                this.doubleValue = Double.parseDouble(string);
            } catch (NumberFormatException var4) {
            }

            if (minecraftServer != null) {
                this.listener.accept(minecraftServer, this);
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

