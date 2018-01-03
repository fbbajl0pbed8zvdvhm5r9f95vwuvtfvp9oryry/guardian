package net.minecraft.block.state.property;

import java.util.Collection;
import java.util.Optional;

public interface Property<T extends Comparable<T>> {
    String getName();

    Collection<T> values();

    Class<T> getType();

    Optional<T> getValue(String string);

    String getName(T comparable);
}

