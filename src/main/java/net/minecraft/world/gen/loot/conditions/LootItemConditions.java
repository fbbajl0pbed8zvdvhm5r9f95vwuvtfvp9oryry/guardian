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
import java.util.function.Predicate;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_0427905;
import net.minecraft.unmapped.C_0515710;
import net.minecraft.unmapped.C_1019343;
import net.minecraft.unmapped.C_3861833;
import net.minecraft.unmapped.C_5626112;
import net.minecraft.unmapped.C_6865611;
import net.minecraft.unmapped.C_8700495;
import net.minecraft.unmapped.C_9605183;
import net.minecraft.unmapped.C_9871839;
import net.minecraft.unmapped.C_9989529;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class LootItemConditions {
    private static final Map<Identifier, LootEntityProperty.C_8711434<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootEntityProperty>, LootEntityProperty.C_8711434<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();

    public static <T extends LootEntityProperty> void registerSerializer(LootEntityProperty.C_8711434<? extends T> c_8711434) {
        Identifier identifier = c_8711434.m_2945603();
        Class<T> class_ = (Class<T>)c_8711434.m_8275887();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item condition name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item condition class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, c_8711434);
        SERIALIZERS_BY_TYPE.put(class_, c_8711434);
    }

    public static LootEntityProperty.C_8711434<?> getSerializer(Identifier identifier) {
        LootEntityProperty.C_8711434<?> c_8711434 = SERIALIZERS_BY_ID.get(identifier);
        if (c_8711434 == null) {
            throw new IllegalArgumentException("Unknown loot item condition '" + identifier + "'");
        } else {
            return c_8711434;
        }
    }

    public static <T extends LootEntityProperty> LootEntityProperty.C_8711434<T> getSerializer(T lootEntityProperty) {
        LootEntityProperty.C_8711434<T> c_8711434 = (LootEntityProperty.C_8711434<T>)SERIALIZERS_BY_TYPE.get(lootEntityProperty.getClass());
        if (c_8711434 == null) {
            throw new IllegalArgumentException("Unknown loot item condition " + lootEntityProperty);
        } else {
            return c_8711434;
        }
    }

    public static <T> Predicate<T> m_0912966(Predicate<T>[] predicates) {
        switch (predicates.length) {
            case 0:
                return object -> true;
            case 1:
                return predicates[0];
            case 2:
                return predicates[0].and(predicates[1]);
            default:
                return object -> {
                    for (Predicate<T> predicate : predicates) {
                        if (!predicate.test(object)) {
                            return false;
                        }
                    }

                    return true;
                };
        }
    }

    public static <T> Predicate<T> m_5051460(Predicate<T>[] predicates) {
        switch (predicates.length) {
            case 0:
                return object -> false;
            case 1:
                return predicates[0];
            case 2:
                return predicates[0].or(predicates[1]);
            default:
                return object -> {
                    for (Predicate<T> predicate : predicates) {
                        if (predicate.test(object)) {
                            return true;
                        }
                    }

                    return false;
                };
        }
    }

    static {
        registerSerializer(new C_1019343.C_0314589());
        registerSerializer(new C_8700495.C_7180818());
        registerSerializer(new RandomChanceCondition.Serializer());
        registerSerializer(new RandomChanceWithLootingCondition.Serializer());
        registerSerializer(new EntityPropertiesCondition.Serializer());
        registerSerializer(new KilledByPlayerCondition.Serializer());
        registerSerializer(new EntityScoresCondition.Serializer());
        registerSerializer(new C_6865611.C_6509522());
        registerSerializer(new C_5626112.C_9825281());
        registerSerializer(new C_9871839.C_0534864());
        registerSerializer(new C_9989529.C_1918787());
        registerSerializer(new C_0515710.C_6811138());
        registerSerializer(new C_9605183.C_3330294());
        registerSerializer(new C_0427905.C_2073242());
        registerSerializer(new C_3861833.C_7627944());
    }

    public static class Serializer implements JsonDeserializer<LootEntityProperty>, JsonSerializer<LootEntityProperty> {
        public LootEntityProperty deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "condition");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "condition"));

            LootEntityProperty.C_8711434<?> c_8711434;
            try {
                c_8711434 = LootItemConditions.getSerializer(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown condition '" + identifier + "'");
            }

            return c_8711434.m_6542729(jsonObject, jsonDeserializationContext);
        }

        public JsonElement serialize(LootEntityProperty lootEntityProperty, Type type, JsonSerializationContext jsonSerializationContext) {
            LootEntityProperty.C_8711434<LootEntityProperty> c_8711434 = LootItemConditions.getSerializer(lootEntityProperty);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("condition", c_8711434.m_2945603().toString());
            c_8711434.m_7088413(jsonObject, lootEntityProperty, jsonSerializationContext);
            return jsonObject;
        }
    }
}

