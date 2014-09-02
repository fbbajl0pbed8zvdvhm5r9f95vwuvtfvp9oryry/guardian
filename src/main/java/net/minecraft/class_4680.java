package net.minecraft;

import java.util.Comparator;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Property;

class class_4680 implements Comparator {
    class_4680(StateManager var1) {
        this.field_9890 = var1;
    }

    public int compare(Property var1, Property var2) {
        return var1.getName().compareTo(var2.getName());
    }
}

