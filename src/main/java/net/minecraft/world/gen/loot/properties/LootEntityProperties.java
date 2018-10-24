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
import net.minecraft.unmapped.C_1033325;
import net.minecraft.unmapped.C_1565121;
import net.minecraft.unmapped.C_2196367;
import net.minecraft.unmapped.C_4516181;
import net.minecraft.unmapped.C_6090468;
import net.minecraft.unmapped.C_7198926;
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
        SERIALIZERS_BY_ID.put(serializer.m_1988199(), serializer);
        SERIALIZERS_BY_TYPE.put(serializer.m_4997354(), serializer);
    }

    static {
        registerSerializer(C_1033325.m_0859645(new Identifier("alternatives"), C_1565121.class, C_1565121::new));
        registerSerializer(C_1033325.m_0859645(new Identifier("sequence"), C_2196367.class, C_2196367::new));
        registerSerializer(C_1033325.m_0859645(new Identifier("group"), C_7198926.class, C_7198926::new));
        registerSerializer(new EmptyLootEntry.C_2405053());
        registerSerializer(new ItemLootEntry.C_1895971());
        registerSerializer(new LootTableLootEntry.C_3955296());
        registerSerializer(new C_4516181.C_1353076());
        registerSerializer(new C_6090468.C_7681848());
    }

    public static class C_5583757 implements JsonDeserializer<LootPoolEntry>, JsonSerializer<LootPoolEntry> {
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
            return serializer.m_3740473(jsonObject, jsonDeserializationContext, lootEntityPropertys);
        }

        public JsonElement serialize(LootPoolEntry lootPoolEntry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            LootPoolEntry.Serializer<LootPoolEntry> serializer = m_6569126(lootPoolEntry.getClass());
            jsonObject.addProperty("type", serializer.m_1988199().toString());
            if (!ArrayUtils.isEmpty(lootPoolEntry.f_8061209)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPoolEntry.f_8061209));
            }

            serializer.m_7975295(jsonObject, lootPoolEntry, jsonSerializationContext);
            return jsonObject;
        }

        private static LootPoolEntry.Serializer<LootPoolEntry> m_6569126(Class<?> class_) {
            LootPoolEntry.Serializer<?> serializer = LootEntityProperties.SERIALIZERS_BY_TYPE.get(class_);
            if (serializer == null) {
                throw new JsonParseException("Unknown item type: " + class_);
            } else {
                return (LootPoolEntry.Serializer<LootPoolEntry>)serializer;
            }
        }
    }
}

