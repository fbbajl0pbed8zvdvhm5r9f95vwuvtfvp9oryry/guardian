package net.minecraft.nbt;

public abstract class NbtElement__Number extends NbtElement {
    protected NbtElement__Number() {
    }

    public abstract long getLong();

    public abstract int getInt();

    public abstract short getShort();

    public abstract byte getByte();

    public abstract double getDouble();

    public abstract float getFloat();
}

