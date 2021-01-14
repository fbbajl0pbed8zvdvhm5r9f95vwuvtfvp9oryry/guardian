package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class NetherTravelTrigger extends SimpleCriterionTrigger<NetherTravelTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("nether_travel");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public NetherTravelTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        LocationPredicate locationPredicate = LocationPredicate.fromJson(json.get("entered"));
        LocationPredicate locationPredicate2 = LocationPredicate.fromJson(json.get("exited"));
        DistancePredicate distancePredicate = DistancePredicate.fromJson(json.get("distance"));
        return new NetherTravelTrigger.TriggerInstance(entityPredicate, locationPredicate, locationPredicate2, distancePredicate);
    }

    public void trigger(ServerPlayer player, Vec3 enteredNetherPosition) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(player.getLevel(), enteredNetherPosition, player.getX(), player.getY(), player.getZ()));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate entered;
        private final LocationPredicate exited;
        private final DistancePredicate distance;

        public TriggerInstance(
            EntityPredicate.Composite composite, LocationPredicate locationPredicate, LocationPredicate locationPredicate2, DistancePredicate distancePredicate
        ) {
            super(NetherTravelTrigger.ID, composite);
            this.entered = locationPredicate;
            this.exited = locationPredicate2;
            this.distance = distancePredicate;
        }

        public static NetherTravelTrigger.TriggerInstance travelledThroughNether(DistancePredicate distance) {
            return new NetherTravelTrigger.TriggerInstance(EntityPredicate.Composite.ANY, LocationPredicate.ANY, LocationPredicate.ANY, distance);
        }

        public boolean matches(ServerLevel level, Vec3 enteredNetherPosition, double x, double y, double z) {
            if (!this.entered.matches(level, enteredNetherPosition.x, enteredNetherPosition.y, enteredNetherPosition.z)) {
                return false;
            } else {
                return !this.exited.matches(level, x, y, z)
                    ? false
                    : this.distance.matches(enteredNetherPosition.x, enteredNetherPosition.y, enteredNetherPosition.z, x, y, z);
            }
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("entered", this.entered.serializeToJson());
            jsonObject.add("exited", this.exited.serializeToJson());
            jsonObject.add("distance", this.distance.serializeToJson());
            return jsonObject;
        }
    }
}

