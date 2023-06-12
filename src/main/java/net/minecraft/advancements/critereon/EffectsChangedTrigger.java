package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class EffectsChangedTrigger extends SimpleCriterionTrigger<EffectsChangedTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("effects_changed");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public EffectsChangedTrigger.TriggerInstance createInstance(JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext) {
        MobEffectsPredicate mobEffectsPredicate = MobEffectsPredicate.fromJson(json.get("effects"));
        ContextAwarePredicate contextAwarePredicate = EntityPredicate.fromJson(json, "source", deserializationContext);
        return new EffectsChangedTrigger.TriggerInstance(predicate, mobEffectsPredicate, contextAwarePredicate);
    }

    public void trigger(ServerPlayer player, @Nullable Entity source) {
        LootContext lootContext = source != null ? EntityPredicate.createContext(player, source) : null;
        this.trigger(player, instance -> instance.matches(player, lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MobEffectsPredicate effects;
        private final ContextAwarePredicate source;

        public TriggerInstance(ContextAwarePredicate player, MobEffectsPredicate effects, ContextAwarePredicate source) {
            super(EffectsChangedTrigger.ID, player);
            this.effects = effects;
            this.source = source;
        }

        public static EffectsChangedTrigger.TriggerInstance hasEffects(MobEffectsPredicate effects) {
            return new EffectsChangedTrigger.TriggerInstance(ContextAwarePredicate.ANY, effects, ContextAwarePredicate.ANY);
        }

        public static EffectsChangedTrigger.TriggerInstance gotEffectsFrom(EntityPredicate source) {
            return new EffectsChangedTrigger.TriggerInstance(ContextAwarePredicate.ANY, MobEffectsPredicate.ANY, EntityPredicate.wrap(source));
        }

        public boolean matches(ServerPlayer player, @Nullable LootContext lootContext) {
            return !this.effects.matches(player) ? false : this.source == ContextAwarePredicate.ANY || lootContext != null && this.source.matches(lootContext);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("effects", this.effects.serializeToJson());
            jsonObject.add("source", this.source.toJson(conditions));
            return jsonObject;
        }
    }
}

