package net.minecraft.state.property;

import java.util.Collection;

public interface Property {
    String getName();

    Collection getValues();

    Class getType();

    String name(Comparable value);
}

