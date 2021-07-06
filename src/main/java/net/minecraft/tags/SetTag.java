package net.minecraft.tags;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Set;

public class SetTag<T> implements Tag<T> {
    private final ImmutableList<T> valuesList;
    private final Set<T> values;
    @VisibleForTesting
    protected final Class<?> closestCommonSuperType;

    protected SetTag(Set<T> values, Class<?> closestCommonSuperType) {
        this.closestCommonSuperType = closestCommonSuperType;
        this.values = values;
        this.valuesList = ImmutableList.copyOf(values);
    }

    public static <T> SetTag<T> empty() {
        return new SetTag<>(ImmutableSet.of(), Void.class);
    }

    public static <T> SetTag<T> create(Set<T> values) {
        return new SetTag<>(values, findCommonSuperClass(values));
    }

    @Override
    public boolean contains(T element) {
        return this.closestCommonSuperType.isInstance(element) && this.values.contains(element);
    }

    @Override
    public List<T> getValues() {
        return this.valuesList;
    }

    private static <T> Class<?> findCommonSuperClass(Set<T> values) {
        if (values.isEmpty()) {
            return Void.class;
        }

        Class<?> class_ = null;

        for (T object : values) {
            if (class_ == null) {
                class_ = object.getClass();
            } else {
                class_ = findClosestAncestor(class_, object.getClass());
            }
        }

        return class_;
    }

    private static Class<?> findClosestAncestor(Class<?> input, Class<?> other) {
        while (!input.isAssignableFrom(other)) {
            input = input.getSuperclass();
        }

        return input;
    }
}

