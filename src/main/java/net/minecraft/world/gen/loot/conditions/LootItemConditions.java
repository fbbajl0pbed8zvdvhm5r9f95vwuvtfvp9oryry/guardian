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
import net.minecraft.unmapped.C_15427523;
import net.minecraft.unmapped.C_17448060;
import net.minecraft.unmapped.C_24054759;
import net.minecraft.unmapped.C_31771603;
import net.minecraft.unmapped.C_37488498;
import net.minecraft.unmapped.C_42477952;
import net.minecraft.unmapped.C_52452108;
import net.minecraft.unmapped.C_54551586;
import net.minecraft.unmapped.C_68137319;
import net.minecraft.unmapped.C_85110590;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class LootItemConditions {
    private static final Map<Identifier, LootEntityProperty.C_76358819<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootEntityProperty>, LootEntityProperty.C_76358819<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();

    public static <T extends LootEntityProperty> void registerSerializer(LootEntityProperty.C_76358819<? extends T> c_76358819) {
        Identifier identifier = c_76358819.m_66280839();
        Class<T> class_ = (Class<T>)c_76358819.m_33581848();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item condition name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item condition class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, c_76358819);
        SERIALIZERS_BY_TYPE.put(class_, c_76358819);
    }

    public static LootEntityProperty.C_76358819<?> getSerializer(Identifier identifier) {
        LootEntityProperty.C_76358819<?> c_76358819 = SERIALIZERS_BY_ID.get(identifier);
        if (c_76358819 == null) {
            throw new IllegalArgumentException("Unknown loot item condition '" + identifier + "'");
        } else {
            return c_76358819;
        }
    }

    public static <T extends LootEntityProperty> LootEntityProperty.C_76358819<T> getSerializer(T lootEntityProperty) {
        LootEntityProperty.C_76358819<T> c_76358819 = (LootEntityProperty.C_76358819<T>)SERIALIZERS_BY_TYPE.get(lootEntityProperty.getClass());
        if (c_76358819 == null) {
            throw new IllegalArgumentException("Unknown loot item condition " + lootEntityProperty);
        } else {
            return c_76358819;
        }
    }

    public static <T> Predicate<T> m_69722313(Predicate<T>[] predicates) {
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

    public static <T> Predicate<T> m_92398274(Predicate<T>[] predicates) {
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
        registerSerializer(new C_37488498.C_64098146());
        registerSerializer(new C_85110590.C_55849954());
        registerSerializer(new RandomChanceCondition.Serializer());
        registerSerializer(new RandomChanceWithLootingCondition.Serializer());
        registerSerializer(new EntityPropertiesCondition.Serializer());
        registerSerializer(new KilledByPlayerCondition.Serializer());
        registerSerializer(new EntityScoresCondition.Serializer());
        registerSerializer(new C_15427523.C_48817687());
        registerSerializer(new C_42477952.C_20314695());
        registerSerializer(new C_31771603.C_45267378());
        registerSerializer(new C_52452108.C_67005722());
        registerSerializer(new C_54551586.C_90323668());
        registerSerializer(new C_68137319.C_40185333());
        registerSerializer(new C_24054759.C_17484277());
        registerSerializer(new C_17448060.C_73681122());
    }

    public static class Serializer implements JsonDeserializer<LootEntityProperty>, JsonSerializer<LootEntityProperty> {
        public LootEntityProperty deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "condition");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "condition"));

            LootEntityProperty.C_76358819<?> c_76358819;
            try {
                c_76358819 = LootItemConditions.getSerializer(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown condition '" + identifier + "'");
            }

            return c_76358819.m_57436728(jsonObject, jsonDeserializationContext);
        }

        public JsonElement serialize(LootEntityProperty lootEntityProperty, Type type, JsonSerializationContext jsonSerializationContext) {
            LootEntityProperty.C_76358819<LootEntityProperty> c_76358819 = LootItemConditions.getSerializer(lootEntityProperty);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("condition", c_76358819.m_66280839().toString());
            c_76358819.m_97904703(jsonObject, lootEntityProperty, jsonSerializationContext);
            return jsonObject;
        }
    }
}

