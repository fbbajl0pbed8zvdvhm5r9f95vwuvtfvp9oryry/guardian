package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;

public class PlayerHurtEntityTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("player_hurt_entity");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate contextAwarePredicate, DeserializationContext deserializationContext) {
        DamagePredicate damagePredicate = DamagePredicate.fromJson(jsonObject.get("damage"));
        ContextAwarePredicate contextAwarePredicate2 = EntityPredicate.fromJson(jsonObject, "entity", deserializationContext);
        return new TriggerInstance(contextAwarePredicate, damagePredicate, contextAwarePredicate2);
    }

    public void trigger(ServerPlayer serverPlayer, Entity entity, DamageSource damageSource, float f, float g, boolean bl) {
        LootContext lootContext = EntityPredicate.createContext(serverPlayer, entity);
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(serverPlayer, lootContext, damageSource, f, g, bl);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final DamagePredicate damage;
        private final ContextAwarePredicate entity;

        public TriggerInstance(ContextAwarePredicate contextAwarePredicate, DamagePredicate damagePredicate, ContextAwarePredicate contextAwarePredicate2) {
            super(PlayerHurtEntityTrigger.ID, contextAwarePredicate);
            this.damage = damagePredicate;
            this.entity = contextAwarePredicate2;
        }

        public static TriggerInstance playerHurtEntity() {
            return new TriggerInstance(ContextAwarePredicate.ANY, DamagePredicate.ANY, ContextAwarePredicate.ANY);
        }

        public static TriggerInstance playerHurtEntity(DamagePredicate damagePredicate) {
            return new TriggerInstance(ContextAwarePredicate.ANY, damagePredicate, ContextAwarePredicate.ANY);
        }

        public static TriggerInstance playerHurtEntity(DamagePredicate.Builder builder) {
            return new TriggerInstance(ContextAwarePredicate.ANY, builder.build(), ContextAwarePredicate.ANY);
        }

        public static TriggerInstance playerHurtEntity(EntityPredicate entityPredicate) {
            return new TriggerInstance(ContextAwarePredicate.ANY, DamagePredicate.ANY, EntityPredicate.wrap(entityPredicate));
        }

        public static TriggerInstance playerHurtEntity(DamagePredicate damagePredicate, EntityPredicate entityPredicate) {
            return new TriggerInstance(ContextAwarePredicate.ANY, damagePredicate, EntityPredicate.wrap(entityPredicate));
        }

        public static TriggerInstance playerHurtEntity(DamagePredicate.Builder builder, EntityPredicate entityPredicate) {
            return new TriggerInstance(ContextAwarePredicate.ANY, builder.build(), EntityPredicate.wrap(entityPredicate));
        }

        public boolean matches(ServerPlayer serverPlayer, LootContext lootContext, DamageSource damageSource, float f, float g, boolean bl) {
            if (!this.damage.matches(serverPlayer, damageSource, f, g, bl)) {
                return false;
            } else {
                return this.entity.matches(lootContext);
            }
        }

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            JsonObject jsonObject = super.serializeToJson(serializationContext);
            jsonObject.add("damage", this.damage.serializeToJson());
            jsonObject.add("entity", this.entity.toJson(serializationContext));
            return jsonObject;
        }
    }
}

