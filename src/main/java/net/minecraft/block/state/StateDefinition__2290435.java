package net.minecraft.block.state;

import java.util.Comparator;
import net.minecraft.block.state.property.Property;

class StateDefinition__2290435 implements Comparator {
    StateDefinition__2290435(StateDefinition var1) {
        this.f_2209246 = var1;
    }

    public int compare(Property var1, Property var2) {
        return var1.getName().compareTo(var2.getName());
    }
}

