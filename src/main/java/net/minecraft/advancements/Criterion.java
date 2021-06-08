package net.minecraft.advancements;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public class Criterion {
    private final CriterionTriggerInstance trigger;

    public Criterion(CriterionTriggerInstance criterionTriggerInstance) {
        this.trigger = criterionTriggerInstance;
    }

    public Criterion() {
        this.trigger = null;
    }

    public void serializeToNetwork(FriendlyByteBuf buffer) {
    }

    public static Criterion criterionFromJson(JsonObject json, DeserializationContext conditionParser) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "trigger"));
        CriterionTrigger<?> criterionTrigger = CriteriaTriggers.getCriterion(resourceLocation);
        if (criterionTrigger == null) {
            throw new JsonSyntaxException("Invalid criterion trigger: " + resourceLocation);
        }

        CriterionTriggerInstance criterionTriggerInstance = criterionTrigger.createInstance(
            GsonHelper.getAsJsonObject(json, "conditions", new JsonObject()), conditionParser
        );
        return new Criterion(criterionTriggerInstance);
    }

    public static Criterion criterionFromNetwork(FriendlyByteBuf buffer) {
        return new Criterion();
    }

    /**
     * Deserializes all criterions defined within a JSON object.
     */
    public static Map<String, Criterion> criteriaFromJson(JsonObject json, DeserializationContext conditionParser) {
        Map<String, Criterion> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : json.entrySet()) {
            map.put(entry.getKey(), criterionFromJson(GsonHelper.convertToJsonObject(entry.getValue(), "criterion"), conditionParser));
        }

        return map;
    }

    /**
     * Read criteria from {@code buf}.
     * 
     * @return the read criteria. Each key-value pair consists of a {@code Criterion} and its name.
     * @see #serializeToNetwork(Map, PacketBuffer)
     */
    public static Map<String, Criterion> criteriaFromNetwork(FriendlyByteBuf bus) {
        return bus.readMap(FriendlyByteBuf::readUtf, Criterion::criterionFromNetwork);
    }

    /**
     * Write {@code criteria} to {@code buf}.
     * 
     * @see #criteriaFromNetwork(PacketBuffer)
     */
    public static void serializeToNetwork(Map<String, Criterion> criteria, FriendlyByteBuf buf) {
        buf.writeMap(criteria, FriendlyByteBuf::writeUtf, (friendlyByteBuf, criterion) -> criterion.serializeToNetwork(friendlyByteBuf));
    }

    @Nullable
    public CriterionTriggerInstance getTrigger() {
        return this.trigger;
    }

    public JsonElement serializeToJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("trigger", this.trigger.getCriterion().toString());
        JsonObject jsonObject2 = this.trigger.serializeToJson(SerializationContext.INSTANCE);
        if (jsonObject2.size() != 0) {
            jsonObject.add("conditions", jsonObject2);
        }

        return jsonObject;
    }
}

