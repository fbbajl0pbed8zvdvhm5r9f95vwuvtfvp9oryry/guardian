package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.Direction;

class class_2268 implements class_2270 {
    private class_2268() {
    }

    @Override
    public boolean method_9251(class_2283 var1) {
        return !var1.field_10213[Direction.WEST.getId()]
            && !var1.field_10213[Direction.EAST.getId()]
            && !var1.field_10213[Direction.NORTH.getId()]
            && !var1.field_10213[Direction.SOUTH.getId()]
            && !var1.field_10213[Direction.UP.getId()];
    }

    @Override
    public class_2279 method_9252(Direction var1, class_2283 var2, Random var3) {
        var2.field_10214 = true;
        return new class_2281(var1, var2, var3);
    }
}

