package net.minecraft.util.math;

public interface Interpolator<T> {
    static Interpolator<Float> ofFloat() {
        return MathHelper::lerp;
    }

    static <T> Interpolator<T> threshold(float threshold) {
        return (t, a, b) -> t >= threshold ? b : a;
    }

    static Interpolator<Integer> ofColor() {
        return ColorHelper::lerp;
    }

    T apply(float t, T a, T b);
}

