package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Set;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * A LootItemCondition that checks whether the {@linkplain LootContextParams#BLOCK_STATE block state} matches a given Block and {@link StatePropertiesPredicate}.
 */
public class LootItemBlockStatePropertyCondition implements LootItemCondition {
    final Block block;
    final StatePropertiesPredicate properties;

    LootItemBlockStatePropertyCondition(Block block, StatePropertiesPredicate statePredicate) {
        this.block = block;
        this.properties = statePredicate;
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.BLOCK_STATE_PROPERTY;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.BLOCK_STATE);
    }

    public boolean test(LootContext context) {
        BlockState blockState = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        return blockState != null && blockState.is(this.block) && this.properties.matches(blockState);
    }

    public static LootItemBlockStatePropertyCondition.Builder hasBlockStateProperties(Block block) {
        return new LootItemBlockStatePropertyCondition.Builder(block);
    }

    public static class Builder implements LootItemCondition.Builder {
        private final Block block;
        private StatePropertiesPredicate properties = StatePropertiesPredicate.ANY;

        public Builder(Block block) {
            this.block = block;
        }

        public LootItemBlockStatePropertyCondition.Builder setProperties(StatePropertiesPredicate.Builder statePredicateBuilder) {
            this.properties = statePredicateBuilder.build();
            return this;
        }

        @Override
        public LootItemCondition build() {
            return new LootItemBlockStatePropertyCondition(this.block, this.properties);
        }
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<LootItemBlockStatePropertyCondition> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, LootItemBlockStatePropertyCondition value, JsonSerializationContext serializationContext) {
            json.addProperty("block", BuiltInRegistries.BLOCK.getKey(value.block).toString());
            json.add("properties", value.properties.serializeToJson());
        }

        /**
         * Deserialize a value by reading it from the JsonObject.
         */
        public LootItemBlockStatePropertyCondition deserialize(JsonObject json, JsonDeserializationContext serializationContext) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "block"));
            Block block = BuiltInRegistries.BLOCK
                .getOptional(resourceLocation)
                .orElseThrow(() -> new IllegalArgumentException("Can't find block " + resourceLocation));
            StatePropertiesPredicate statePropertiesPredicate = StatePropertiesPredicate.fromJson(json.get("properties"));
            statePropertiesPredicate.checkState(block.getStateDefinition(), propertyName -> {
                throw new JsonSyntaxException("Block " + block + " has no property " + propertyName);
            });
            return new LootItemBlockStatePropertyCondition(block, statePropertiesPredicate);
        }
    }
}

