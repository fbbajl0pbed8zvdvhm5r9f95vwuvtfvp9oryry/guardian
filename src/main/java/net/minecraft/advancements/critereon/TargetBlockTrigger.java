package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;

public class TargetBlockTrigger extends SimpleCriterionTrigger<TargetBlockTrigger.TriggerInstance> {
    public TargetBlockTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("signal_strength"));
        Optional<ContextAwarePredicate> optional = EntityPredicate.fromJson(json, "projectile", deserializationContext);
        return new TargetBlockTrigger.TriggerInstance(player, ints, optional);
    }

    public void trigger(ServerPlayer player, Entity projectile, Vec3 vector, int signalStrength) {
        LootContext lootContext = EntityPredicate.createContext(player, projectile);
        this.trigger(player, instance -> instance.matches(lootContext, vector, signalStrength));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Ints signalStrength;
        private final Optional<ContextAwarePredicate> projectile;

        public TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Ints signalStrength, Optional<ContextAwarePredicate> projectile) {
            super(player);
            this.signalStrength = signalStrength;
            this.projectile = projectile;
        }

        public static Criterion<TargetBlockTrigger.TriggerInstance> targetHit(MinMaxBounds.Ints signalStrength, Optional<ContextAwarePredicate> projectile) {
            return CriteriaTriggers.TARGET_BLOCK_HIT.createCriterion(new TargetBlockTrigger.TriggerInstance(Optional.empty(), signalStrength, projectile));
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            jsonObject.add("signal_strength", this.signalStrength.serializeToJson());
            this.projectile.ifPresent(contextAwarePredicate -> jsonObject.add("projectile", contextAwarePredicate.toJson()));
            return jsonObject;
        }

        public boolean matches(LootContext context, Vec3 vector, int signalStrength) {
            return !this.signalStrength.matches(signalStrength) ? false : !this.projectile.isPresent() || this.projectile.get().matches(context);
        }
    }
}

