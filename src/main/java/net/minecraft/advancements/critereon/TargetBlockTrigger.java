package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;

public class TargetBlockTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("target_hit");

    public ResourceLocation getId() {
        return ID;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, ContextAwarePredicate contextAwarePredicate, DeserializationContext deserializationContext) {
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(jsonObject.get("signal_strength"));
        ContextAwarePredicate contextAwarePredicate2 = EntityPredicate.fromJson(jsonObject, "projectile", deserializationContext);
        return new TriggerInstance(contextAwarePredicate, ints, contextAwarePredicate2);
    }

    public void trigger(ServerPlayer serverPlayer, Entity entity, Vec3 vec3, int i) {
        LootContext lootContext = EntityPredicate.createContext(serverPlayer, entity);
        this.trigger(serverPlayer, (triggerInstance) -> {
            return triggerInstance.matches(lootContext, vec3, i);
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Ints signalStrength;
        private final ContextAwarePredicate projectile;

        public TriggerInstance(ContextAwarePredicate contextAwarePredicate, MinMaxBounds.Ints ints, ContextAwarePredicate contextAwarePredicate2) {
            super(TargetBlockTrigger.ID, contextAwarePredicate);
            this.signalStrength = ints;
            this.projectile = contextAwarePredicate2;
        }

        public static TriggerInstance targetHit(MinMaxBounds.Ints ints, ContextAwarePredicate contextAwarePredicate) {
            return new TriggerInstance(ContextAwarePredicate.ANY, ints, contextAwarePredicate);
        }

        public JsonObject serializeToJson(SerializationContext serializationContext) {
            JsonObject jsonObject = super.serializeToJson(serializationContext);
            jsonObject.add("signal_strength", this.signalStrength.serializeToJson());
            jsonObject.add("projectile", this.projectile.toJson(serializationContext));
            return jsonObject;
        }

        public boolean matches(LootContext lootContext, Vec3 vec3, int i) {
            if (!this.signalStrength.matches(i)) {
                return false;
            } else {
                return this.projectile.matches(lootContext);
            }
        }
    }
}

