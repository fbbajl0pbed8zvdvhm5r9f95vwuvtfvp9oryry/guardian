package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class LevitationTrigger extends SimpleCriterionTrigger<LevitationTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("levitation");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public LevitationTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser) {
        DistancePredicate distancePredicate = DistancePredicate.fromJson(json.get("distance"));
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("duration"));
        return new LevitationTrigger.TriggerInstance(entityPredicate, distancePredicate, ints);
    }

    public void trigger(ServerPlayer player, Vec3 startPos, int duration) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(player, startPos, duration));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final DistancePredicate distance;
        private final MinMaxBounds.Ints duration;

        public TriggerInstance(EntityPredicate.Composite composite, DistancePredicate distancePredicate, MinMaxBounds.Ints ints) {
            super(LevitationTrigger.ID, composite);
            this.distance = distancePredicate;
            this.duration = ints;
        }

        public static LevitationTrigger.TriggerInstance levitated(DistancePredicate distance) {
            return new LevitationTrigger.TriggerInstance(EntityPredicate.Composite.ANY, distance, MinMaxBounds.Ints.ANY);
        }

        public boolean matches(ServerPlayer player, Vec3 startPos, int duration) {
            return !this.distance.matches(startPos.x, startPos.y, startPos.z, player.getX(), player.getY(), player.getZ())
                ? false
                : this.duration.matches(duration);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("distance", this.distance.serializeToJson());
            jsonObject.add("duration", this.duration.serializeToJson());
            return jsonObject;
        }
    }
}

