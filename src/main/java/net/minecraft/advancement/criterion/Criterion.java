package net.minecraft.advancement.criterion;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class Criterion {
    private final CriterionTriggerInstance trigger;

    public Criterion(CriterionTriggerInstance criterionTriggerInstance) {
        this.trigger = criterionTriggerInstance;
    }

    public Criterion() {
        this.trigger = null;
    }

    public void serialize(PacketByteBuf packetByteBuf) {
    }

    public static Criterion deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "trigger"));
        CriterionTrigger<?> criterionTrigger = CriterionTriggers.get(identifier);
        if (criterionTrigger == null) {
            throw new JsonSyntaxException("Invalid criterion trigger: " + identifier);
        }

        CriterionTriggerInstance criterionTriggerInstance = criterionTrigger.deserialize(
            JsonUtils.getJsonObjectOrDefault(jsonObject, "conditions", new JsonObject()), jsonDeserializationContext
        );
        return new Criterion(criterionTriggerInstance);
    }

    public static Criterion deserialize(PacketByteBuf packetByteBuf) {
        return new Criterion();
    }

    public static Map<String, Criterion> deserializeCriteria(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Map<String, Criterion> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            map.put(entry.getKey(), deserialize(JsonUtils.asJsonObject(entry.getValue(), "criterion"), jsonDeserializationContext));
        }

        return map;
    }

    public static Map<String, Criterion> deserializeCriteria(PacketByteBuf packetByteBuf) {
        Map<String, Criterion> map = Maps.newHashMap();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            map.put(packetByteBuf.readString(32767), deserialize(packetByteBuf));
        }

        return map;
    }

    public static void serialize(Map<String, Criterion> map, PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(map.size());

        for (Entry<String, Criterion> entry : map.entrySet()) {
            packetByteBuf.writeString(entry.getKey());
            entry.getValue().serialize(packetByteBuf);
        }
    }

    @Nullable
    public CriterionTriggerInstance getTrigger() {
        return this.trigger;
    }

    public JsonElement toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("trigger", this.trigger.getId().toString());
        jsonObject.add("conditions", this.trigger.toJson());
        return jsonObject;
    }
}

