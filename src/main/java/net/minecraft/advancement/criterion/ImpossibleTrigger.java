package net.minecraft.advancement.criterion;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.advancement.PlayerAdvancements;
import net.minecraft.resource.Identifier;

public class ImpossibleTrigger implements CriterionTrigger<ImpossibleTrigger.Instance> {
    private static final Identifier ID = new Identifier("impossible");

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public void addListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ImpossibleTrigger.Instance> listener) {
    }

    @Override
    public void removeListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<ImpossibleTrigger.Instance> listener) {
    }

    @Override
    public void clearListeners(PlayerAdvancements playerAdvancements) {
    }

    public ImpossibleTrigger.Instance deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        return new ImpossibleTrigger.Instance();
    }

    public static class Instance extends AbstractCriterionTriggerInstance {
        public Instance() {
            super(ImpossibleTrigger.ID);
        }
    }
}

