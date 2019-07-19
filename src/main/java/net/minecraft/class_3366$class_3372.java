package net.minecraft;

import java.util.Random;
import net.minecraft.structure.OceanMonumentGenerator;
import net.minecraft.util.math.Direction;

class class_3366$class_3372 implements class_3366$class_3375 {
    private class_3366$class_3372() {
    }

    @Override
    public boolean method_14769(class_3366$class_3388 lvt1) {
        return true;
    }

    @Override
    public OceanMonumentGenerator.class_3384 method_14768(Direction direction, class_3366$class_3388 lvt2, Random random) {
        class_3366$class_3388.method_14777(lvt2, true);
        return new OceanMonumentGenerator.SimpleRoom(direction, lvt2, random);
    }
}

