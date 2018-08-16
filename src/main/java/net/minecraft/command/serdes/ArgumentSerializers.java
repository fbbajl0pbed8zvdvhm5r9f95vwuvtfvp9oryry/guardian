package net.minecraft.command.serdes;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.command.argument.AnchorArgument;
import net.minecraft.command.argument.AxesArgument;
import net.minecraft.command.argument.BlockArgument;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.BlockPredicateArgument;
import net.minecraft.command.argument.ColorArgument;
import net.minecraft.command.argument.ColumnPosArgument;
import net.minecraft.command.argument.DimensionTypeArgument;
import net.minecraft.command.argument.EnchantmentArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.EntitySummonArgument;
import net.minecraft.command.argument.FunctionArgument;
import net.minecraft.command.argument.GameProfileArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.ItemArgument;
import net.minecraft.command.argument.ItemPredicateArgument;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.command.argument.NbtPathArgument;
import net.minecraft.command.argument.ObjectiveArgument;
import net.minecraft.command.argument.OperationArgument;
import net.minecraft.command.argument.ParticleArgument;
import net.minecraft.command.argument.RangeArgument;
import net.minecraft.command.argument.RotationArgument;
import net.minecraft.command.argument.ScoreHolderArgument;
import net.minecraft.command.argument.ScoreboardCriterionArgument;
import net.minecraft.command.argument.ScoreboardDisplaySlotArgument;
import net.minecraft.command.argument.SlotArgument;
import net.minecraft.command.argument.StatusEffectArgument;
import net.minecraft.command.argument.TeamArgument;
import net.minecraft.command.argument.TextArgument;
import net.minecraft.command.argument.Vec2fArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ArgumentSerializers {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<Class<?>, ArgumentSerializers.Entry<?>> BY_TYPE = Maps.newHashMap();
    private static final Map<Identifier, ArgumentSerializers.Entry<?>> BY_NAME = Maps.newHashMap();

    public static <T extends ArgumentType<?>> void register(Identifier identifier, Class<T> class_, ArgumentSerializer<T> argumentSerializer) {
        if (BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Class " + class_.getName() + " already has a serializer!");
        }

        if (BY_NAME.containsKey(identifier)) {
            throw new IllegalArgumentException("'" + identifier + "' is already a registered serializer!");
        }

        ArgumentSerializers.Entry<T> entry = new ArgumentSerializers.Entry<>(class_, argumentSerializer, identifier);
        BY_TYPE.put(class_, entry);
        BY_NAME.put(identifier, entry);
    }

    public static void init() {
        BrigadierArgumentSerializers.init();
        register(new Identifier("minecraft:entity"), EntityArgument.class, new EntityArgument.Serializer());
        register(new Identifier("minecraft:game_profile"), GameProfileArgument.class, new EmptyArgumentSerializer<>(GameProfileArgument::gameProfiles));
        register(new Identifier("minecraft:block_pos"), BlockPosArgument.class, new EmptyArgumentSerializer<>(BlockPosArgument::blockPos));
        register(new Identifier("minecraft:column_pos"), ColumnPosArgument.class, new EmptyArgumentSerializer<>(ColumnPosArgument::columnPos));
        register(new Identifier("minecraft:vec3"), Vec3dArgument.class, new EmptyArgumentSerializer<>(Vec3dArgument::vec3d));
        register(new Identifier("minecraft:vec2"), Vec2fArgument.class, new EmptyArgumentSerializer<>(Vec2fArgument::vec2f));
        register(new Identifier("minecraft:block_state"), BlockArgument.class, new EmptyArgumentSerializer<>(BlockArgument::block));
        register(
            new Identifier("minecraft:block_predicate"), BlockPredicateArgument.class, new EmptyArgumentSerializer<>(BlockPredicateArgument::blockPredicate)
        );
        register(new Identifier("minecraft:item_stack"), ItemArgument.class, new EmptyArgumentSerializer<>(ItemArgument::item));
        register(new Identifier("minecraft:item_predicate"), ItemPredicateArgument.class, new EmptyArgumentSerializer<>(ItemPredicateArgument::itemPredicate));
        register(new Identifier("minecraft:color"), ColorArgument.class, new EmptyArgumentSerializer<>(ColorArgument::color));
        register(new Identifier("minecraft:component"), TextArgument.class, new EmptyArgumentSerializer<>(TextArgument::text));
        register(new Identifier("minecraft:message"), MessageArgument.class, new EmptyArgumentSerializer<>(MessageArgument::message));
        register(new Identifier("minecraft:nbt"), NbtCompoundArgument.class, new EmptyArgumentSerializer<>(NbtCompoundArgument::nbtCompound));
        register(new Identifier("minecraft:nbt_path"), NbtPathArgument.class, new EmptyArgumentSerializer<>(NbtPathArgument::nbtPath));
        register(new Identifier("minecraft:objective"), ObjectiveArgument.class, new EmptyArgumentSerializer<>(ObjectiveArgument::objective));
        register(
            new Identifier("minecraft:objective_criteria"),
            ScoreboardCriterionArgument.class,
            new EmptyArgumentSerializer<>(ScoreboardCriterionArgument::criterion)
        );
        register(new Identifier("minecraft:operation"), OperationArgument.class, new EmptyArgumentSerializer<>(OperationArgument::operation));
        register(new Identifier("minecraft:particle"), ParticleArgument.class, new EmptyArgumentSerializer<>(ParticleArgument::particle));
        register(new Identifier("minecraft:rotation"), RotationArgument.class, new EmptyArgumentSerializer<>(RotationArgument::rotation));
        register(
            new Identifier("minecraft:scoreboard_slot"),
            ScoreboardDisplaySlotArgument.class,
            new EmptyArgumentSerializer<>(ScoreboardDisplaySlotArgument::displaySlot)
        );
        register(new Identifier("minecraft:score_holder"), ScoreHolderArgument.class, new ScoreHolderArgument.Serializer());
        register(new Identifier("minecraft:swizzle"), AxesArgument.class, new EmptyArgumentSerializer<>(AxesArgument::axes));
        register(new Identifier("minecraft:team"), TeamArgument.class, new EmptyArgumentSerializer<>(TeamArgument::team));
        register(new Identifier("minecraft:item_slot"), SlotArgument.class, new EmptyArgumentSerializer<>(SlotArgument::slot));
        register(new Identifier("minecraft:resource_location"), IdentifierArgument.class, new EmptyArgumentSerializer<>(IdentifierArgument::identifier));
        register(new Identifier("minecraft:mob_effect"), StatusEffectArgument.class, new EmptyArgumentSerializer<>(StatusEffectArgument::effect));
        register(new Identifier("minecraft:function"), FunctionArgument.class, new EmptyArgumentSerializer<>(FunctionArgument::functions));
        register(new Identifier("minecraft:entity_anchor"), AnchorArgument.class, new EmptyArgumentSerializer<>(AnchorArgument::anchor));
        register(new Identifier("minecraft:int_range"), RangeArgument.Ints.class, new RangeArgument.Ints.Serializer());
        register(new Identifier("minecraft:float_range"), RangeArgument.Floats.class, new RangeArgument.Floats.Serializer());
        register(new Identifier("minecraft:item_enchantment"), EnchantmentArgument.class, new EmptyArgumentSerializer<>(EnchantmentArgument::enchantment));
        register(new Identifier("minecraft:entity_summon"), EntitySummonArgument.class, new EmptyArgumentSerializer<>(EntitySummonArgument::entity));
        register(new Identifier("minecraft:dimension"), DimensionTypeArgument.class, new EmptyArgumentSerializer<>(DimensionTypeArgument::dimension));
    }

    @Nullable
    private static ArgumentSerializers.Entry<?> get(Identifier identifier) {
        return BY_NAME.get(identifier);
    }

    @Nullable
    private static ArgumentSerializers.Entry<?> get(ArgumentType<?> argumentType) {
        return BY_TYPE.get(argumentType.getClass());
    }

    public static <T extends ArgumentType<?>> void serialize(PacketByteBuf packetByteBuf, T argumentType) {
        ArgumentSerializers.Entry<T> entry = (ArgumentSerializers.Entry<T>)get(argumentType);
        if (entry == null) {
            LOGGER.error("Could not serialize {} ({}) - will not be sent to client!", argumentType, argumentType.getClass());
            packetByteBuf.writeIdentifier(new Identifier(""));
        } else {
            packetByteBuf.writeIdentifier(entry.name);
            entry.serializer.serialize(argumentType, packetByteBuf);
        }
    }

    @Nullable
    public static ArgumentType<?> deserialize(PacketByteBuf packetByteBuf) {
        Identifier identifier = packetByteBuf.readIdentifier();
        ArgumentSerializers.Entry<?> entry = get(identifier);
        if (entry == null) {
            LOGGER.error("Could not deserialize {}", identifier);
            return null;
        } else {
            return entry.serializer.deserialize(packetByteBuf);
        }
    }

    private static <T extends ArgumentType<?>> void serializeToJson(JsonObject jsonObject, T argumentType) {
        ArgumentSerializers.Entry<T> entry = (ArgumentSerializers.Entry<T>)get(argumentType);
        if (entry == null) {
            LOGGER.error("Could not serialize argument {} ({})!", argumentType, argumentType.getClass());
            jsonObject.addProperty("type", "unknown");
        } else {
            jsonObject.addProperty("type", "argument");
            jsonObject.addProperty("parser", entry.name.toString());
            JsonObject jsonObject2 = new JsonObject();
            entry.serializer.serialize(argumentType, jsonObject2);
            if (jsonObject2.size() > 0) {
                jsonObject.add("properties", jsonObject2);
            }
        }
    }

    public static <S> JsonObject serializeNodeToJson(CommandDispatcher<S> commandDispatcher, CommandNode<S> commandNode) {
        JsonObject jsonObject = new JsonObject();
        if (commandNode instanceof RootCommandNode) {
            jsonObject.addProperty("type", "root");
        } else if (commandNode instanceof LiteralCommandNode) {
            jsonObject.addProperty("type", "literal");
        } else if (commandNode instanceof ArgumentCommandNode) {
            serializeToJson(jsonObject, ((ArgumentCommandNode)commandNode).getType());
        } else {
            LOGGER.error("Could not serialize node {} ({})!", commandNode, commandNode.getClass());
            jsonObject.addProperty("type", "unknown");
        }

        JsonObject jsonObject2 = new JsonObject();

        for (CommandNode<S> commandNode2 : commandNode.getChildren()) {
            jsonObject2.add(commandNode2.getName(), serializeNodeToJson(commandDispatcher, commandNode2));
        }

        if (jsonObject2.size() > 0) {
            jsonObject.add("children", jsonObject2);
        }

        if (commandNode.getCommand() != null) {
            jsonObject.addProperty("executable", true);
        }

        if (commandNode.getRedirect() != null) {
            Collection<String> collection = commandDispatcher.getPath(commandNode.getRedirect());
            if (!collection.isEmpty()) {
                JsonArray jsonArray = new JsonArray();

                for (String string : collection) {
                    jsonArray.add(string);
                }

                jsonObject.add("redirect", jsonArray);
            }
        }

        return jsonObject;
    }

    static class Entry<T extends ArgumentType<?>> {
        public final Class<T> type;
        public final ArgumentSerializer<T> serializer;
        public final Identifier name;

        private Entry(Class<T> class_, ArgumentSerializer<T> argumentSerializer, Identifier identifier) {
            this.type = class_;
            this.serializer = argumentSerializer;
            this.name = identifier;
        }
    }
}

