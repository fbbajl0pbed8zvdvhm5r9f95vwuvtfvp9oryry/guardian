package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_6865611 implements LootEntityProperty {
    private final Block f_4946464;
    private final Map<Property<?>, Object> f_2476384;
    private final Predicate<BlockState> f_1912051;

    private C_6865611(Block block, Map<Property<?>, Object> map) {
        this.f_4946464 = block;
        this.f_2476384 = ImmutableMap.copyOf(map);
        this.f_1912051 = m_2996876(block, map);
    }

    private static Predicate<BlockState> m_2996876(Block block, Map<Property<?>, Object> map) {
        int i = map.size();
        if (i == 0) {
            return blockState -> blockState.getBlock() == block;
        }

        if (i == 1) {
            Entry<Property<?>, Object> entry = map.entrySet().iterator().next();
            Property<?> property = entry.getKey();
            Object object = entry.getValue();
            return blockState -> blockState.getBlock() == block && object.equals(blockState.get(property));
        }

        Predicate<BlockState> predicate = blockState -> blockState.getBlock() == block;

        for (Entry<Property<?>, Object> entry2 : map.entrySet()) {
            Property<?> property2 = entry2.getKey();
            Object object2 = entry2.getValue();
            predicate = predicate.and(blockState -> object2.equals(blockState.get(property2)));
        }

        return predicate;
    }

    @Override
    public Set<LootContextParameter<?>> m_1947393() {
        return ImmutableSet.of(LootContextParameters.BLOCK_STATE);
    }

    public boolean test(LootContext lootContext) {
        BlockState blockState = lootContext.m_9437712(LootContextParameters.BLOCK_STATE);
        return blockState != null && this.f_1912051.test(blockState);
    }

    public static C_6865611.C_2219018 m_5085280(Block block) {
        return new C_6865611.C_2219018(block);
    }

    public static class C_2219018 implements LootEntityProperty.C_4630898 {
        private final Block f_7554541;
        private final Set<Property<?>> f_4569068;
        private final Map<Property<?>, Object> f_3474301 = Maps.newHashMap();

        public C_2219018(Block block) {
            this.f_7554541 = block;
            this.f_4569068 = Sets.newIdentityHashSet();
            this.f_4569068.addAll(block.stateDefinition().properties());
        }

        public <T extends Comparable<T>> C_6865611.C_2219018 m_8940967(Property<T> property, T comparable) {
            if (!this.f_4569068.contains(property)) {
                throw new IllegalArgumentException("Block " + Registry.BLOCK.getKey(this.f_7554541) + " does not have property '" + property + "'");
            }

            if (!property.values().contains(comparable)) {
                throw new IllegalArgumentException(
                    "Block " + Registry.BLOCK.getKey(this.f_7554541) + " property '" + property + "' does not have value '" + comparable + "'"
                );
            }

            this.f_3474301.put(property, comparable);
            return this;
        }

        @Override
        public LootEntityProperty build() {
            return new C_6865611(this.f_7554541, this.f_3474301);
        }
    }

    public static class C_6509522 extends LootEntityProperty.C_8711434<C_6865611> {
        private static <T extends Comparable<T>> String m_6690428(Property<T> property, Object object) {
            return property.getName((T)object);
        }

        protected C_6509522() {
            super(new Identifier("block_state_property"), C_6865611.class);
        }

        public void m_7088413(JsonObject jsonObject, C_6865611 c_6865611, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("block", Registry.BLOCK.getKey(c_6865611.f_4946464).toString());
            JsonObject jsonObject2 = new JsonObject();
            c_6865611.f_2476384.forEach((property, object) -> jsonObject2.addProperty(property.getName(), m_6690428((Property<?>)property, object)));
            jsonObject.add("properties", jsonObject2);
        }

        public C_6865611 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "block"));
            Block block = Registry.BLOCK.getOrDefault(identifier);
            if (block == null) {
                throw new IllegalArgumentException("Can't find block " + identifier);
            }

            StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();
            Map<Property<?>, Object> map = Maps.newHashMap();
            if (jsonObject.has("properties")) {
                JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "properties");
                jsonObject2.entrySet()
                    .forEach(
                        entry -> {
                            String string = entry.getKey();
                            Property<?> property = stateDefinition.getProperty(string);
                            if (property == null) {
                                throw new IllegalArgumentException("Block " + Registry.BLOCK.getKey(block) + " does not have property '" + string + "'");
                            }

                            String string2 = JsonUtils.asString(entry.getValue(), "value");
                            Object object = property.getValue(string2)
                                .orElseThrow(
                                    () -> new IllegalArgumentException(
                                        "Block " + Registry.BLOCK.getKey(block) + " property '" + string + "' does not have value '" + string2 + "'"
                                    )
                                );
                            map.put(property, object);
                        }
                    );
            }

            return new C_6865611(block, map);
        }
    }
}

