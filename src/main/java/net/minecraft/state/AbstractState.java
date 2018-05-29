package net.minecraft.state;

import com.google.common.collect.ArrayTable;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.state.property.Property;

public abstract class AbstractState<O, S> implements State<S> {
    private static final Function<Entry<Property<?>, Comparable<?>>, String> ENTRY_TO_STRING = new Function<Entry<Property<?>, Comparable<?>>, String>() {
        public String apply(@Nullable Entry<Property<?>, Comparable<?>> entry) {
            if (entry == null) {
                return "<NULL>";
            }

            Property<?> property = entry.getKey();
            return property.getName() + "=" + this.nameValue(property, entry.getValue());
        }

        private <T extends Comparable<T>> String nameValue(Property<T> property, Comparable<?> comparable) {
            return property.getName((T)comparable);
        }
    };
    protected final O owner;
    private final ImmutableMap<Property<?>, Comparable<?>> values;
    private final int hashCode;
    private Table<Property<?>, Comparable<?>, S> neighbors;

    protected AbstractState(O object, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
        this.owner = object;
        this.values = immutableMap;
        this.hashCode = immutableMap.hashCode();
    }

    @Override
    public <T extends Comparable<T>> S next(Property<T> property) {
        return this.set(property, findNext(property.values(), this.get(property)));
    }

    protected static <T> T findNext(Collection<T> collection, T object) {
        Iterator<T> iterator = collection.iterator();

        while (iterator.hasNext()) {
            if (iterator.next().equals(object)) {
                if (iterator.hasNext()) {
                    return iterator.next();
                }

                return collection.iterator().next();
            }
        }

        return iterator.next();
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.owner);
        if (!this.values().isEmpty()) {
            stringBuilder.append('[');
            stringBuilder.append(this.values().entrySet().stream().map(ENTRY_TO_STRING).collect(Collectors.joining(",")));
            stringBuilder.append(']');
        }

        return stringBuilder.toString();
    }

    @Override
    public Collection<Property<?>> properties() {
        return Collections.unmodifiableCollection(this.values.keySet());
    }

    @Override
    public <T extends Comparable<T>> boolean has(Property<T> property) {
        return this.values.containsKey(property);
    }

    @Override
    public <T extends Comparable<T>> T get(Property<T> property) {
        Comparable<?> comparable = this.values.get(property);
        if (comparable == null) {
            throw new IllegalArgumentException("Cannot get property " + property + " as it does not exist in " + this.owner);
        } else {
            return property.getType().cast(comparable);
        }
    }

    @Override
    public <T extends Comparable<T>, V extends T> S set(Property<T> property, V comparable) {
        Comparable<?> comparable2 = this.values.get(property);
        if (comparable2 == null) {
            throw new IllegalArgumentException("Cannot set property " + property + " as it does not exist in " + this.owner);
        } else if (comparable2 == comparable) {
            return (S)this;
        } else {
            S object = this.neighbors.get(property, comparable);
            if (object == null) {
                throw new IllegalArgumentException(
                    "Cannot set property " + property + " to " + comparable + " on " + this.owner + ", it is not an allowed value"
                );
            } else {
                return object;
            }
        }
    }

    public void findNeighbors(Map<Map<Property<?>, Comparable<?>>, S> map) {
        if (this.neighbors != null) {
            throw new IllegalStateException();
        }

        Table<Property<?>, Comparable<?>, S> table = HashBasedTable.create();

        for (Entry<Property<?>, Comparable<?>> entry : this.values.entrySet()) {
            Property<?> property = entry.getKey();

            for (Comparable<?> comparable : property.values()) {
                if (comparable != entry.getValue()) {
                    table.put(property, comparable, map.get(this.getNeighborValues(property, comparable)));
                }
            }
        }

        this.neighbors = table.isEmpty() ? table : ArrayTable.create(table);
    }

    private Map<Property<?>, Comparable<?>> getNeighborValues(Property<?> property, Comparable<?> comparable) {
        Map<Property<?>, Comparable<?>> map = Maps.newHashMap(this.values);
        map.put(property, comparable);
        return map;
    }

    @Override
    public ImmutableMap<Property<?>, Comparable<?>> values() {
        return this.values;
    }

    @Override
    public boolean equals(Object object) {
        return this == object;
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }
}

