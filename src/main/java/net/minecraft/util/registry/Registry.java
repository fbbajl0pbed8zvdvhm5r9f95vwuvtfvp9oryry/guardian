package net.minecraft.util.registry;

public interface Registry extends Iterable {
    Object get(Object object);

    void put(Object object, Object object2);
}

