package net.minecraft;

import java.util.Random;
import net.minecraft.structure.OceanMonumentGenerator;
import net.minecraft.util.math.Direction;

class class_3366$class_3371 implements class_3366$class_3375 {
    private class_3366$class_3371() {
    }

    @Override
    public boolean method_14769(class_3366$class_3388 lvt1) {
        return class_3366$class_3388.method_14779(lvt1)[Direction.NORTH.getId()]
            && !class_3366$class_3388.method_14778(class_3366$class_3388.method_14782(lvt1)[Direction.NORTH.getId()]);
    }

    @Override
    public OceanMonumentGenerator.class_3384 method_14768(Direction direction, class_3366$class_3388 lvt2, Random random) {
        class_3366$class_3388 lvt4 = lvt2;
        if (!class_3366$class_3388.method_14779(lvt2)[Direction.NORTH.getId()]
            || class_3366$class_3388.method_14778(class_3366$class_3388.method_14782(lvt2)[Direction.NORTH.getId()])) {
            lvt4 = class_3366$class_3388.method_14782(lvt2)[Direction.SOUTH.getId()];
        }

        class_3366$class_3388.method_14777(lvt4, true);
        class_3366$class_3388.method_14777(class_3366$class_3388.method_14782(lvt4)[Direction.NORTH.getId()], true);
        return new OceanMonumentGenerator.DoubleZRoom(direction, lvt4);
    }
}

