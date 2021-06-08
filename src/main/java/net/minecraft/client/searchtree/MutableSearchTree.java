package net.minecraft.client.searchtree;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface MutableSearchTree<T> extends SearchTree<T> {
    void add(T object);

    void clear();

    /**
     * Recalculates the contents of this search tree, reapplying {@link #nameFunc} and {@link #idFunc}. Should be called whenever resources are reloaded (e.g. language changes).
     */
    void refresh();
}

