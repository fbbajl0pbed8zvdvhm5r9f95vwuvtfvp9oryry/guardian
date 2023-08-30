package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class PlayerHurtEntityTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        Optional<DamagePredicate> optional2 = DamagePredicate.fromJson(jsonObject.get("damage"));
        Optional<ContextAwarePredicate> optional3 = EntityPredicate.fromJson(jsonObject, "entity", deserializationContext);
        return new TriggerInstance(optional, optional2, optional3);
    }

    public void trigger(ServerPlayer serverPlayer, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
        LootContext lootContext = EntityPredicate.createContext(serverPlayer, entity);
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(serverPlayer, lootContext, damageSource, f, g, bl);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<DamagePredicate> damage;
        private final Optional<ContextAwarePredicate> entity;

        public TriggerInstance(Optional<ContextAwarePredicate> optional, Optional<DamagePredicate> optional2, Optional<ContextAwarePredicate> optional3) {
            super(optional);
            this.damage = optional2;
            this.entity = optional3;
        }

        public static Criterion<TriggerInstance> playerHurtEntity() {
            return CriteriaTriggers.PLAYER_HURT_ENTITY.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty()));
        }

        public static Criterion<TriggerInstance> playerHurtEntityWithDamage(Optional<DamagePredicate> optional) {
            return CriteriaTriggers.PLAYER_HURT_ENTITY.createCriterion(new TriggerInstance(Optional.empty(), optional, Optional.empty()));
        }

        public static Criterion<TriggerInstance> playerHurtEntityWithDamage(DamagePredicate.Builder builder) {
            return CriteriaTriggers.PLAYER_HURT_ENTITY.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(builder.build()), Optional.empty()));
        }

        public static Criterion<TriggerInstance> playerHurtEntity(Optional<EntityPredicate> optional) {
            return CriteriaTriggers.PLAYER_HURT_ENTITY.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), EntityPredicate.wrap(optional)));
        }

        public static Criterion<TriggerInstance> playerHurtEntity(Optional<DamagePredicate> optional, Optional<EntityPredicate> optional2) {
            return CriteriaTriggers.PLAYER_HURT_ENTITY.createCriterion(new TriggerInstance(Optional.empty(), optional, EntityPredicate.wrap(optional2)));
        }

        public static Criterion<TriggerInstance> playerHurtEntity(DamagePredicate.Builder builder, Optional<EntityPredicate> optional) {
            return CriteriaTriggers.PLAYER_HURT_ENTITY.createCriterion(new TriggerInstance(Optional.empty(), Optional.of(builder.build()), EntityPredicate.wrap(optional)));
        }

        public boolean matches(ServerPlayer serverPlayer, LootContext lootContext, DamageSource damageSource, float f, float g, boolean bl) {
            if (this.damage.isPresent() && !((DamagePredicate)this.damage.get()).matches(serverPlayer, damageSource, f, g, bl)) {
                return false;
            } else {
                return !this.entity.isPresent() || ((ContextAwarePredicate)this.entity.get()).matches(lootContext);
            }
        }

        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.damage.ifPresent((damagePredicate) -> {
                jsonObject.add("damage", damagePredicate.serializeToJson());
            });
            this.entity.ifPresent((contextAwarePredicate) -> {
                jsonObject.add("entity", contextAwarePredicate.toJson());
            });
            return jsonObject;
        }
    }
}

