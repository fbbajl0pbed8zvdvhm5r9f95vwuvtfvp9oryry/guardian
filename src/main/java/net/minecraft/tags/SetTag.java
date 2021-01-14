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

    protected SetTag(Set<T> set, Class<?> class_) {
        this.closestCommonSuperType = class_;
        this.values = set;
        this.valuesList = ImmutableList.copyOf(set);
    }

    public static <T> SetTag<T> empty() {
        return new SetTag<>(ImmutableSet.of(), Void.class);
    }

    public static <T> SetTag<T> create(Set<T> contents) {
        return new SetTag<>(contents, findCommonSuperClass(contents));
    }

    @Override
    public boolean contains(T element) {
        return this.closestCommonSuperType.isInstance(element) && this.values.contains(element);
    }

    @Override
    public List<T> getValues() {
        return this.valuesList;
    }

    private static <T> Class<?> findCommonSuperClass(Set<T> contents) {
        if (contents.isEmpty()) {
            return Void.class;
        }

        Class<?> class_ = null;

        for (T object : contents) {
            if (class_ == null) {
                class_ = object.getClass();
            } else {
                class_ = findClosestAncestor(class_, object.getClass());
            }
        }

        return class_;
    }

    private static Class<?> findClosestAncestor(Class<?> input, Class<?> comparison) {
        while (!input.isAssignableFrom(comparison)) {
            input = input.getSuperclass();
        }

        return input;
    }
}

