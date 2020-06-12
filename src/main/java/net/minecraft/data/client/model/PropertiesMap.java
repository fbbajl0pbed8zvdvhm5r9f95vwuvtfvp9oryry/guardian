package net.minecraft.data.client.model;

import com.google.common.collect.ImmutableList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.class_2769$class_4933;

/**
 * Represents a set of property to value pairs, used as conditions for model
 * application.
 * 
 * <p>This object is immutable.
 */
public final class PropertiesMap {
    private static final PropertiesMap EMPTY = new PropertiesMap(ImmutableList.of());
    private static final Comparator<class_2769$class_4933<?>> COMPARATOR = Comparator.comparing(lvt0 -> lvt0.method_25815().getName());
    private final List<class_2769$class_4933<?>> propertyValues;

    public PropertiesMap method_25819(class_2769$class_4933<?> lvt1) {
        return new PropertiesMap(ImmutableList.<class_2769$class_4933<?>>builder().addAll(this.propertyValues).add(lvt1).build());
    }

    public PropertiesMap with(PropertiesMap propertiesMap) {
        return new PropertiesMap(ImmutableList.<class_2769$class_4933<?>>builder().addAll(this.propertyValues).addAll(propertiesMap.propertyValues).build());
    }

    private PropertiesMap(List<class_2769$class_4933<?>> list) {
        this.propertyValues = list;
    }

    public static PropertiesMap empty() {
        return EMPTY;
    }

    public static PropertiesMap method_25821(class_2769$class_4933<?>... lvt0) {
        return new PropertiesMap(ImmutableList.copyOf(lvt0));
    }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof PropertiesMap && this.propertyValues.equals(((PropertiesMap)object).propertyValues);
    }

    @Override
    public int hashCode() {
        return this.propertyValues.hashCode();
    }

    public String asString() {
        return this.propertyValues.stream().sorted(COMPARATOR).map(class_2769$class_4933::toString).collect(Collectors.joining(","));
    }

    @Override
    public String toString() {
        return this.asString();
    }
}

