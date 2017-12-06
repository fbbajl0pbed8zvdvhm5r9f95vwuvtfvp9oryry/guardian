package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;

public abstract class NbtElement {
    public static final String[] TYPE_NAMES = new String[]{
        "END", "BYTE", "SHORT", "INT", "LONG", "FLOAT", "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]", "LONG[]"
    };
    protected static final Formatting SYNTAX_HIGHLIGHT_KEY = Formatting.AQUA;
    protected static final Formatting SYNTAX_HIGHLIGHT_STRING = Formatting.GREEN;
    protected static final Formatting SYNTAX_HIGHLIGHT_NUMBER = Formatting.GOLD;
    protected static final Formatting SYNTAX_HIGHLIGHT_NUMBER_TYPE = Formatting.RED;

    abstract void write(DataOutput dataOutput) throws IOException;

    abstract void read(DataInput dataInput, int i, NbtReadLimiter nbtReadLimiter) throws IOException;

    @Override
    public abstract String toString();

    public abstract byte getType();

    protected NbtElement() {
    }

    public static NbtElement create(byte b) {
        switch (b) {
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
            case 12:
                return new NbtLongArray();
            default:
                return null;
        }
    }

    public static String getName(int i) {
        switch (i) {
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
            case 12:
                return "TAG_Long_Array";
            case 99:
                return "Any Numeric Tag";
            default:
                return "UNKNOWN";
        }
    }

    public abstract NbtElement copy();

    public boolean isEmpty() {
        return false;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof NbtElement && this.getType() == ((NbtElement)object).getType();
    }

    @Override
    public int hashCode() {
        return this.getType();
    }

    protected String asString() {
        return this.toString();
    }

    public Text getDisplayText() {
        return this.getDisplayText("", 0);
    }

    public abstract Text getDisplayText(String string, int i);
}

