package net.minecraft.world.gen.loot.properties;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Map;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_03310475;
import net.minecraft.unmapped.C_20818361;
import net.minecraft.unmapped.C_34512972;
import net.minecraft.unmapped.C_36232424;
import net.minecraft.unmapped.C_80214260;
import net.minecraft.unmapped.C_87434313;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.entries.EmptyLootEntry;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.entries.LootTableLootEntry;
import org.apache.commons.lang3.ArrayUtils;

public class LootEntityProperties {
    private static final Map<Identifier, LootPoolEntry.Serializer<?>> SERIALIZERS_BY_ID = Maps.newHashMap();
    private static final Map<Class<?>, LootPoolEntry.Serializer<?>> SERIALIZERS_BY_TYPE = Maps.newHashMap();

    private static void registerSerializer(LootPoolEntry.Serializer<?> serializer) {
        SERIALIZERS_BY_ID.put(serializer.m_03340777(), serializer);
        SERIALIZERS_BY_TYPE.put(serializer.m_82594026(), serializer);
    }

    static {
        registerSerializer(C_87434313.m_32917894(new Identifier("alternatives"), C_36232424.class, C_36232424::new));
        registerSerializer(C_87434313.m_32917894(new Identifier("sequence"), C_80214260.class, C_80214260::new));
        registerSerializer(C_87434313.m_32917894(new Identifier("group"), C_20818361.class, C_20818361::new));
        registerSerializer(new EmptyLootEntry.C_75976483());
        registerSerializer(new ItemLootEntry.C_42655243());
        registerSerializer(new LootTableLootEntry.C_16678604());
        registerSerializer(new C_34512972.C_93620897());
        registerSerializer(new C_03310475.C_57571633());
    }

    public static class C_58476121 implements JsonDeserializer<LootPoolEntry>, JsonSerializer<LootPoolEntry> {
        public LootPoolEntry deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entry");
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "type"));
            LootPoolEntry.Serializer<?> serializer = LootEntityProperties.SERIALIZERS_BY_ID.get(identifier);
            if (serializer == null) {
                throw new JsonParseException("Unknown item type: " + identifier);
            }

            LootEntityProperty[] lootEntityPropertys = JsonUtils.deserializeOrDefault(
                jsonObject, "conditions", new LootEntityProperty[0], jsonDeserializationContext, LootEntityProperty[].class
            );
            return serializer.m_97949166(jsonObject, jsonDeserializationContext, lootEntityPropertys);
        }

        public JsonElement serialize(LootPoolEntry lootPoolEntry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            LootPoolEntry.Serializer<LootPoolEntry> serializer = m_67216022(lootPoolEntry.getClass());
            jsonObject.addProperty("type", serializer.m_03340777().toString());
            if (!ArrayUtils.isEmpty(lootPoolEntry.f_44727441)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPoolEntry.f_44727441));
            }

            serializer.m_14362560(jsonObject, lootPoolEntry, jsonSerializationContext);
            return jsonObject;
        }

        private static LootPoolEntry.Serializer<LootPoolEntry> m_67216022(Class<?> class_) {
            LootPoolEntry.Serializer<?> serializer = LootEntityProperties.SERIALIZERS_BY_TYPE.get(class_);
            if (serializer == null) {
                throw new JsonParseException("Unknown item type: " + class_);
            } else {
                return (LootPoolEntry.Serializer<LootPoolEntry>)serializer;
            }
        }
    }
}

