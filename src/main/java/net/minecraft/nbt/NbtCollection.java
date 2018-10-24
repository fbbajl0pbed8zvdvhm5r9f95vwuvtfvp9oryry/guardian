package net.minecraft.nbt;

import java.util.AbstractList;

public abstract class NbtCollection<T extends NbtElement> extends AbstractList<T> implements NbtElement {
    @Override
    public abstract int size();

    public T get(int i) {
        return this.getUnchecked(i);
    }

    public T set(int i, T nbtElement) {
        T nbtElement2 = this.get(i);
        this.setUnchecked(i, nbtElement);
        return nbtElement2;
    }

    public abstract T getUnchecked(int i);

    public abstract void setUnchecked(int i, NbtElement nbtElement);

    public abstract void addUnchecked(int i, NbtElement nbtElement);

    public abstract void removeUnchecked(int i);
}

