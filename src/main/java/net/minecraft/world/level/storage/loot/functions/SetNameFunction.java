package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

/**
 * LootItemFunction that sets a stack's name.
 * The Component for the name is optionally resolved relative to a given {@link LootContext.EntityTarget} for entity-sensitive component data such as scoreboard scores.
 */
public class SetNameFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    final Component name;
    @Nullable
    final LootContext.EntityTarget resolutionContext;

    SetNameFunction(LootItemCondition[] conditions, @Nullable Component name, @Nullable LootContext.EntityTarget resolutionContext) {
        super(conditions);
        this.name = name;
        this.resolutionContext = resolutionContext;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_NAME;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.resolutionContext != null ? ImmutableSet.of(this.resolutionContext.getParam()) : ImmutableSet.of();
    }

    /**
     * Create a UnaryOperator that resolves Components based on the given LootContext and EntityTarget.
     * This will replace for example score components.
     */
    public static UnaryOperator<Component> createResolver(LootContext lootContext, @Nullable LootContext.EntityTarget resolutionContext) {
        if (resolutionContext != null) {
            Entity entity = lootContext.getParamOrNull(resolutionContext.getParam());
            if (entity != null) {
                CommandSourceStack commandSourceStack = entity.createCommandSourceStack().withPermission(2);
                return component -> {
                    try {
                        return ComponentUtils.updateForEntity(commandSourceStack, component, entity, 0);
                    } catch (CommandSyntaxException commandSyntaxException) {
                        LOGGER.warn("Failed to resolve text component", commandSyntaxException);
                        return component;
                    }
                };
            }
        }

        return component -> component;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (this.name != null) {
            stack.setHoverName(createResolver(context, this.resolutionContext).apply(this.name));
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setName(Component name) {
        return simpleBuilder(conditions -> new SetNameFunction(conditions, name, null));
    }

    public static LootItemConditionalFunction.Builder<?> setName(Component name, LootContext.EntityTarget resolutionContext) {
        return simpleBuilder(conditions -> new SetNameFunction(conditions, name, resolutionContext));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetNameFunction> {
        /**
         * Serialize the {@link SetNameFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetNameFunction setNameFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setNameFunction, serializationContext);
            if (setNameFunction.name != null) {
                json.add("name", Component.Serializer.toJsonTree(setNameFunction.name));
            }

            if (setNameFunction.resolutionContext != null) {
                json.add("entity", serializationContext.serialize(setNameFunction.resolutionContext));
            }
        }

        public SetNameFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            Component component = Component.Serializer.fromJson(object.get("name"));
            LootContext.EntityTarget entityTarget = GsonHelper.getAsObject(object, "entity", null, deserializationContext, LootContext.EntityTarget.class);
            return new SetNameFunction(conditions, component, entityTarget);
        }
    }
}

