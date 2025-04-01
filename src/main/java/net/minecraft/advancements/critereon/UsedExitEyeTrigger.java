package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public class UsedExitEyeTrigger extends SimpleCriterionTrigger<UsedExitEyeTrigger.TriggerInstance> {
    @Override
    public Codec<UsedExitEyeTrigger.TriggerInstance> codec() {
        return UsedExitEyeTrigger.TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer serverPlayer, BlockPos blockPos) {
        double d = serverPlayer.getX() - blockPos.getX();
        double e = serverPlayer.getZ() - blockPos.getZ();
        double f = d * d + e * e;
        this.trigger(serverPlayer, triggerInstance -> triggerInstance.matches(f));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, MinMaxBounds.Doubles distance) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<UsedExitEyeTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(UsedExitEyeTrigger.TriggerInstance::player),
                    MinMaxBounds.Doubles.CODEC.optionalFieldOf("distance", MinMaxBounds.Doubles.ANY).forGetter(UsedExitEyeTrigger.TriggerInstance::distance)
                )
                .apply(instance, UsedExitEyeTrigger.TriggerInstance::new)
        );

        public boolean matches(double d) {
            return this.distance.matchesSqr(d);
        }
    }
}

