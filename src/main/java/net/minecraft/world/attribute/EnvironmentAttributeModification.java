package net.minecraft.world.attribute;

import net.minecraft.util.math.Vec3d;
import org.jspecify.annotations.Nullable;

public sealed interface EnvironmentAttributeModification<Value>
    permits EnvironmentAttributeModification.Constant,
    EnvironmentAttributeModification.TimeBased,
    EnvironmentAttributeModification.Positional {
    @FunctionalInterface
    non-sealed interface Constant<Value> extends EnvironmentAttributeModification<Value> {
        Value applyConstant(Value value);
    }

    @FunctionalInterface
    non-sealed interface Positional<Value> extends EnvironmentAttributeModification<Value> {
        Value applyPositional(Value value, Vec3d pos, @Nullable WeightedAttributeList weightedAttributeList);
    }

    @FunctionalInterface
    non-sealed interface TimeBased<Value> extends EnvironmentAttributeModification<Value> {
        Value applyTimeBased(Value value, int time);
    }
}

