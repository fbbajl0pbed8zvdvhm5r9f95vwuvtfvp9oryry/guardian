package net.minecraft.world.level;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GameRules {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<Key<?>, Type<?>> GAME_RULE_TYPES = Maps.newTreeMap(Comparator.comparing((key) -> {
        return key.id;
    }));
    public static final Key<BooleanValue> RULE_DOFIRETICK = register("doFireTick", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_MOBGRIEFING = register("mobGriefing", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_KEEPINVENTORY = register("keepInventory", GameRules.BooleanValue.create(false));
    public static final Key<BooleanValue> RULE_DOMOBSPAWNING = register("doMobSpawning", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DOMOBLOOT = register("doMobLoot", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DOBLOCKDROPS = register("doTileDrops", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DOENTITYDROPS = register("doEntityDrops", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_COMMANDBLOCKOUTPUT = register("commandBlockOutput", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_NATURAL_REGENERATION = register("naturalRegeneration", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DAYLIGHT = register("doDaylightCycle", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_LOGADMINCOMMANDS = register("logAdminCommands", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_SHOWDEATHMESSAGES = register("showDeathMessages", GameRules.BooleanValue.create(true));
    public static final Key<IntegerValue> RULE_RANDOMTICKING = register("randomTickSpeed", GameRules.IntegerValue.create(3));
    public static final Key<BooleanValue> RULE_SENDCOMMANDFEEDBACK = register("sendCommandFeedback", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_REDUCEDDEBUGINFO = register("reducedDebugInfo", GameRules.BooleanValue.create(false, (minecraftServer, booleanValue) -> {
        byte b = booleanValue.get() ? 22 : 23;
        Iterator var3 = minecraftServer.getPlayerList().getPlayers().iterator();

        while(var3.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var3.next();
            serverPlayer.connection.send(new ClientboundEntityEventPacket(serverPlayer, (byte)b));
        }

    }));
    public static final Key<BooleanValue> RULE_SPECTATORSGENERATECHUNKS = register("spectatorsGenerateChunks", GameRules.BooleanValue.create(true));
    public static final Key<IntegerValue> RULE_SPAWN_RADIUS = register("spawnRadius", GameRules.IntegerValue.create(10));
    public static final Key<BooleanValue> RULE_DISABLE_ELYTRA_MOVEMENT_CHECK = register("disableElytraMovementCheck", GameRules.BooleanValue.create(false));
    public static final Key<IntegerValue> RULE_MAX_ENTITY_CRAMMING = register("maxEntityCramming", GameRules.IntegerValue.create(24));
    public static final Key<BooleanValue> RULE_WEATHER_CYCLE = register("doWeatherCycle", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_LIMITED_CRAFTING = register("doLimitedCrafting", GameRules.BooleanValue.create(false));
    public static final Key<IntegerValue> RULE_MAX_COMMAND_CHAIN_LENGTH = register("maxCommandChainLength", GameRules.IntegerValue.create(65536));
    public static final Key<BooleanValue> RULE_ANNOUNCE_ADVANCEMENTS = register("announceAdvancements", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DISABLE_RAIDS = register("disableRaids", GameRules.BooleanValue.create(false));
    public static final Key<BooleanValue> RULE_DOINSOMNIA = register("doInsomnia", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DO_IMMEDIATE_RESPAWN = register("doImmediateRespawn", GameRules.BooleanValue.create(false, (minecraftServer, booleanValue) -> {
        Iterator var2 = minecraftServer.getPlayerList().getPlayers().iterator();

        while(var2.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var2.next();
            serverPlayer.connection.send(new ClientboundGameEventPacket(11, booleanValue.get() ? 1.0F : 0.0F));
        }

    }));
    public static final Key<BooleanValue> RULE_DROWNING_DAMAGE = register("drowningDamage", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_FALL_DAMAGE = register("fallDamage", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_FIRE_DAMAGE = register("fireDamage", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DO_PATROL_SPAWNING = register("doPatrolSpawning", GameRules.BooleanValue.create(true));
    public static final Key<BooleanValue> RULE_DO_TRADER_SPAWNING = register("doTraderSpawning", GameRules.BooleanValue.create(true));
    private final Map<Key<?>, Value<?>> rules;

    private static <T extends Value<T>> Key<T> register(String string, Type<T> type) {
        Key<T> key = new Key(string);
        Type<?> type2 = (Type)GAME_RULE_TYPES.put(key, type);
        if (type2 != null) {
            throw new IllegalStateException("Duplicate game rule registration for " + string);
        } else {
            return key;
        }
    }

    public GameRules() {
        this.rules = (Map)GAME_RULE_TYPES.entrySet().stream().collect(ImmutableMap.toImmutableMap(Map.Entry::getKey, (entry) -> {
            return ((Type)entry.getValue()).createRule();
        }));
    }

    public <T extends Value<T>> T getRule(Key<T> key) {
        return (Value)this.rules.get(key);
    }

    public CompoundTag createTag() {
        CompoundTag compoundTag = new CompoundTag();
        this.rules.forEach((key, value) -> {
            compoundTag.putString(key.id, value.serialize());
        });
        return compoundTag;
    }

    public void loadFromTag(CompoundTag compoundTag) {
        this.rules.forEach((key, value) -> {
            if (compoundTag.contains(key.id)) {
                value.deserialize(compoundTag.getString(key.id));
            }

        });
    }

    public static void visitGameRuleTypes(GameRuleTypeVisitor gameRuleTypeVisitor) {
        GAME_RULE_TYPES.forEach((key, type) -> {
            cap(gameRuleTypeVisitor, key, type);
        });
    }

    private static <T extends Value<T>> void cap(GameRuleTypeVisitor gameRuleTypeVisitor, Key<?> key, Type<?> type) {
        gameRuleTypeVisitor.visit(key, type);
    }

    public boolean getBoolean(Key<BooleanValue> key) {
        return ((BooleanValue)this.getRule(key)).get();
    }

    public int getInt(Key<IntegerValue> key) {
        return ((IntegerValue)this.getRule(key)).get();
    }

    public static class BooleanValue extends Value<BooleanValue> {
        private boolean value;

        private static Type<BooleanValue> create(boolean bl, BiConsumer<MinecraftServer, BooleanValue> biConsumer) {
            return new Type(BoolArgumentType::bool, (type) -> {
                return new BooleanValue(type, bl);
            }, biConsumer);
        }

        private static Type<BooleanValue> create(boolean bl) {
            return create(bl, (minecraftServer, booleanValue) -> {
            });
        }

        public BooleanValue(Type<BooleanValue> type, boolean bl) {
            super(type);
            this.value = bl;
        }

        protected void updateFromArgument(CommandContext<CommandSourceStack> commandContext, String string) {
            this.value = BoolArgumentType.getBool(commandContext, string);
        }

        public boolean get() {
            return this.value;
        }

        public void set(boolean bl, @Nullable MinecraftServer minecraftServer) {
            this.value = bl;
            this.onChanged(minecraftServer);
        }

        protected String serialize() {
            return Boolean.toString(this.value);
        }

        protected void deserialize(String string) {
            this.value = Boolean.parseBoolean(string);
        }

        public int getCommandResult() {
            return this.value ? 1 : 0;
        }

        protected BooleanValue getSelf() {
            return this;
        }
    }

    public static class IntegerValue extends Value<IntegerValue> {
        private int value;

        private static Type<IntegerValue> create(int i, BiConsumer<MinecraftServer, IntegerValue> biConsumer) {
            return new Type(IntegerArgumentType::integer, (type) -> {
                return new IntegerValue(type, i);
            }, biConsumer);
        }

        private static Type<IntegerValue> create(int i) {
            return create(i, (minecraftServer, integerValue) -> {
            });
        }

        public IntegerValue(Type<IntegerValue> type, int i) {
            super(type);
            this.value = i;
        }

        protected void updateFromArgument(CommandContext<CommandSourceStack> commandContext, String string) {
            this.value = IntegerArgumentType.getInteger(commandContext, string);
        }

        public int get() {
            return this.value;
        }

        protected String serialize() {
            return Integer.toString(this.value);
        }

        protected void deserialize(String string) {
            this.value = safeParse(string);
        }

        private static int safeParse(String string) {
            if (!string.isEmpty()) {
                try {
                    return Integer.parseInt(string);
                } catch (NumberFormatException var2) {
                    GameRules.LOGGER.warn((String)"Failed to parse integer {}", (Object)string);
                }
            }

            return 0;
        }

        public int getCommandResult() {
            return this.value;
        }

        protected IntegerValue getSelf() {
            return this;
        }
    }

    public abstract static class Value<T extends Value<T>> {
        private final Type<T> type;

        public Value(Type<T> type) {
            this.type = type;
        }

        protected abstract void updateFromArgument(CommandContext<CommandSourceStack> var1, String var2);

        public void setFromArgument(CommandContext<CommandSourceStack> commandContext, String string) {
            this.updateFromArgument(commandContext, string);
            this.onChanged(((CommandSourceStack)commandContext.getSource()).getServer());
        }

        protected void onChanged(@Nullable MinecraftServer minecraftServer) {
            if (minecraftServer != null) {
                this.type.callback.accept(minecraftServer, this.getSelf());
            }

        }

        protected abstract void deserialize(String var1);

        protected abstract String serialize();

        public String toString() {
            return this.serialize();
        }

        public abstract int getCommandResult();

        protected abstract T getSelf();
    }

    public static class Type<T extends Value<T>> {
        private final Supplier<ArgumentType<?>> argument;
        private final Function<Type<T>, T> constructor;
        private final BiConsumer<MinecraftServer, T> callback;

        private Type(Supplier<ArgumentType<?>> supplier, Function<Type<T>, T> function, BiConsumer<MinecraftServer, T> biConsumer) {
            this.argument = supplier;
            this.constructor = function;
            this.callback = biConsumer;
        }

        public RequiredArgumentBuilder<CommandSourceStack, ?> createArgument(String string) {
            return Commands.argument(string, (ArgumentType)this.argument.get());
        }

        public T createRule() {
            return (Value)this.constructor.apply(this);
        }
    }

    public static final class Key<T extends Value<T>> {
        private final String id;

        public Key(String string) {
            this.id = string;
        }

        public String toString() {
            return this.id;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else {
                return object instanceof Key && ((Key)object).id.equals(this.id);
            }
        }

        public int hashCode() {
            return this.id.hashCode();
        }

        public String getId() {
            return this.id;
        }
    }

    @FunctionalInterface
    public interface GameRuleTypeVisitor {
        <T extends Value<T>> void visit(Key<T> var1, Type<T> var2);
    }
}

