package net.minecraft.block.state;

import java.util.Collection;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.property.Property;

public interface BlockState {
    Collection properties();

    Comparable get(Property property);

    BlockState set(Property property, Comparable comparable);

    BlockState next(Property property);

    Map values();

    Block getBlock();
}

