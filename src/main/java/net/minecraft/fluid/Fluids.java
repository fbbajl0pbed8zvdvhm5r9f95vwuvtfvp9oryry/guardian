package net.minecraft.fluid;

import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.registry.Registry;

public class Fluids {
    public static final Fluid EMPTY = m_0690609("empty", new EmptyFluid());
    public static final FlowingFluid FLOWING_WATER = m_0690609("flowing_water", new WaterFluid.Flowing());
    public static final FlowingFluid WATER = m_0690609("water", new WaterFluid.Source());
    public static final FlowingFluid FLOWING_LAVA = m_0690609("flowing_lava", new LavaFluid.Flowing());
    public static final FlowingFluid LAVA = m_0690609("lava", new LavaFluid.Source());

    private static <T extends Fluid> T m_0690609(String string, T fluid) {
        return Registry.register(Registry.FLUID, string, fluid);
    }

    static {
        for (Fluid fluid : Registry.FLUID) {
            for (FluidState fluidState : fluid.stateDefinition().all()) {
                Fluid.STATE_REGISTRY.put(fluidState);
            }
        }
    }
}

