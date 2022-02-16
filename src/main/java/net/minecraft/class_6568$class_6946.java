package net.minecraft;

import net.minecraft.world.gen.chunk.ChunkNoiseSampler;

class class_6568$class_6946 implements class_6568$class_6952 {
    class_6568$class_6946(ChunkNoiseSampler var1) {
        this.field_36597 = var1;
    }

    @Override
    public class_6910 method_40538() {
        return class_6916.class_6919.INSTANCE;
    }

    @Override
    public double method_40464(class_6910.class_6912 lvt1) {
        return this.field_36597.method_40535(lvt1.blockX(), lvt1.blockZ()).alpha();
    }

    @Override
    public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
        lvt2.method_40478(ds, this);
    }

    @Override
    public double minValue() {
        return 0.0;
    }

    @Override
    public double maxValue() {
        return 1.0;
    }
}

