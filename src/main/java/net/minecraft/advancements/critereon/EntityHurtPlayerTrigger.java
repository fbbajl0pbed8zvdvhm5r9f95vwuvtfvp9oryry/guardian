package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public class EntityHurtPlayerTrigger extends SimpleCriterionTrigger<EntityHurtPlayerTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("entity_hurt_player");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public EntityHurtPlayerTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        DamagePredicate damagePredicate = DamagePredicate.fromJson(json.get("damage"));
        return new EntityHurtPlayerTrigger.TriggerInstance(entityPredicate, damagePredicate);
    }

    public void trigger(ServerPlayer player, DamageSource source, float amountDealt, float amountTaken, boolean wasBlocked) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(player, source, amountDealt, amountTaken, wasBlocked));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final DamagePredicate damage;

        public TriggerInstance(EntityPredicate.Composite composite, DamagePredicate damagePredicate) {
            super(EntityHurtPlayerTrigger.ID, composite);
            this.damage = damagePredicate;
        }

        public static EntityHurtPlayerTrigger.TriggerInstance entityHurtPlayer() {
            return new EntityHurtPlayerTrigger.TriggerInstance(EntityPredicate.Composite.ANY, DamagePredicate.ANY);
        }

        public static EntityHurtPlayerTrigger.TriggerInstance entityHurtPlayer(DamagePredicate damagePredicate) {
            return new EntityHurtPlayerTrigger.TriggerInstance(EntityPredicate.Composite.ANY, damagePredicate);
        }

        public static EntityHurtPlayerTrigger.TriggerInstance entityHurtPlayer(DamagePredicate.Builder damageConditionBuilder) {
            return new EntityHurtPlayerTrigger.TriggerInstance(EntityPredicate.Composite.ANY, damageConditionBuilder.build());
        }

        public boolean matches(ServerPlayer player, DamageSource source, float amountDealt, float amountTaken, boolean wasBlocked) {
            return this.damage.matches(player, source, amountDealt, amountTaken, wasBlocked);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("damage", this.damage.serializeToJson());
            return jsonObject;
        }
    }
}

