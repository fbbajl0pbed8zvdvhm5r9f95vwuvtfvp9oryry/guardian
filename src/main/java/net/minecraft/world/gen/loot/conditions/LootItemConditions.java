package net.minecraft.world.gen.loot.conditions;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;

public class LootItemConditions {
    private static final Map<Identifier, LootItemCondition.Serializer<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootItemCondition>, LootItemCondition.Serializer<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();

    public static <T extends LootItemCondition> void registerSerializer(LootItemCondition.Serializer<? extends T> serializer) {
        Identifier identifier = serializer.getId();
        Class<T> class_ = (Class<T>)serializer.getType();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item condition name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item condition class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, serializer);
        SERIALIZERS_BY_TYPE.put(class_, serializer);
    }

    public static boolean test(@Nullable LootItemCondition[] lootItemConditions, Random random, LootContext lootContext) {
        if (lootItemConditions == null) {
            return true;
        }

        int i = 0;

        for (int j = lootItemConditions.length; i < j; i++) {
            LootItemCondition lootItemCondition = lootItemConditions[i];
            if (!lootItemCondition.test(random, lootContext)) {
                return false;
            }
        }

        return true;
    }

    public static LootItemCondition.Serializer<?> getSerializer(Identifier identifier) {
        LootItemCondition.Serializer<?> serializer = SERIALIZERS_BY_ID.get(identifier);
        if (serializer == null) {
            throw new IllegalArgumentException("Unknown loot item condition '" + identifier + "'");
        } else {
            return serializer;
        }
    }

    public static <T extends LootItemCondition> LootItemCondition.Serializer<T> getSerializer(T lootItemCondition) {
        LootItemCondition.Serializer<T> serializer = (LootItemCondition.Serializer<T>)SERIALIZERS_BY_TYPE.get(lootItemCondition.getClass());
        if (serializer == null) {
            throw new IllegalArgumentException("Unknown loot item condition " + lootItemCondition);
        } else {
            return serializer;
        }
    }

    static {
        registerSerializer(new RandomChanceCondition.Serializer());
        registerSerializer(new RandomChanceWithLootingCondition.Serializer());
        registerSerializer(new EntityPropertiesCondition.Serializer());
        registerSerializer(new KilledByPlayerCondition.Serializer());
        registerSerializer(new EntityScoresCondition.Serializer());
    }

    public static class Serializer implements JsonDeserializer<LootItemCondition>, JsonSerializer<LootItemCondition> {
        public LootItemCondition deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "condition");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "condition"));

            LootItemCondition.Serializer<?> serializer;
            try {
                serializer = LootItemConditions.getSerializer(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown condition '" + identifier + "'");
            }

            return serializer.deserialize(jsonObject, jsonDeserializationContext);
        }

        public JsonElement serialize(LootItemCondition lootItemCondition, Type type, JsonSerializationContext jsonSerializationContext) {
            LootItemCondition.Serializer<LootItemCondition> serializer = LootItemConditions.getSerializer(lootItemCondition);
            JsonObject jsonObject = new JsonObject();
            serializer.serialize(jsonObject, lootItemCondition, jsonSerializationContext);
            jsonObject.addProperty("condition", serializer.getId().toString());
            return jsonObject;
        }
    }
}

