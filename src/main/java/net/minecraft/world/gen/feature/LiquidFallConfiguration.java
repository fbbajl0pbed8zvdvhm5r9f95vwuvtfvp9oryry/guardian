package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.world.gen.Configuration;

public class LiquidFallConfiguration implements Configuration {
    public final FluidState liquid;

    public LiquidFallConfiguration(FluidState fluidState) {
        this.liquid = fluidState;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("state"), FluidState.m_7590702(dynamicOps, this.liquid).getValue()))
        );
    }

    public static <T> LiquidFallConfiguration m_7677759(Dynamic<T> dynamic) {
        FluidState fluidState = dynamic.get("state").map(FluidState::m_5067797).orElse(Fluids.EMPTY.defaultState());
        return new LiquidFallConfiguration(fluidState);
    }
}

