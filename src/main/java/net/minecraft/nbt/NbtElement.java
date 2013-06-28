package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

public abstract class NbtElement {
    public static final String[] TYPES = new String[]{
        "END", "BYTE", "SHORT", "INT", "LONG", "FLOAT", "DOUBLE", "BYTE[]", "STRING", "LIST", "COMPOUND", "INT[]"
    };
    private String name;

    abstract void write(DataOutput output);

    abstract void read(DataInput input, int depth);

    public abstract byte getType();

    protected NbtElement(String var1) {
        if (var1 == null) {
            this.name = "";
        } else {
            this.name = var1;
        }
    }

    public NbtElement withName(String var1) {
        if (var1 == null) {
            this.name = "";
        } else {
            this.name = var1;
        }

        return this;
    }

    public String getName() {
        return this.name == null ? "" : this.name;
    }

    public static NbtElement readNbt(DataInput var0) {
        return readNbt(var0, 0);
    }

    public static NbtElement readNbt(DataInput var0, int var1) {
        byte var2 = var0.readByte();
        if (var2 == 0) {
            return new NbtEnd();
        }

        String var3 = var0.readUTF();
        NbtElement var4 = createByTypeId(var2, var3);

        try {
            var4.read(var0, var1);
            return var4;
        } catch (IOException var8) {
            CrashReport var6 = CrashReport.create(var8, "Loading NBT data");
            CrashReportSection var7 = var6.addElement("NBT Tag");
            var7.add("Tag name", var3);
            var7.add("Tag type", var2);
            throw new CrashException(var6);
        }
    }

    public static void writeNbt(NbtElement var0, DataOutput var1) {
        var1.writeByte(var0.getType());
        if (var0.getType() != 0) {
            var1.writeUTF(var0.getName());
            var0.write(var1);
        }
    }

    public static NbtElement createByTypeId(byte var0, String var1) {
        switch (var0) {
            case 0:
                return new NbtEnd();
            case 1:
                return new NbtByte(var1);
            case 2:
                return new NbtShort(var1);
            case 3:
                return new NbtInt(var1);
            case 4:
                return new NbtLong(var1);
            case 5:
                return new NbtFloat(var1);
            case 6:
                return new NbtDouble(var1);
            case 7:
                return new NbtByteArray(var1);
            case 8:
                return new NbtString(var1);
            case 9:
                return new NbtList(var1);
            case 10:
                return new NbtCompound(var1);
            case 11:
                return new NbtIntArray(var1);
            default:
                return null;
        }
    }

    public static String typeToString(byte var0) {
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
            default:
                return "UNKNOWN";
        }
    }

    public abstract NbtElement copy();

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof NbtElement)) {
            return false;
        } else {
            NbtElement var2 = (NbtElement)var1;
            if (this.getType() != var2.getType()) {
                return false;
            } else {
                return (this.name != null || var2.name == null) && (this.name == null || var2.name != null)
                    ? this.name == null || this.name.equals(var2.name)
                    : false;
            }
        }
    }

    @Override
    public int hashCode() {
        return this.name.hashCode() ^ this.getType();
    }
}

