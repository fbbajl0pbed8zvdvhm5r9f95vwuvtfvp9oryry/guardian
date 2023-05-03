package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public class EntityHurtPlayerTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("entity_hurt_player");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate contextAwarePredicate, DeserializationContext deserializationContext) {
        DamagePredicate damagePredicate = DamagePredicate.fromJson(jsonObject.get("damage"));
        return new TriggerInstance(contextAwarePredicate, damagePredicate);
    }

    public void trigger(ServerPlayer serverPlayer, DamageSource damageSource, float f, float g, boolean bl) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(serverPlayer, damageSource, f, g, bl);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final DamagePredicate damage;

        public TriggerInstance(ContextAwarePredicate contextAwarePredicate, DamagePredicate damagePredicate) {
            super(EntityHurtPlayerTrigger.ID, contextAwarePredicate);
            this.damage = damagePredicate;
        }

        public static TriggerInstance entityHurtPlayer() {
            return new TriggerInstance(ContextAwarePredicate.ANY, DamagePredicate.ANY);
        }

        public static TriggerInstance entityHurtPlayer(DamagePredicate damagePredicate) {
            return new TriggerInstance(ContextAwarePredicate.ANY, damagePredicate);
        }

        public static TriggerInstance entityHurtPlayer(DamagePredicate.Builder builder) {
            return new TriggerInstance(ContextAwarePredicate.ANY, builder.build());
        }

        public boolean matches(ServerPlayer serverPlayer, DamageSource damageSource, float f, float g, boolean bl) {
            return this.damage.matches(serverPlayer, damageSource, f, g, bl);
        }

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            JsonObject jsonObject = super.serializeToJson(serializationContext);
            jsonObject.add("damage", this.damage.serializeToJson());
            return jsonObject;
        }
    }
}

