package net.minecraft.block.state;

import com.google.common.base.Function;
import net.minecraft.block.state.property.Property;

final class StateDefinition__6669207 implements Function {
    public String apply(Property var1) {
        return var1 == null ? "<NULL>" : var1.getName();
    }
}

