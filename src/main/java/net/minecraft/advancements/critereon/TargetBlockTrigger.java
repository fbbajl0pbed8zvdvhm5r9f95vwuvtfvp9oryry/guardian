package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.Vec3;

public class TargetBlockTrigger extends SimpleCriterionTrigger<TargetBlockTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("target_hit");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public TargetBlockTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("signal_strength"));
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "projectile", conditionsParser);
        return new TargetBlockTrigger.TriggerInstance(entityPredicate, ints, composite);
    }

    public void trigger(ServerPlayer player, Entity projectile, Vec3 vector, int signalStrength) {
        LootContext lootContext = EntityPredicate.createContext(player, projectile);
        this.trigger(player, triggerInstance -> triggerInstance.matches(lootContext, vector, signalStrength));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Ints signalStrength;
        private final EntityPredicate.Composite projectile;

        public TriggerInstance(EntityPredicate.Composite composite, MinMaxBounds.Ints ints, EntityPredicate.Composite composite2) {
            super(TargetBlockTrigger.ID, composite);
            this.signalStrength = ints;
            this.projectile = composite2;
        }

        public static TargetBlockTrigger.TriggerInstance targetHit(MinMaxBounds.Ints signalStrength, EntityPredicate.Composite projectile) {
            return new TargetBlockTrigger.TriggerInstance(EntityPredicate.Composite.ANY, signalStrength, projectile);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("signal_strength", this.signalStrength.serializeToJson());
            jsonObject.add("projectile", this.projectile.toJson(conditions));
            return jsonObject;
        }

        public boolean matches(LootContext context, Vec3 vector, int signalStrength) {
            return !this.signalStrength.matches(signalStrength) ? false : this.projectile.matches(context);
        }
    }
}

