package net.minecraft.util.registry;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Registry extends Iterable {
    @Environment(EnvType.CLIENT)
    Object get(Object object);

    @Environment(EnvType.CLIENT)
    void put(Object object, Object object2);
}

