package net.minecraft.world.gen.loot.functions;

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
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_21188872;
import net.minecraft.unmapped.C_99364016;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class LootItemFunctions {
    private static final Map<Identifier, LootItemFunction.Serializer<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<? extends LootItemFunction>, LootItemFunction.Serializer<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();

    public static <T extends LootItemFunction> void registerSerializer(LootItemFunction.Serializer<? extends T> serializer) {
        Identifier identifier = serializer.getId();
        Class<T> class_ = (Class<T>)serializer.getType();
        if (SERIALIZERS_BY_ID.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item function name " + identifier);
        }

        if (SERIALIZERS_BY_TYPE.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item function class " + class_.getName());
        }

        SERIALIZERS_BY_ID.put(identifier, serializer);
        SERIALIZERS_BY_TYPE.put(class_, serializer);
    }

    public static LootItemFunction.Serializer<?> getSerializer(Identifier identifier) {
        LootItemFunction.Serializer<?> serializer = SERIALIZERS_BY_ID.get(identifier);
        if (serializer == null) {
            throw new IllegalArgumentException("Unknown loot item function '" + identifier + "'");
        } else {
            return serializer;
        }
    }

    public static <T extends LootItemFunction> LootItemFunction.Serializer<T> getSerializer(T lootItemFunction) {
        LootItemFunction.Serializer<T> serializer = (LootItemFunction.Serializer<T>)SERIALIZERS_BY_TYPE.get(lootItemFunction.getClass());
        if (serializer == null) {
            throw new IllegalArgumentException("Unknown loot item function " + lootItemFunction);
        } else {
            return serializer;
        }
    }

    static {
        registerSerializer(new SetCountFunction.Serializer());
        registerSerializer(new EnchantWithLevelsFunction.Serializer());
        registerSerializer(new EnchantRandomlyFunction.Serializer());
        registerSerializer(new SetNbtFunction.Serializer());
        registerSerializer(new FurnaceSmeltFunction.Serializer());
        registerSerializer(new LootingEnchantFunction.Serializer());
        registerSerializer(new SetDamageFunction.Serializer());
        registerSerializer(new SetAttributesFunction.Serializer());
        registerSerializer(new C_99364016.C_69617555());
        registerSerializer(new C_21188872.C_43001445());
    }

    public static class Serializer implements JsonDeserializer<LootItemFunction>, JsonSerializer<LootItemFunction> {
        public LootItemFunction deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "function");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "function"));

            LootItemFunction.Serializer<?> serializer;
            try {
                serializer = LootItemFunctions.getSerializer(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown function '" + identifier + "'");
            }

            return serializer.deserialize(
                jsonObject,
                jsonDeserializationContext,
                JsonUtils.deserializeOrDefault(jsonObject, "conditions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class)
            );
        }

        public JsonElement serialize(LootItemFunction lootItemFunction, Type type, JsonSerializationContext jsonSerializationContext) {
            LootItemFunction.Serializer<LootItemFunction> serializer = LootItemFunctions.getSerializer(lootItemFunction);
            JsonObject jsonObject = new JsonObject();
            serializer.serialize(jsonObject, lootItemFunction, jsonSerializationContext);
            jsonObject.addProperty("function", serializer.getId().toString());
            if (lootItemFunction.getConditions() != null && lootItemFunction.getConditions().length > 0) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootItemFunction.getConditions()));
            }

            return jsonObject;
        }
    }
}

