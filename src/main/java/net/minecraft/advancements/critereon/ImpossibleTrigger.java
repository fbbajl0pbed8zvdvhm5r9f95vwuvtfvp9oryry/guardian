package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;

public class ImpossibleTrigger implements CriterionTrigger<TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("impossible");

    public ResourceLocation getId() {
        return ID;
    }

    public void addPlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TriggerInstance> listener) {
    }

    public void removePlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<TriggerInstance> listener) {
    }

    public void removePlayerListeners(PlayerAdvancements playerAdvancements) {
    }

    public TriggerInstance createInstance(JsonObject jsonObject, DeserializationContext deserializationContext) {
        return new TriggerInstance();
    }

    public static class TriggerInstance implements CriterionTriggerInstance {
        public ResourceLocation getCriterion() {
            return ImpossibleTrigger.ID;
        }

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            return new JsonObject();
        }
    }
}

