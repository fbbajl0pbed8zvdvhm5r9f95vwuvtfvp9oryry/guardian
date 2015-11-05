package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperties;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EntityPropertiesCondition implements LootItemCondition {
    private final LootEntityProperty[] predicates;
    private final LootContext.EntityTarget target;

    public EntityPropertiesCondition(LootEntityProperty[] lootEntityPropertys, LootContext.EntityTarget entityTarget) {
        this.predicates = lootEntityPropertys;
        this.target = entityTarget;
    }

    @Override
    public boolean test(Random random, LootContext lootContext) {
        Entity entity = lootContext.getTarget(this.target);
        if (entity == null) {
            return false;
        }

        int i = 0;

        for (int j = this.predicates.length; i < j; i++) {
            if (!this.predicates[i].matches(random, entity)) {
                return false;
            }
        }

        return true;
    }

    public static class Serializer extends LootItemCondition.Serializer<EntityPropertiesCondition> {
        protected Serializer() {
            super(new Identifier("entity_properties"), EntityPropertiesCondition.class);
        }

        public void serialize(JsonObject jsonObject, EntityPropertiesCondition entityPropertiesCondition, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject2 = new JsonObject();

            for (LootEntityProperty lootEntityProperty : entityPropertiesCondition.predicates) {
                LootEntityProperty.Serializer<LootEntityProperty> serializer = LootEntityProperties.getSerializer(lootEntityProperty);
                jsonObject2.add(serializer.getId().toString(), serializer.serialize(lootEntityProperty, jsonSerializationContext));
            }

            jsonObject.add("properties", jsonObject2);
            jsonObject.add("entity", jsonSerializationContext.serialize(entityPropertiesCondition.target));
        }

        public EntityPropertiesCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Set<Entry<String, JsonElement>> set = JsonUtils.getJsonObject(jsonObject, "properties").entrySet();
            LootEntityProperty[] lootEntityPropertys = new LootEntityProperty[set.size()];
            int i = 0;

            for (Entry<String, JsonElement> entry : set) {
                lootEntityPropertys[i++] = LootEntityProperties.getSerializer(new Identifier(entry.getKey()))
                    .deserialize(entry.getValue(), jsonDeserializationContext);
            }

            return new EntityPropertiesCondition(
                lootEntityPropertys, JsonUtils.deserialize(jsonObject, "entity", jsonDeserializationContext, LootContext.EntityTarget.class)
            );
        }
    }
}

