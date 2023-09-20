package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class LevitationTrigger extends SimpleCriterionTrigger<LevitationTrigger.TriggerInstance> {
    public LevitationTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Optional<DistancePredicate> optional = DistancePredicate.fromJson(json.get("distance"));
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("duration"));
        return new LevitationTrigger.TriggerInstance(player, optional, ints);
    }

    public void trigger(ServerPlayer player, Vec3 startPos, int duration) {
        this.trigger(player, instance -> instance.matches(player, startPos, duration));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<DistancePredicate> distance;
        private final MinMaxBounds.Ints duration;

        public TriggerInstance(Optional<ContextAwarePredicate> player, Optional<DistancePredicate> distance, MinMaxBounds.Ints duration) {
            super(player);
            this.distance = distance;
            this.duration = duration;
        }

        public static Criterion<LevitationTrigger.TriggerInstance> levitated(DistancePredicate distance) {
            return CriteriaTriggers.LEVITATION
                .createCriterion(new LevitationTrigger.TriggerInstance(Optional.empty(), Optional.of(distance), MinMaxBounds.Ints.ANY));
        }

        public boolean matches(ServerPlayer player, Vec3 startPos, int duration) {
            return this.distance.isPresent() && !this.distance.get().matches(startPos.x, startPos.y, startPos.z, player.getX(), player.getY(), player.getZ())
                ? false
                : this.duration.matches(duration);
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            this.distance.ifPresent(distancePredicate -> jsonObject.add("distance", distancePredicate.serializeToJson()));
            jsonObject.add("duration", this.duration.serializeToJson());
            return jsonObject;
        }
    }
}

