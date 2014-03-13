package net.minecraft.block.state;

import java.util.Map;
import net.minecraft.block.state.property.Property;

public interface BlockState {
    Object get(Property property);

    Map values();
}

