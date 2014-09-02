package net.minecraft;

import com.google.common.base.Predicate;

final class class_4631 implements Predicate {
    class_4631(class_2186 var1) {
        this.field_9437 = var1;
    }

    public boolean apply(class_2185 var1) {
        return var1.method_8783() == this.field_9437;
    }
}

