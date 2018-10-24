package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.world.gen.Configuration;

public class LiquidFallConfiguration implements Configuration {
    public final FluidState liquid;

    public LiquidFallConfiguration(FluidState fluidState) {
        this.liquid = fluidState;
    }

    public static <T> LiquidFallConfiguration m_29179169(Dynamic<T> dynamic) {
        FluidState fluidState = dynamic.get("state").map(FluidState::m_81908934).orElse(Fluids.EMPTY.defaultState());
        return new LiquidFallConfiguration(fluidState);
    }
}

