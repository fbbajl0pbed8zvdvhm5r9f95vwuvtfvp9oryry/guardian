package net.minecraft.world;

import net.minecraft.fluid.state.FluidState;

public enum RayTraceFluidContext {
    NEVER(fluidState -> false),
    SOURCE_ONLY(FluidState::isSource),
    ALWAYS(fluidState -> !fluidState.isEmpty());

    public final java.util.function.Predicate<FluidState> predicate;

    RayTraceFluidContext(java.util.function.Predicate<FluidState> predicate) {
        this.predicate = predicate;
    }
}

