package net.minecraft.nbt;

import java.util.AbstractList;

public abstract class NbtCollection<T extends NbtElement> extends AbstractList<T> implements NbtElement {
    public abstract T set(int i, T nbtElement);

    public abstract void add(int i, T nbtElement);

    public abstract T remove(int i);

    public abstract boolean setUnchecked(int i, NbtElement nbtElement);

    public abstract boolean addUnchecked(int i, NbtElement nbtElement);
}

