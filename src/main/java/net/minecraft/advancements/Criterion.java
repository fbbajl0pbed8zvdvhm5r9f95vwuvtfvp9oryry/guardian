package net.minecraft.advancements;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

public record Criterion<T extends CriterionTriggerInstance>(CriterionTrigger<T> trigger, T triggerInstance) {
    public static Criterion<?> criterionFromJson(JsonObject json, DeserializationContext context) {
        ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "trigger"));
        CriterionTrigger<?> criterionTrigger = CriteriaTriggers.getCriterion(resourceLocation);
        if (criterionTrigger == null) {
            throw new JsonSyntaxException("Invalid criterion trigger: " + resourceLocation);
        } else {
            return criterionFromJson(json, context, criterionTrigger);
        }
    }

    private static <T extends CriterionTriggerInstance> Criterion<T> criterionFromJson(
        JsonObject json, DeserializationContext deserializationContext, CriterionTrigger<T> trigger
    ) {
        T criterionTriggerInstance = trigger.createInstance(GsonHelper.getAsJsonObject(json, "conditions", new JsonObject()), deserializationContext);
        return new Criterion<>(trigger, criterionTriggerInstance);
    }

    public static Map<String, Criterion<?>> criteriaFromJson(JsonObject json, DeserializationContext context) {
        Map<String, Criterion<?>> map = Maps.newHashMap();

        for (Entry<String, JsonElement> entry : json.entrySet()) {
            map.put(entry.getKey(), criterionFromJson(GsonHelper.convertToJsonObject(entry.getValue(), "criterion"), context));
        }

        return map;
    }

    public JsonElement serializeToJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("trigger", Objects.requireNonNull(CriteriaTriggers.getId(this.trigger), "Unregistered trigger").toString());
        JsonObject jsonObject2 = this.triggerInstance.serializeToJson();
        if (jsonObject2.size() != 0) {
            jsonObject.add("conditions", jsonObject2);
        }

        return jsonObject;
    }
}

