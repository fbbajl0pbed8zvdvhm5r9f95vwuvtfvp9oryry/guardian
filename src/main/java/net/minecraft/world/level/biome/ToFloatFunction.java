package net.minecraft.world.level.biome;

public interface ToFloatFunction<C> {
    float apply(C var1);

    default ToFloatFunction<C> combine(ToFloatFunction<C> toFloatFunction, Spline.FloatAdder floatAdder) {
        return (object) -> {
            return floatAdder.combine(this.apply(object), toFloatFunction.apply(object));
        };
    }
}

