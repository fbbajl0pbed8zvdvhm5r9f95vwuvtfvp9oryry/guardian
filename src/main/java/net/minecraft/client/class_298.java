package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class class_298 {
    final class_275 field_859;

    class_298(class_275 var1) {
        this.field_859 = var1;
    }

    public boolean method_734(Object var1) {
        return this.field_859.method_685(var1);
    }

    public Object method_735(Object var1) {
        return this.field_859.method_686(var1);
    }

    public class_298 method_733(class_298 var1) {
        return new class_298(new class_274(this, var1));
    }

    String method_732() {
        return this.field_859.method_684();
    }

    @Override
    public String toString() {
        return this.field_859.toString();
    }
}

