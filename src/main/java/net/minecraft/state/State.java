package net.minecraft.state;

import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import net.minecraft.state.property.Property;

public interface State<C> {
    Collection<Property<?>> properties();

    <T extends Comparable<T>> boolean has(Property<T> property);

    <T extends Comparable<T>> T get(Property<T> property);

    <T extends Comparable<T>, V extends T> C set(Property<T> property, V comparable);

    <T extends Comparable<T>> C next(Property<T> property);

    ImmutableMap<Property<?>, Comparable<?>> values();
}

