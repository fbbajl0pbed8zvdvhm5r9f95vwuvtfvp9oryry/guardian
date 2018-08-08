package net.minecraft.fluid;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.Bootstrap;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class Fluids {
    private static final Set<Fluid> ALL;
    public static final Fluid EMPTY;
    public static final FlowingFluid FLOWING_WATER;
    public static final FlowingFluid WATER;
    public static final FlowingFluid FLOWING_LAVA;
    public static final FlowingFluid LAVA;

    private static Fluid getOrThrow(String string) {
        Fluid fluid = Registry.FLUID.getOrDefault(new Identifier(string));
        if (!ALL.add(fluid)) {
            throw new IllegalStateException("Invalid Fluid requested: " + string);
        } else {
            return fluid;
        }
    }

    static {
        if (!Bootstrap.isInitialized()) {
            throw new RuntimeException("Accessed Fluids before Bootstrap!");
        }

        ALL = Sets.newHashSet((Fluid)null);
        EMPTY = getOrThrow("empty");
        FLOWING_WATER = (FlowingFluid)getOrThrow("flowing_water");
        WATER = (FlowingFluid)getOrThrow("water");
        FLOWING_LAVA = (FlowingFluid)getOrThrow("flowing_lava");
        LAVA = (FlowingFluid)getOrThrow("lava");
        ALL.clear();
    }
}

