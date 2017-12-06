package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtEnd extends NbtElement {
    NbtEnd() {
    }

    @Override
    void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(64L);
    }

    @Override
    void write(DataOutput dataOutput) throws IOException {
    }

    @Override
    public byte getType() {
        return 0;
    }

    @Override
    public String toString() {
        return "END";
    }

    public NbtEnd copy() {
        return new NbtEnd();
    }

    @Override
    public Text getDisplayText(String string, int i) {
        return new LiteralText("");
    }
}

