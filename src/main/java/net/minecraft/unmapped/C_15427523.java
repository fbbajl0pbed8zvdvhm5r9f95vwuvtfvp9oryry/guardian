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

public class C_15427523 implements LootEntityProperty {
    private final Block f_77246189;
    private final Map<Property<?>, Object> f_90633213;
    private final Predicate<BlockState> f_20117583;

    private C_15427523(Block block, Map<Property<?>, Object> map) {
        this.f_77246189 = block;
        this.f_90633213 = ImmutableMap.copyOf(map);
        this.f_20117583 = m_36667429(block, map);
    }

    private static Predicate<BlockState> m_36667429(Block block, Map<Property<?>, Object> map) {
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
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.BLOCK_STATE);
    }

    public boolean test(LootContext lootContext) {
        BlockState blockState = lootContext.m_16290666(LootContextParameters.BLOCK_STATE);
        return blockState != null && this.f_20117583.test(blockState);
    }

    public static C_15427523.C_73454237 m_71307589(Block block) {
        return new C_15427523.C_73454237(block);
    }

    public static class C_48817687 extends LootEntityProperty.C_76358819<C_15427523> {
        private static <T extends Comparable<T>> String m_06760053(Property<T> property, Object object) {
            return property.getName((T)object);
        }

        protected C_48817687() {
            super(new Identifier("block_state_property"), C_15427523.class);
        }

        public void m_74480815(JsonObject jsonObject, C_15427523 c_15427523, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("block", Registry.BLOCK.getKey(c_15427523.f_77246189).toString());
            JsonObject jsonObject2 = new JsonObject();
            c_15427523.f_90633213.forEach((property, object) -> jsonObject2.addProperty(property.getName(), m_06760053((Property<?>)property, object)));
            jsonObject.add("properties", jsonObject2);
        }

        public C_15427523 m_46928447(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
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

            return new C_15427523(block, map);
        }
    }

    public static class C_73454237 implements LootEntityProperty.C_99902508 {
        private final Block f_59929382;
        private final Set<Property<?>> f_07157170;
        private final Map<Property<?>, Object> f_34010625 = Maps.newHashMap();

        public C_73454237(Block block) {
            this.f_59929382 = block;
            this.f_07157170 = Sets.newIdentityHashSet();
            this.f_07157170.addAll(block.stateDefinition().properties());
        }

        public <T extends Comparable<T>> C_15427523.C_73454237 m_40194519(Property<T> property, T comparable) {
            if (!this.f_07157170.contains(property)) {
                throw new IllegalArgumentException("Block " + Registry.BLOCK.getKey(this.f_59929382) + " does not have property '" + property + "'");
            }

            if (!property.values().contains(comparable)) {
                throw new IllegalArgumentException(
                    "Block " + Registry.BLOCK.getKey(this.f_59929382) + " property '" + property + "' does not have value '" + comparable + "'"
                );
            }

            this.f_34010625.put(property, comparable);
            return this;
        }

        @Override
        public LootEntityProperty m_77536444() {
            return new C_15427523(this.f_59929382, this.f_34010625);
        }
    }
}

