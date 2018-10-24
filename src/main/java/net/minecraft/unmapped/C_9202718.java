package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.search.SearchTree;

@Environment(EnvType.CLIENT)
public interface C_9202718<T> extends SearchTree<T> {
    void add(T object);

    void clear();

    void reload();
}

