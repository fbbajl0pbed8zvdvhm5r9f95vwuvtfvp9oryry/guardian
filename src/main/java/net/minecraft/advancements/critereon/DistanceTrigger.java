package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class DistanceTrigger extends SimpleCriterionTrigger<DistanceTrigger.TriggerInstance> {
    final ResourceLocation id;

    public DistanceTrigger(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public DistanceTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        LocationPredicate locationPredicate = LocationPredicate.fromJson(json.get("start_position"));
        DistancePredicate distancePredicate = DistancePredicate.fromJson(json.get("distance"));
        return new DistanceTrigger.TriggerInstance(this.id, player, locationPredicate, distancePredicate);
    }

    public void trigger(ServerPlayer player, Vec3 position) {
        Vec3 vec3 = player.position();
        this.trigger(player, instance -> instance.matches(player.getLevel(), position, vec3));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate startPosition;
        private final DistancePredicate distance;

        public TriggerInstance(ResourceLocation criterion, EntityPredicate.Composite player, LocationPredicate startPosition, DistancePredicate distance) {
            super(criterion, player);
            this.startPosition = startPosition;
            this.distance = distance;
        }

        public static DistanceTrigger.TriggerInstance fallFromHeight(
            EntityPredicate.Builder player, DistancePredicate distance, LocationPredicate startPosition
        ) {
            return new DistanceTrigger.TriggerInstance(
                CriteriaTriggers.FALL_FROM_HEIGHT.id, EntityPredicate.Composite.wrap(player.build()), startPosition, distance
            );
        }

        public static DistanceTrigger.TriggerInstance rideEntityInLava(EntityPredicate.Builder player, DistancePredicate distance) {
            return new DistanceTrigger.TriggerInstance(
                CriteriaTriggers.RIDE_ENTITY_IN_LAVA_TRIGGER.id, EntityPredicate.Composite.wrap(player.build()), LocationPredicate.ANY, distance
            );
        }

        public static DistanceTrigger.TriggerInstance travelledThroughNether(DistancePredicate distance) {
            return new DistanceTrigger.TriggerInstance(CriteriaTriggers.NETHER_TRAVEL.id, EntityPredicate.Composite.ANY, LocationPredicate.ANY, distance);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("start_position", this.startPosition.serializeToJson());
            jsonObject.add("distance", this.distance.serializeToJson());
            return jsonObject;
        }

        public boolean matches(ServerLevel level, Vec3 startPosition, Vec3 currentPosition) {
            return !this.startPosition.matches(level, startPosition.x, startPosition.y, startPosition.z)
                ? false
                : this.distance.matches(startPosition.x, startPosition.y, startPosition.z, currentPosition.x, currentPosition.y, currentPosition.z);
        }
    }
}

