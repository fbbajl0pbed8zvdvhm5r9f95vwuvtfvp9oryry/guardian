package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class EffectsChangedTrigger extends SimpleCriterionTrigger<EffectsChangedTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("effects_changed");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public EffectsChangedTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        MobEffectsPredicate mobEffectsPredicate = MobEffectsPredicate.fromJson(json.get("effects"));
        return new EffectsChangedTrigger.TriggerInstance(entityPredicate, mobEffectsPredicate);
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, effects -> effects.matches(player));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MobEffectsPredicate effects;

        public TriggerInstance(EntityPredicate.Composite player, MobEffectsPredicate effects) {
            super(EffectsChangedTrigger.ID, player);
            this.effects = effects;
        }

        public static EffectsChangedTrigger.TriggerInstance hasEffects(MobEffectsPredicate effects) {
            return new EffectsChangedTrigger.TriggerInstance(EntityPredicate.Composite.ANY, effects);
        }

        public boolean matches(ServerPlayer player) {
            return this.effects.matches(player);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("effects", this.effects.serializeToJson());
            return jsonObject;
        }
    }
}

