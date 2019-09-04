package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class CopyBlockState extends LootItemConditionalFunction {
    private final Block block;
    private final Set<Property<?>> properties;

    private CopyBlockState(LootItemCondition[] lootItemConditions, Block block, Set<Property<?>> set) {
        super(lootItemConditions);
        this.block = block;
        this.properties = set;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.BLOCK_STATE);
    }

    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        BlockState blockState = (BlockState)lootContext.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (blockState != null) {
            CompoundTag compoundTag = itemStack.getOrCreateTag();
            CompoundTag compoundTag3;
            if (compoundTag.contains("BlockStateTag", 10)) {
                compoundTag3 = compoundTag.getCompound("BlockStateTag");
            } else {
                compoundTag3 = new CompoundTag();
                compoundTag.put("BlockStateTag", compoundTag3);
            }

            Stream var10000 = this.properties.stream();
            blockState.getClass();
            var10000.filter(blockState::hasProperty).forEach((property) -> {
                compoundTag3.putString(property.getName(), serialize(blockState, property));
            });
        }

        return itemStack;
    }

    public static Builder copyState(Block block) {
        return new Builder(block);
    }

    private static <T extends Comparable<T>> String serialize(BlockState blockState, Property<T> property) {
        T comparable = blockState.getValue(property);
        return property.getName(comparable);
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<CopyBlockState> {
        public Serializer() {
            super(new ResourceLocation("copy_state"), CopyBlockState.class);
        }

        public void serialize(JsonObject jsonObject, CopyBlockState copyBlockState, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, (LootItemConditionalFunction)copyBlockState, jsonSerializationContext);
            jsonObject.addProperty("block", Registry.BLOCK.getKey(copyBlockState.block).toString());
            JsonArray jsonArray = new JsonArray();
            copyBlockState.properties.forEach((property) -> {
                jsonArray.add(property.getName());
            });
            jsonObject.add("properties", jsonArray);
        }

        public CopyBlockState deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "block"));
            Block block = (Block)Registry.BLOCK.getOptional(resourceLocation).orElseThrow(() -> {
                return new IllegalArgumentException("Can't find block " + resourceLocation);
            });
            StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
            Set<Property<?>> set = Sets.newHashSet();
            JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "properties", (JsonArray)null);
            if (jsonArray != null) {
                jsonArray.forEach((jsonElement) -> {
                    set.add(stateDefinition.getProperty(GsonHelper.convertToString(jsonElement, "property")));
                });
            }

            return new CopyBlockState(lootItemConditions, block, set);
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final Block block;
        private final Set<Property<?>> properties;

        private Builder(Block block) {
            this.properties = Sets.newHashSet();
            this.block = block;
        }

        public Builder copy(Property<?> property) {
            if (!this.block.getStateDefinition().getProperties().contains(property)) {
                throw new IllegalStateException("Property " + property + " is not present on block " + this.block);
            } else {
                this.properties.add(property);
                return this;
            }
        }

        protected Builder getThis() {
            return this;
        }

        public LootItemFunction build() {
            return new CopyBlockState(this.getConditions(), this.block, this.properties);
        }
    }
}

