package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.loot.LootContext;

public class TameAnimalTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        Optional<ContextAwarePredicate> optional2 = EntityPredicate.fromJson(jsonObject, "entity", deserializationContext);
        return new TriggerInstance(optional, optional2);
    }

    public void trigger(ServerPlayer serverPlayer, Animal animal) {
        LootContext lootContext = EntityPredicate.createContext(serverPlayer, animal);
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(lootContext);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> entity;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, Optional<ContextAwarePredicate> optional2) {
            super(optional);
            this.entity = optional2;
        }

        public static Criterion<TriggerInstance> tamedAnimal() {
            return CriteriaTriggers.TAME_ANIMAL.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty()));
        }

        public static Criterion<TriggerInstance> tamedAnimal(EntityPredicate.Builder builder) {
            return CriteriaTriggers.TAME_ANIMAL.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(EntityPredicate.wrap(builder))));
        }

        public boolean matches(LootContext lootContext) {
            return this.entity.isEmpty() || ((ContextAwarePredicate)this.entity.get()).matches(lootContext);
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.entity.ifPresent((contextAwarePredicate) -> {
                jsonObject.add("entity", contextAwarePredicate.toJson());
            });
            return jsonObject;
        }
    }
}

