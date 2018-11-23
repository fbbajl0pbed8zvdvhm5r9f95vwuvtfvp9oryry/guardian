package net.minecraft.world;

import java.util.function.Predicate;
import net.minecraft.fluid.state.FluidState;

public enum RayTraceFluidContext {
    NEVER(fluidState -> false),
    SOURCE_ONLY(FluidState::isSource),
    ALWAYS(fluidState -> !fluidState.isEmpty());

    public final Predicate<FluidState> predicate;

    RayTraceFluidContext(Predicate<FluidState> predicate) {
        this.predicate = predicate;
    }
}

