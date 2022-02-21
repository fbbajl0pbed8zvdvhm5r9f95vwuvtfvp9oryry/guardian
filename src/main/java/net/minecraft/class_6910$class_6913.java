package net.minecraft;

import net.minecraft.world.gen.densityfunction.DensityFunction;

public interface class_6910$class_6913 extends DensityFunction {
    @Override
    default void method_40470(double[] ds, class_6910$class_6911 lvt2) {
        lvt2.method_40478(ds, this);
    }

    @Override
    default DensityFunction method_40469(DensityFunction.DensityFunctionVisitor densityFunctionVisitor) {
        return densityFunctionVisitor.apply(this);
    }
}

