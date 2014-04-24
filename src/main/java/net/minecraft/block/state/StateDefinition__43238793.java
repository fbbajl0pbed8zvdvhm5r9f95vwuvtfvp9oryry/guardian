package net.minecraft.block.state;

import java.util.Comparator;
import net.minecraft.block.state.property.Property;

class StateDefinition__43238793 implements Comparator {
    StateDefinition__43238793(StateDefinition var1) {
        this.f_86722202 = var1;
    }

    public int compare(Property var1, Property var2) {
        return var1.getName().compareTo(var2.getName());
    }
}

