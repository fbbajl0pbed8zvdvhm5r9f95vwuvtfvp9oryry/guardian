package net.minecraft.nbt;

public interface NbtCollection<T extends NbtElement> {
    int size();

    T get(int i);

    void set(int i, NbtElement nbtElement);

    void remove(int i);
}

