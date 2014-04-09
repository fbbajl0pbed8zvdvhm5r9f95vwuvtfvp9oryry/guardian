package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;

public abstract class NbtElement {
    public static final String[] TYPES = new String[]{
        "END", "BYTE", "SHORT", "INT", "LONG", "FLOAT", "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]"
    };

    abstract void write(DataOutput output);

    abstract void read(DataInput input, int depth, PositionTracker tracker);

    @Override
    public abstract String toString();

    public abstract byte getType();

    protected NbtElement() {
    }

    protected static NbtElement createFromType(byte var0) {
        switch (var0) {
            case 0:
                return new NbtEnd();
            case 1:
                return new NbtByte();
            case 2:
                return new NbtShort();
            case 3:
                return new NbtInt();
            case 4:
                return new NbtLong();
            case 5:
                return new NbtFloat();
            case 6:
                return new NbtDouble();
            case 7:
                return new NbtByteArray();
            case 8:
                return new NbtString();
            case 9:
                return new NbtList();
            case 10:
                return new NbtCompound();
            case 11:
                return new NbtIntArray();
            default:
                return null;
        }
    }

    public static String method_22352(int var0) {
        switch (var0) {
            case 0:
                return "TAG_End";
            case 1:
                return "TAG_Byte";
            case 2:
                return "TAG_Short";
            case 3:
                return "TAG_Int";
            case 4:
                return "TAG_Long";
            case 5:
                return "TAG_Float";
            case 6:
                return "TAG_Double";
            case 7:
                return "TAG_Byte_Array";
            case 8:
                return "TAG_String";
            case 9:
                return "TAG_List";
            case 10:
                return "TAG_Compound";
            case 11:
                return "TAG_Int_Array";
            case 99:
                return "Any Numeric Tag";
            default:
                return "UNKNOWN";
        }
    }

    public abstract NbtElement copy();

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof NbtElement)) {
            return false;
        }

        NbtElement var2 = (NbtElement)var1;
        return this.getType() == var2.getType();
    }

    @Override
    public int hashCode() {
        return this.getType();
    }

    protected String asString() {
        return this.toString();
    }
}

