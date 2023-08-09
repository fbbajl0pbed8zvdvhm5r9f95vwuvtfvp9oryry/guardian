package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.loot.LootContext;

public class TameAnimalTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("tame_animal");

    public ResourceLocation getId() {
        return ID;
    }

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
            super(TameAnimalTrigger.ID, optional);
            this.entity = optional2;
        }

        public static TriggerInstance tamedAnimal() {
            return new TriggerInstance(Optional.empty(), Optional.empty());
        }

        public static TriggerInstance tamedAnimal(Optional<EntityPredicate> optional) {
            return new TriggerInstance(Optional.empty(), EntityPredicate.wrap(optional));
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

