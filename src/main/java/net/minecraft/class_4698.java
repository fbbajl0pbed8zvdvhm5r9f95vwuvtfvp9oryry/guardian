package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.structure.StructureFeature;

class class_4698 implements Callable {
    class_4698(StructureFeature var1) {
        this.field_4970 = var1;
    }

    public String call() {
        return this.field_4970.getClass().getCanonicalName();
    }
}

