package net.minecraft.block.state.property;

import com.google.common.base.Optional;
import java.util.Collection;

public interface Property<T extends Comparable<T>> {
    String getName();

    Collection<T> values();

    Class<T> getType();

    Optional<T> getValue(String string);

    String getName(T comparable);
}

