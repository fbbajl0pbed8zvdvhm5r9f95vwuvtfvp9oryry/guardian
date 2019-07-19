package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class LootItemBlockStatePropertyCondition implements LootItemCondition {
    private final Block block;
    private final Map<Property<?>, Object> properties;
    private final Predicate<BlockState> composedPredicate;

    private LootItemBlockStatePropertyCondition(Block block, Map<Property<?>, Object> map) {
        this.block = block;
        this.properties = ImmutableMap.copyOf(map);
        this.composedPredicate = bakePredicate(block, map);
    }

    private static Predicate<BlockState> bakePredicate(Block block, Map<Property<?>, Object> map) {
        int i = map.size();
        if (i == 0) {
            return (blockState) -> {
                return blockState.getBlock() == block;
            };
        } else if (i == 1) {
            Map.Entry<Property<?>, Object> entry = (Map.Entry)map.entrySet().iterator().next();
            Property<?> property = (Property)entry.getKey();
            Object object = entry.getValue();
            return (blockState) -> {
                return blockState.getBlock() == block && object.equals(blockState.getValue(property));
            };
        } else {
            Predicate<BlockState> predicate = (blockState) -> {
                return blockState.getBlock() == block;
            };

            Property property2;
            Object object2;
            for(Iterator var4 = map.entrySet().iterator(); var4.hasNext(); predicate = predicate.and((blockState) -> {
                return object2.equals(blockState.getValue(property2));
            })) {
                Map.Entry<Property<?>, Object> entry2 = (Map.Entry)var4.next();
                property2 = (Property)entry2.getKey();
                object2 = entry2.getValue();
            }

            return predicate;
        }
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.BLOCK_STATE);
    }

    public boolean test(LootContext lootContext) {
        BlockState blockState = (BlockState)lootContext.getParamOrNull(LootContextParams.BLOCK_STATE);
        return blockState != null && this.composedPredicate.test(blockState);
    }

    public static Builder hasBlockStateProperties(Block block) {
        return new Builder(block);
    }

    public static class Serializer extends LootItemCondition.Serializer<LootItemBlockStatePropertyCondition> {
        private static <T extends Comparable<T>> String valueToString(Property<T> property, Object object) {
            return property.getName((Comparable)object);
        }

        protected Serializer() {
            super(new ResourceLocation("block_state_property"), LootItemBlockStatePropertyCondition.class);
        }

        public void serialize(JsonObject jsonObject, LootItemBlockStatePropertyCondition lootItemBlockStatePropertyCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("block", Registry.BLOCK.getKey(lootItemBlockStatePropertyCondition.block).toString());
            JsonObject jsonObject2 = new JsonObject();
            lootItemBlockStatePropertyCondition.properties.forEach((property, object) -> {
                jsonObject2.addProperty(property.getName(), valueToString(property, object));
            });
            jsonObject.add("properties", jsonObject2);
        }

        public LootItemBlockStatePropertyCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(jsonObject, "block"));
            Block block = (Block)Registry.BLOCK.getOptional(resourceLocation).orElseThrow(() -> {
                return new IllegalArgumentException("Can't find block " + resourceLocation);
            });
            StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
            Map<Property<?>, Object> map = Maps.newHashMap();
            if (jsonObject.has("properties")) {
                JsonObject jsonObject2 = GsonHelper.getAsJsonObject(jsonObject, "properties");
                jsonObject2.entrySet().forEach((entry) -> {
                    String string = (String)entry.getKey();
                    Property<?> property = stateDefinition.getProperty(string);
                    if (property == null) {
                        throw new IllegalArgumentException("Block " + Registry.BLOCK.getKey(block) + " does not have property '" + string + "'");
                    } else {
                        String string2 = GsonHelper.convertToString((JsonElement)entry.getValue(), "value");
                        Object object = property.getValue(string2).orElseThrow(() -> {
                            return new IllegalArgumentException("Block " + Registry.BLOCK.getKey(block) + " property '" + string + "' does not have value '" + string2 + "'");
                        });
                        map.put(property, object);
                    }
                });
            }

            return new LootItemBlockStatePropertyCondition(block, map);
        }
    }

    public static class Builder implements LootItemCondition.Builder {
        private final Block block;
        private final Set<Property<?>> allowedProperties;
        private final Map<Property<?>, Object> properties = Maps.newHashMap();

        public Builder(Block block) {
            this.block = block;
            this.allowedProperties = Sets.newIdentityHashSet();
            this.allowedProperties.addAll(block.getStateDefinition().getProperties());
        }

        public <T extends Comparable<T>> Builder withProperty(Property<T> property, T comparable) {
            if (!this.allowedProperties.contains(property)) {
                throw new IllegalArgumentException("Block " + Registry.BLOCK.getKey(this.block) + " does not have property '" + property + "'");
            } else if (!property.getPossibleValues().contains(comparable)) {
                throw new IllegalArgumentException("Block " + Registry.BLOCK.getKey(this.block) + " property '" + property + "' does not have value '" + comparable + "'");
            } else {
                this.properties.put(property, comparable);
                return this;
            }
        }

        public LootItemCondition build() {
            return new LootItemBlockStatePropertyCondition(this.block, this.properties);
        }
    }
}

