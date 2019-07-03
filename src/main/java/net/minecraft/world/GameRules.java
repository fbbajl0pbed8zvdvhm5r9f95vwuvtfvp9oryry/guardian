package net.minecraft.world;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Comparator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameRules {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<GameRules.Key<?>, GameRules.Type<?>> BY_KEY = Maps.newTreeMap(Comparator.comparing(key -> key.name));
    public static final GameRules.Key<GameRules.BooleanValue> DO_FIRE_TICK = register("doFireTick", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> MOB_GRIEFING = register("mobGriefing", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> KEEP_INVENTORY = register("keepInventory", GameRules.BooleanValue.of(false));
    public static final GameRules.Key<GameRules.BooleanValue> DO_MOB_SPAWNING = register("doMobSpawning", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> DO_MOB_LOOT = register("doMobLoot", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> DO_TILE_DROPS = register("doTileDrops", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> DO_ENTITY_DROPS = register("doEntityDrops", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> COMMAND_BLOCK_OUTPUT = register("commandBlockOutput", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> NATURAL_REGENERATION = register("naturalRegeneration", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> DO_DAYLIGHT_CYCLE = register("doDaylightCycle", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> LOG_ADMIN_COMMANDS = register("logAdminCommands", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> SHOW_DEATH_MESSAGES = register("showDeathMessages", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.IntegerValue> RANDOM_TICK_SPEED = register("randomTickSpeed", GameRules.IntegerValue.of(3));
    public static final GameRules.Key<GameRules.BooleanValue> SEND_COMMAND_FEEDBACK = register("sendCommandFeedback", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> REDUCED_DEBUG_INFO = register(
        "reducedDebugInfo", GameRules.BooleanValue.of(false, (minecraftServer, booleanValue) -> {
            byte b = (byte)(booleanValue.get() ? 22 : 23);

            for (ServerPlayerEntity serverPlayerEntity : minecraftServer.getPlayerManager().getAll()) {
                serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, b));
            }
        })
    );
    public static final GameRules.Key<GameRules.BooleanValue> SPECTATORS_GENERATE_CHUNKS = register("spectatorsGenerateChunks", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.IntegerValue> SPAWN_RADIUS = register("spawnRadius", GameRules.IntegerValue.of(10));
    public static final GameRules.Key<GameRules.BooleanValue> DISABLE_ELYTRA_MOVEMENT_CHECK = register(
        "disableElytraMovementCheck", GameRules.BooleanValue.of(false)
    );
    public static final GameRules.Key<GameRules.IntegerValue> MAX_ENTITY_CRAMMING = register("maxEntityCramming", GameRules.IntegerValue.of(24));
    public static final GameRules.Key<GameRules.BooleanValue> DO_WEATHER_CYCLE = register("doWeatherCycle", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> DO_LIMITED_CRAFTING = register("doLimitedCrafting", GameRules.BooleanValue.of(false));
    public static final GameRules.Key<GameRules.IntegerValue> MAX_COMMAND_CHAIN_LENGTH = register("maxCommandChainLength", GameRules.IntegerValue.of(65536));
    public static final GameRules.Key<GameRules.BooleanValue> ANNOUNCE_ADVANCEMENTS = register("announceAdvancements", GameRules.BooleanValue.of(true));
    public static final GameRules.Key<GameRules.BooleanValue> DISABLE_RAIDS = register("disableRaids", GameRules.BooleanValue.of(false));
    private final Map<GameRules.Key<?>, GameRules.Value<?>> values = BY_KEY.entrySet()
        .stream()
        .collect(ImmutableMap.toImmutableMap(Entry::getKey, entry -> entry.getValue().create()));

    private static <T extends GameRules.Value<T>> GameRules.Key<T> register(String string, GameRules.Type<T> type) {
        GameRules.Key<T> key = new GameRules.Key<>(string);
        GameRules.Type<?> type2 = BY_KEY.put(key, type);
        if (type2 != null) {
            throw new IllegalStateException("Duplicate game rule registration for " + string);
        } else {
            return key;
        }
    }

    public <T extends GameRules.Value<T>> T get(GameRules.Key<T> key) {
        return (T)this.values.get(key);
    }

    public NbtCompound toNbt() {
        NbtCompound nbtCompound = new NbtCompound();
        this.values.forEach((key, value) -> nbtCompound.putString(key.name, value.serialize()));
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.values.forEach((key, value) -> value.deserialize(nbtCompound.getString(key.name)));
    }

    public static void visit(GameRules.Visitor visitor) {
        BY_KEY.forEach((key, type) -> visit(visitor, (GameRules.Key<?>)key, (GameRules.Type<?>)type));
    }

    private static <T extends GameRules.Value<T>> void visit(GameRules.Visitor visitor, GameRules.Key<?> key, GameRules.Type<?> type) {
        GameRules.Key<T> key2 = (GameRules.Key<T>)key;
        GameRules.Type<T> type2 = (GameRules.Type<T>)type;
        visitor.visit(key2, type2);
    }

    public boolean getBoolean(GameRules.Key<GameRules.BooleanValue> key) {
        return this.get(key).get();
    }

    public int getInt(GameRules.Key<GameRules.IntegerValue> key) {
        return this.get(key).get();
    }

    public static class BooleanValue extends GameRules.Value<GameRules.BooleanValue> {
        private boolean value;

        private static GameRules.Type<GameRules.BooleanValue> of(boolean bl, BiConsumer<MinecraftServer, GameRules.BooleanValue> biConsumer) {
            return new GameRules.Type<>(BoolArgumentType::bool, type -> new GameRules.BooleanValue(type, bl), biConsumer);
        }

        private static GameRules.Type<GameRules.BooleanValue> of(boolean bl) {
            return of(bl, (minecraftServer, booleanValue) -> {});
        }

        public BooleanValue(GameRules.Type<GameRules.BooleanValue> type, boolean bl) {
            super(type);
            this.value = bl;
        }

        @Override
        protected void set(CommandContext<CommandSourceStack> commandContext, String string) {
            this.value = BoolArgumentType.getBool(commandContext, string);
        }

        public boolean get() {
            return this.value;
        }

        public void set(boolean bl, @Nullable MinecraftServer minecraftServer) {
            this.value = bl;
            this.onChanged(minecraftServer);
        }

        @Override
        protected String serialize() {
            return Boolean.toString(this.value);
        }

        @Override
        protected void deserialize(String string) {
            this.value = Boolean.parseBoolean(string);
        }

        @Override
        public int getCommandResult() {
            return this.value ? 1 : 0;
        }

        protected GameRules.BooleanValue self() {
            return this;
        }
    }

    public static class IntegerValue extends GameRules.Value<GameRules.IntegerValue> {
        private int value;

        private static GameRules.Type<GameRules.IntegerValue> of(int i, BiConsumer<MinecraftServer, GameRules.IntegerValue> biConsumer) {
            return new GameRules.Type<>(IntegerArgumentType::integer, type -> new GameRules.IntegerValue(type, i), biConsumer);
        }

        private static GameRules.Type<GameRules.IntegerValue> of(int i) {
            return of(i, (minecraftServer, integerValue) -> {});
        }

        public IntegerValue(GameRules.Type<GameRules.IntegerValue> type, int i) {
            super(type);
            this.value = i;
        }

        @Override
        protected void set(CommandContext<CommandSourceStack> commandContext, String string) {
            this.value = IntegerArgumentType.getInteger(commandContext, string);
        }

        public int get() {
            return this.value;
        }

        @Override
        protected String serialize() {
            return Integer.toString(this.value);
        }

        @Override
        protected void deserialize(String string) {
            this.value = parseInt(string);
        }

        private static int parseInt(String string) {
            if (!string.isEmpty()) {
                try {
                    return Integer.parseInt(string);
                } catch (NumberFormatException numberFormatException) {
                    GameRules.LOGGER.warn("Failed to parse integer {}", string);
                }
            }

            return 0;
        }

        @Override
        public int getCommandResult() {
            return this.value;
        }

        protected GameRules.IntegerValue self() {
            return this;
        }
    }

    public static final class Key<T extends GameRules.Value<T>> {
        private final String name;

        public Key(String string) {
            this.name = string;
        }

        @Override
        public String toString() {
            return this.name;
        }

        @Override
        public boolean equals(Object object) {
            return this == object ? true : object instanceof GameRules.Key && ((GameRules.Key)object).name.equals(this.name);
        }

        @Override
        public int hashCode() {
            return this.name.hashCode();
        }

        public String getName() {
            return this.name;
        }
    }

    public static class Type<T extends GameRules.Value<T>> {
        private final Supplier<ArgumentType<?>> argument;
        private final Function<GameRules.Type<T>, T> constructor;
        private final BiConsumer<MinecraftServer, T> callback;

        private Type(Supplier<ArgumentType<?>> supplier, Function<GameRules.Type<T>, T> function, BiConsumer<MinecraftServer, T> biConsumer) {
            this.argument = supplier;
            this.constructor = function;
            this.callback = biConsumer;
        }

        public RequiredArgumentBuilder<CommandSourceStack, ?> argument(String string) {
            return CommandManager.argument(string, this.argument.get());
        }

        public T create() {
            return this.constructor.apply(this);
        }
    }

    public abstract static class Value<T extends GameRules.Value<T>> {
        private final GameRules.Type<T> type;

        public Value(GameRules.Type<T> type) {
            this.type = type;
        }

        protected abstract void set(CommandContext<CommandSourceStack> commandContext, String string);

        public void setAndNotify(CommandContext<CommandSourceStack> commandContext, String string) {
            this.set(commandContext, string);
            this.onChanged(commandContext.getSource().getServer());
        }

        protected void onChanged(@Nullable MinecraftServer minecraftServer) {
            if (minecraftServer != null) {
                this.type.callback.accept(minecraftServer, this.self());
            }
        }

        protected abstract void deserialize(String string);

        protected abstract String serialize();

        @Override
        public String toString() {
            return this.serialize();
        }

        public abstract int getCommandResult();

        protected abstract T self();
    }

    @FunctionalInterface
    public interface Visitor {
        <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type);
    }
}

