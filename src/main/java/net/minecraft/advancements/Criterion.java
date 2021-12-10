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
    @Nullable
    private final CriterionTriggerInstance trigger;

    public Criterion(CriterionTriggerInstance trigger) {
        this.trigger = trigger;
    }

    public Criterion() {
        this.trigger = null;
    }

    public void serializeToNetwork(FriendlyByteBuf buffer) {
    }

    public static Criterion criterionFromJson(JsonObject json, DeserializationContext context) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "trigger"));
        CriterionTrigger<?> criterionTrigger = CriteriaTriggers.getCriterion(resourceLocation);
        if (criterionTrigger == null) {
            throw new JsonSyntaxException("Invalid criterion trigger: " + resourceLocation);
        }

        CriterionTriggerInstance criterionTriggerInstance = criterionTrigger.createInstance(
            GsonHelper.getAsJsonObject(json, "conditions", new JsonObject()), context
        );
        return new Criterion(criterionTriggerInstance);
    }

    public static Criterion criterionFromNetwork(FriendlyByteBuf buffer) {
        return new Criterion();
    }

    public static Map<String, Criterion> criteriaFromJson(JsonObject json, DeserializationContext context) {
        Map<String, Criterion> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : json.entrySet()) {
            map.put(entry.getKey(), criterionFromJson(GsonHelper.convertToJsonObject(entry.getValue(), "criterion"), context));
        }

        return map;
    }

    public static Map<String, Criterion> criteriaFromNetwork(FriendlyByteBuf buffer) {
        return buffer.readMap(FriendlyByteBuf::readUtf, Criterion::criterionFromNetwork);
    }

    public static void serializeToNetwork(Map<String, Criterion> criteria, FriendlyByteBuf buffer) {
        buffer.writeMap(criteria, FriendlyByteBuf::writeUtf, (bufferIn, criterion) -> criterion.serializeToNetwork(bufferIn));
    }

    @Nullable
    public CriterionTriggerInstance getTrigger() {
        return this.trigger;
    }

    public JsonElement serializeToJson() {
        if (this.trigger == null) {
            throw new JsonSyntaxException("Missing trigger");
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("trigger", this.trigger.getCriterion().toString());
        JsonObject jsonObject2 = this.trigger.serializeToJson(SerializationContext.INSTANCE);
        if (jsonObject2.size() != 0) {
            jsonObject.add("conditions", jsonObject2);
        }

        return jsonObject;
    }
}

