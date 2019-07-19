package net.minecraft;

import java.util.Random;
import net.minecraft.structure.OceanMonumentGenerator;
import net.minecraft.util.math.Direction;

class class_3366$class_3370 implements class_3366$class_3375 {
    private class_3366$class_3370() {
    }

    @Override
    public boolean method_14769(class_3366$class_3388 lvt1) {
        if (class_3366$class_3388.method_14779(lvt1)[Direction.NORTH.getId()]
            && !class_3366$class_3388.method_14778(class_3366$class_3388.method_14782(lvt1)[Direction.NORTH.getId()])
            && class_3366$class_3388.method_14779(lvt1)[Direction.UP.getId()]
            && !class_3366$class_3388.method_14778(class_3366$class_3388.method_14782(lvt1)[Direction.UP.getId()])) {
            class_3366$class_3388 lvt2 = class_3366$class_3388.method_14782(lvt1)[Direction.NORTH.getId()];
            return class_3366$class_3388.method_14779(lvt2)[Direction.UP.getId()]
                && !class_3366$class_3388.method_14778(class_3366$class_3388.method_14782(lvt2)[Direction.UP.getId()]);
        } else {
            return false;
        }
    }

    @Override
    public OceanMonumentGenerator.class_3384 method_14768(Direction direction, class_3366$class_3388 lvt2, Random random) {
        class_3366$class_3388.method_14777(lvt2, true);
        class_3366$class_3388.method_14777(class_3366$class_3388.method_14782(lvt2)[Direction.NORTH.getId()], true);
        class_3366$class_3388.method_14777(class_3366$class_3388.method_14782(lvt2)[Direction.UP.getId()], true);
        class_3366$class_3388.method_14777(
            class_3366$class_3388.method_14782(class_3366$class_3388.method_14782(lvt2)[Direction.NORTH.getId()])[Direction.UP.getId()], true
        );
        return new OceanMonumentGenerator.DoubleYZRoom(direction, lvt2);
    }
}

