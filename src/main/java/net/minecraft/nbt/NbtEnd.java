package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public class NbtEnd extends NbtElement {
    NbtEnd() {
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
    }

    @Override
    void write(DataOutput var1) {
    }

    @Override
    public byte getType() {
        return 0;
    }

    @Override
    public String toString() {
        return "END";
    }

    @Override
    public NbtElement copy() {
        return new NbtEnd();
    }
}

