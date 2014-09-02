package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.structure.StructureFeature;

class class_4696 implements Callable {
    class_4696(StructureFeature var1, int var2, int var3) {
        this.field_4966 = var1;
        this.field_4964 = var2;
        this.field_4965 = var3;
    }

    public String call() {
        return this.field_4966.shouldStartAt(this.field_4964, this.field_4965) ? "True" : "False";
    }
}

