package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the stack's name by copying it from somewhere else, such as the killing player.
 */
public class CopyNameFunction extends LootItemConditionalFunction {
    final CopyNameFunction.NameSource source;

    CopyNameFunction(LootItemCondition[] conditions, CopyNameFunction.NameSource nameSource) {
        super(conditions);
        this.source = nameSource;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_NAME;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(this.source.param);
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (context.getParamOrNull(this.source.param) instanceof Nameable nameable && nameable.hasCustomName()) {
            stack.setHoverName(nameable.getDisplayName());
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> copyName(CopyNameFunction.NameSource source) {
        return simpleBuilder(conditions -> new CopyNameFunction(conditions, source));
    }

    public enum NameSource {
        THIS("this", LootContextParams.THIS_ENTITY),
        KILLER("killer", LootContextParams.KILLER_ENTITY),
        KILLER_PLAYER("killer_player", LootContextParams.LAST_DAMAGE_PLAYER),
        BLOCK_ENTITY("block_entity", LootContextParams.BLOCK_ENTITY);

        public final String name;
        public final LootContextParam<?> param;

        NameSource(String name, LootContextParam<?> param) {
            this.name = name;
            this.param = param;
        }

        public static CopyNameFunction.NameSource getByName(String name) {
            for (CopyNameFunction.NameSource nameSource : values()) {
                if (nameSource.name.equals(name)) {
                    return nameSource;
                }
            }

            throw new IllegalArgumentException("Invalid name source " + name);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<CopyNameFunction> {
        /**
         * Serialize the {@link CopyNameFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, CopyNameFunction copyNameFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, copyNameFunction, serializationContext);
            json.addProperty("source", copyNameFunction.source.name);
        }

        public CopyNameFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            CopyNameFunction.NameSource nameSource = CopyNameFunction.NameSource.getByName(GsonHelper.getAsString(object, "source"));
            return new CopyNameFunction(conditions, nameSource);
        }
    }
}

