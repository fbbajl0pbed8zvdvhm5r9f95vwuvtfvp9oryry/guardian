package net.minecraft.world.attribute;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public interface LerpFunction<T> {
    static LerpFunction<Float> ofFloat() {
        return Mth::lerp;
    }

    static <T> LerpFunction<T> ofStep(float f) {
        return (g, object, object2) -> g >= f ? object2 : object;
    }

    static LerpFunction<Integer> ofColor() {
        return ARGB::srgbLerp;
    }

    T apply(float f, T object, T object2);
}

