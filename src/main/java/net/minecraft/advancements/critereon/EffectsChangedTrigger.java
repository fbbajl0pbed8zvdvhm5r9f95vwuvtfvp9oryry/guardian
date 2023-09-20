package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class EffectsChangedTrigger extends SimpleCriterionTrigger<EffectsChangedTrigger.TriggerInstance> {
    public EffectsChangedTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Optional<MobEffectsPredicate> optional = MobEffectsPredicate.fromJson(json.get("effects"));
        Optional<ContextAwarePredicate> optional2 = EntityPredicate.fromJson(json, "source", deserializationContext);
        return new EffectsChangedTrigger.TriggerInstance(player, optional, optional2);
    }

    public void trigger(ServerPlayer player, @Nullable Entity source) {
        LootContext lootContext = source != null ? EntityPredicate.createContext(player, source) : null;
        this.trigger(player, instance -> instance.matches(player, lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<MobEffectsPredicate> effects;
        private final Optional<ContextAwarePredicate> source;

        public TriggerInstance(Optional<ContextAwarePredicate> player, Optional<MobEffectsPredicate> effects, Optional<ContextAwarePredicate> source) {
            super(player);
            this.effects = effects;
            this.source = source;
        }

        public static Criterion<EffectsChangedTrigger.TriggerInstance> hasEffects(MobEffectsPredicate.Builder effects) {
            return CriteriaTriggers.EFFECTS_CHANGED
                .createCriterion(new EffectsChangedTrigger.TriggerInstance(Optional.empty(), effects.build(), Optional.empty()));
        }

        public static Criterion<EffectsChangedTrigger.TriggerInstance> gotEffectsFrom(EntityPredicate.Builder source) {
            return CriteriaTriggers.EFFECTS_CHANGED
                .createCriterion(
                    new EffectsChangedTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.of(EntityPredicate.wrap(source.build())))
                );
        }

        public boolean matches(ServerPlayer player, @Nullable LootContext lootContext) {
            return this.effects.isPresent() && !this.effects.get().matches(player)
                ? false
                : !this.source.isPresent() || lootContext != null && this.source.get().matches(lootContext);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.effects.ifPresent(mobEffectsPredicate -> jsonObject.add("effects", mobEffectsPredicate.serializeToJson()));
            this.source.ifPresent(contextAwarePredicate -> jsonObject.add("source", contextAwarePredicate.toJson()));
            return jsonObject;
        }
    }
}

