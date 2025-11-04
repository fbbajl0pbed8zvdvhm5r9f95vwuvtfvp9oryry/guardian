package net.minecraft.world.attribute.timeline;

import java.util.Optional;
import java.util.function.LongSupplier;
import net.minecraft.util.math.Interpolator;
import net.minecraft.world.attribute.EnvironmentAttributeModification;
import net.minecraft.world.attribute.EnvironmentAttributeModifier;
import org.jspecify.annotations.Nullable;

public class TrackAttributeModification<Value, Argument> implements EnvironmentAttributeModification.TimeBased<Value> {
    private final EnvironmentAttributeModifier<Value, Argument> modifiers;
    private final TrackEvaluator<Argument> evaluator;
    private final LongSupplier timeSupplier;
    private int lastComputedTime;
    private @Nullable Argument lastComputedValue;

    public TrackAttributeModification(
        Optional<Integer> period,
        EnvironmentAttributeModifier<Value, Argument> modifiers,
        Track<Argument> track,
        Interpolator<Argument> interpolator,
        LongSupplier timeSupplier
    ) {
        this.modifiers = modifiers;
        this.timeSupplier = timeSupplier;
        this.evaluator = track.createEvaluator(period, interpolator);
    }

    @Override
    public Value applyTimeBased(Value value, int time) {
        if (this.lastComputedValue == null || time != this.lastComputedTime) {
            this.lastComputedTime = time;
            this.lastComputedValue = this.evaluator.get(this.timeSupplier.getAsLong());
        }

        return this.modifiers.apply(value, this.lastComputedValue);
    }
}

