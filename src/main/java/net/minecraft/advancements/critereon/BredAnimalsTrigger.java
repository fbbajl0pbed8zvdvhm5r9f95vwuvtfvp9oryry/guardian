package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.loot.LootContext;

public class BredAnimalsTrigger extends SimpleCriterionTrigger<BredAnimalsTrigger.TriggerInstance> {
    public BredAnimalsTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Optional<ContextAwarePredicate> optional = EntityPredicate.fromJson(json, "parent", deserializationContext);
        Optional<ContextAwarePredicate> optional2 = EntityPredicate.fromJson(json, "partner", deserializationContext);
        Optional<ContextAwarePredicate> optional3 = EntityPredicate.fromJson(json, "child", deserializationContext);
        return new BredAnimalsTrigger.TriggerInstance(player, optional, optional2, optional3);
    }

    public void trigger(ServerPlayer player, Animal parent, Animal partner, @Nullable AgeableMob child) {
        LootContext lootContext = EntityPredicate.createContext(player, parent);
        LootContext lootContext2 = EntityPredicate.createContext(player, partner);
        LootContext lootContext3 = child != null ? EntityPredicate.createContext(player, child) : null;
        this.trigger(player, instance -> instance.matches(lootContext, lootContext2, lootContext3));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> parent;
        private final Optional<ContextAwarePredicate> partner;
        private final Optional<ContextAwarePredicate> child;

        public TriggerInstance(
            Optional<ContextAwarePredicate> player,
            Optional<ContextAwarePredicate> parent,
            Optional<ContextAwarePredicate> partner,
            Optional<ContextAwarePredicate> child
        ) {
            super(player);
            this.parent = parent;
            this.partner = partner;
            this.child = child;
        }

        public static Criterion<BredAnimalsTrigger.TriggerInstance> bredAnimals() {
            return CriteriaTriggers.BRED_ANIMALS
                .createCriterion(new BredAnimalsTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
        }

        public static Criterion<BredAnimalsTrigger.TriggerInstance> bredAnimals(EntityPredicate.Builder child) {
            return CriteriaTriggers.BRED_ANIMALS
                .createCriterion(
                    new BredAnimalsTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(EntityPredicate.wrap(child)))
                );
        }

        public static Criterion<BredAnimalsTrigger.TriggerInstance> bredAnimals(
            Optional<EntityPredicate> parent, Optional<EntityPredicate> partner, Optional<EntityPredicate> child
        ) {
            return CriteriaTriggers.BRED_ANIMALS
                .createCriterion(
                    new BredAnimalsTrigger.TriggerInstance(
                        Optional.empty(), EntityPredicate.wrap(parent), EntityPredicate.wrap(partner), EntityPredicate.wrap(child)
                    )
                );
        }

        public boolean matches(LootContext parentContext, LootContext partnerContext, @Nullable LootContext childContext) {
            return !this.child.isPresent() || childContext != null && this.child.get().matches(childContext)
                ? matches(this.parent, parentContext) && matches(this.partner, partnerContext)
                    || matches(this.parent, partnerContext) && matches(this.partner, parentContext)
                : false;
        }

        private static boolean matches(Optional<ContextAwarePredicate> predicate, LootContext context) {
            return predicate.isEmpty() || predicate.get().matches(context);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.parent.ifPresent(contextAwarePredicate -> jsonObject.add("parent", contextAwarePredicate.toJson()));
            this.partner.ifPresent(contextAwarePredicate -> jsonObject.add("partner", contextAwarePredicate.toJson()));
            this.child.ifPresent(contextAwarePredicate -> jsonObject.add("child", contextAwarePredicate.toJson()));
            return jsonObject;
        }
    }
}

