package net.minecraft.predicate.item;

import net.minecraft.component.ComponentType;
import net.minecraft.component.ComponentsAccess;

public interface ComponentSubPredicate<T> extends ItemSubPredicate {
    @Override
    default boolean test(ComponentsAccess components) {
        T object = components.get(this.getComponentType());
        return object != null && this.test(object);
    }

    ComponentType<T> getComponentType();

    boolean test(T component);
}

