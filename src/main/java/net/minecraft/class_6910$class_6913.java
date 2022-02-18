package net.minecraft;

import net.minecraft.world.gen.noise.NoiseType;

public interface class_6910$class_6913 extends NoiseType {
    @Override
    default void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        lvt2.method_40478(ds, this);
    }

    @Override
    default NoiseType method_40469(class_6910$class_6915 function) {
        return function.apply(this);
    }
}

