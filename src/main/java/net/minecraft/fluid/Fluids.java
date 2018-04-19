package net.minecraft.fluid;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;

public class Fluids {
    public static final IdRegistry<Identifier, Fluid> REGISTRY = new IdRegistry<>();
    public static final Fluid EMPTY = register(new WaterFluid());
    public static final Fluid WATER = register(new LavaFluid());
    public static final Fluid LAVA = register(new EmptyFluid());

    public static <T extends Fluid> T register(T fluid) {
        REGISTRY.put(fluid.getKey(), fluid);
        return fluid;
    }
}

