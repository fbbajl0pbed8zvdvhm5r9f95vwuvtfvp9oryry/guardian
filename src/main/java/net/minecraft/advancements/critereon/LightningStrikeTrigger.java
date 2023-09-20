package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.storage.loot.LootContext;

public class LightningStrikeTrigger extends SimpleCriterionTrigger<LightningStrikeTrigger.TriggerInstance> {
    public LightningStrikeTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Optional<ContextAwarePredicate> optional = EntityPredicate.fromJson(json, "lightning", deserializationContext);
        Optional<ContextAwarePredicate> optional2 = EntityPredicate.fromJson(json, "bystander", deserializationContext);
        return new LightningStrikeTrigger.TriggerInstance(player, optional, optional2);
    }

    public void trigger(ServerPlayer player, LightningBolt lightning, List<Entity> nearbyEntities) {
        List<LootContext> list = nearbyEntities.stream().map(entity -> EntityPredicate.createContext(player, entity)).collect(Collectors.toList());
        LootContext lootContext = EntityPredicate.createContext(player, lightning);
        this.trigger(player, instance -> instance.matches(lootContext, list));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<ContextAwarePredicate> lightning;
        private final Optional<ContextAwarePredicate> bystander;

        public TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> lightning, Optional<ContextAwarePredicate> bystander) {
            super(player);
            this.lightning = lightning;
            this.bystander = bystander;
        }

        public static Criterion<LightningStrikeTrigger.TriggerInstance> lightningStrike(
            Optional<EntityPredicate> lightning, Optional<EntityPredicate> bystander
        ) {
            return CriteriaTriggers.LIGHTNING_STRIKE
                .createCriterion(new LightningStrikeTrigger.TriggerInstance(Optional.empty(), EntityPredicate.wrap(lightning), EntityPredicate.wrap(bystander)));
        }

        public boolean matches(LootContext playerContext, List<LootContext> entityContexts) {
            return this.lightning.isPresent() && !this.lightning.get().matches(playerContext)
                ? false
                : !this.bystander.isPresent() || !entityContexts.stream().noneMatch(this.bystander.get()::matches);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.lightning.ifPresent(contextAwarePredicate -> jsonObject.add("lightning", contextAwarePredicate.toJson()));
            this.bystander.ifPresent(contextAwarePredicate -> jsonObject.add("bystander", contextAwarePredicate.toJson()));
            return jsonObject;
        }
    }
}

