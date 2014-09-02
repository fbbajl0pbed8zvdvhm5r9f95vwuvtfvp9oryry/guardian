package net.minecraft;

import com.google.common.base.Function;
import net.minecraft.state.property.Property;

final class class_4679 implements Function {
    public String apply(Property var1) {
        return var1 == null ? "<NULL>" : var1.getName();
    }
}

