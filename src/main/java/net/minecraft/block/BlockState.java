package net.minecraft.block;

import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import net.minecraft.state.property.Property;

public interface BlockState {
    Collection getProperties();

    Comparable get(Property property);

    BlockState with(Property property, Comparable comparable);

    BlockState withDefaultValue(Property property);

    ImmutableMap getPropertyMap();

    Block getBlock();
}

