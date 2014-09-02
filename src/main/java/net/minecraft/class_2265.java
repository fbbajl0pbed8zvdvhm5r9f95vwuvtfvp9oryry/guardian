package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.Direction;

class class_2265 implements class_2270 {
    private class_2265() {
    }

    @Override
    public boolean method_9251(class_2283 var1) {
        if (var1.field_10213[Direction.NORTH.getId()]
            && !var1.field_10212[Direction.NORTH.getId()].field_10214
            && var1.field_10213[Direction.UP.getId()]
            && !var1.field_10212[Direction.UP.getId()].field_10214) {
            class_2283 var2 = var1.field_10212[Direction.NORTH.getId()];
            return var2.field_10213[Direction.UP.getId()] && !var2.field_10212[Direction.UP.getId()].field_10214;
        } else {
            return false;
        }
    }

    @Override
    public class_2279 method_9252(Direction var1, class_2283 var2, Random var3) {
        var2.field_10214 = true;
        var2.field_10212[Direction.NORTH.getId()].field_10214 = true;
        var2.field_10212[Direction.UP.getId()].field_10214 = true;
        var2.field_10212[Direction.NORTH.getId()].field_10212[Direction.UP.getId()].field_10214 = true;
        return new class_2275(var1, var2, var3);
    }
}

