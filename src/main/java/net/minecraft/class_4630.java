package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.block.FlowerBlock;

class class_4630 implements Predicate {
    class_4630(FlowerBlock var1) {
        this.field_9420 = var1;
    }

    public boolean apply(class_2185 var1) {
        return var1.method_8783() == this.field_9420.method_8780();
    }
}

