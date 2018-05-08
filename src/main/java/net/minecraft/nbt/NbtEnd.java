package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public class NbtEnd implements NbtElement {
    @Override
    public void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException {
        nbtReadLimiter.read(64L);
    }

    @Override
    public void write(DataOutput dataOutput) throws IOException {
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

    @Override
    public boolean equals(Object object) {
        return object instanceof NbtElement && this.getType() == ((NbtElement)object).getType();
    }

    @Override
    public int hashCode() {
        return this.getType();
    }
}

