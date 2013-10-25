package net.minecraft.nbt;

abstract class NbtParser {
    protected String key;

    public abstract NbtElement parse();
}

