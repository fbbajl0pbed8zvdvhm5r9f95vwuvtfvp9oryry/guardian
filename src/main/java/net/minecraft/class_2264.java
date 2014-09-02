package net.minecraft;

import java.util.Random;
import net.minecraft.util.math.Direction;

class class_2264 implements class_2270 {
    private class_2264() {
    }

    @Override
    public boolean method_9251(class_2283 var1) {
        return var1.field_10213[Direction.UP.getId()] && !var1.field_10212[Direction.UP.getId()].field_10214;
    }

    @Override
    public class_2279 method_9252(Direction var1, class_2283 var2, Random var3) {
        class_2283 var4 = var2;
        var4.field_10214 = true;
        var4.field_10212[Direction.UP.getId()].field_10214 = true;
        return new class_2274(var1, var4, var3);
    }
}

