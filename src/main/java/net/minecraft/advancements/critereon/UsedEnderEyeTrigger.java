package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public class UsedEnderEyeTrigger extends SimpleCriterionTrigger<UsedEnderEyeTrigger.TriggerInstance> {
    public UsedEnderEyeTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        MinMaxBounds.Doubles doubles = MinMaxBounds.Doubles.fromJson(json.get("distance"));
        return new UsedEnderEyeTrigger.TriggerInstance(player, doubles);
    }

    public void trigger(ServerPlayer player, BlockPos pos) {
        double d = player.getX() - pos.getX();
        double e = player.getZ() - pos.getZ();
        double f = d * d + e * e;
        this.trigger(player, instance -> instance.matches(f));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final MinMaxBounds.Doubles level;

        public TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Doubles level) {
            super(player);
            this.level = level;
        }

        public boolean matches(double distanceSq) {
            return this.level.matchesSqr(distanceSq);
        }
    }
}

