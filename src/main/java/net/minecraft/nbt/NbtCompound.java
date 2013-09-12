package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

public class NbtCompound extends NbtElement {
    private Map elements = new HashMap();

    public NbtCompound() {
        super("");
    }

    public NbtCompound(String var1) {
        super(var1);
    }

    @Override
    void write(DataOutput var1) {
        for (NbtElement var3 : this.elements.values()) {
            NbtElement.serialize(var3, var1);
        }

        var1.writeByte(0);
    }

    @Override
    void read(DataInput var1, int var2) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.elements.clear();

        NbtElement var3;
        while ((var3 = NbtElement.deserialize(var1, var2 + 1)).getType() != 0) {
            this.elements.put(var3.getName(), var3);
        }
    }

    public Collection getValues() {
        return this.elements.values();
    }

    @Override
    public byte getType() {
        return 10;
    }

    public void put(String var1, NbtElement var2) {
        this.elements.put(var1, var2.setName(var1));
    }

    public void putByte(String var1, byte var2) {
        this.elements.put(var1, new NbtByte(var1, var2));
    }

    public void putShort(String var1, short var2) {
        this.elements.put(var1, new NbtShort(var1, var2));
    }

    public void putInt(String var1, int var2) {
        this.elements.put(var1, new NbtInt(var1, var2));
    }

    public void putLong(String var1, long var2) {
        this.elements.put(var1, new NbtLong(var1, var2));
    }

    public void putFloat(String var1, float var2) {
        this.elements.put(var1, new NbtFloat(var1, var2));
    }

    public void putDouble(String var1, double var2) {
        this.elements.put(var1, new NbtDouble(var1, var2));
    }

    public void putString(String var1, String var2) {
        this.elements.put(var1, new NbtString(var1, var2));
    }

    public void putByteArray(String var1, byte[] var2) {
        this.elements.put(var1, new NbtByteArray(var1, var2));
    }

    public void putIntArray(String var1, int[] var2) {
        this.elements.put(var1, new NbtIntArray(var1, var2));
    }

    public void putCompound(String var1, NbtCompound var2) {
        this.elements.put(var1, var2.setName(var1));
    }

    public void putBoolean(String var1, boolean var2) {
        this.putByte(var1, (byte)(var2 ? 1 : 0));
    }

    public NbtElement get(String var1) {
        return (NbtElement)this.elements.get(var1);
    }

    public byte getType(String var1) {
        NbtElement var2 = (NbtElement)this.elements.get(var1);
        return var2 != null ? var2.getType() : 0;
    }

    public boolean contains(String var1) {
        return this.elements.containsKey(var1);
    }

    public boolean contains(String var1, int var2) {
        byte var3 = this.getType(var1);
        if (var3 == var2) {
            return true;
        } else {
            return var2 != 99 ? false : var3 == 1 || var3 == 2 || var3 == 3 || var3 == 4 || var3 == 5 || var3 == 6;
        }
    }

    public byte getByte(String var1) {
        try {
            return !this.elements.containsKey(var1) ? 0 : ((NbtElement__Number)this.elements.get(var1)).getByte();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public short getShort(String var1) {
        try {
            return !this.elements.containsKey(var1) ? 0 : ((NbtElement__Number)this.elements.get(var1)).getShort();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public int getInt(String var1) {
        try {
            return !this.elements.containsKey(var1) ? 0 : ((NbtElement__Number)this.elements.get(var1)).getInt();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public long getLong(String var1) {
        try {
            return !this.elements.containsKey(var1) ? 0L : ((NbtElement__Number)this.elements.get(var1)).getLong();
        } catch (ClassCastException var3) {
            return 0L;
        }
    }

    public float getFloat(String var1) {
        try {
            return !this.elements.containsKey(var1) ? 0.0F : ((NbtElement__Number)this.elements.get(var1)).getFloat();
        } catch (ClassCastException var3) {
            return 0.0F;
        }
    }

    public double getDouble(String var1) {
        try {
            return !this.elements.containsKey(var1) ? 0.0 : ((NbtElement__Number)this.elements.get(var1)).getDouble();
        } catch (ClassCastException var3) {
            return 0.0;
        }
    }

    public String getString(String var1) {
        try {
            return !this.elements.containsKey(var1) ? "" : ((NbtElement)this.elements.get(var1)).asString();
        } catch (ClassCastException var3) {
            return "";
        }
    }

    public byte[] getByteArray(String var1) {
        try {
            return !this.elements.containsKey(var1) ? new byte[0] : ((NbtByteArray)this.elements.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.createCrashReport(var1, 7, var3));
        }
    }

    public int[] getIntArray(String var1) {
        try {
            return !this.elements.containsKey(var1) ? new int[0] : ((NbtIntArray)this.elements.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.createCrashReport(var1, 11, var3));
        }
    }

    public NbtCompound getCompound(String var1) {
        try {
            return !this.elements.containsKey(var1) ? new NbtCompound(var1) : (NbtCompound)this.elements.get(var1);
        } catch (ClassCastException var3) {
            throw new CrashException(this.createCrashReport(var1, 10, var3));
        }
    }

    public NbtList getList(String var1, int var2) {
        try {
            if (this.getType(var1) != 9) {
                return new NbtList(var1);
            }

            NbtList var3 = (NbtList)this.elements.get(var1);
            return var3.size() > 0 && var3.getElementType() != var2 ? new NbtList(var1) : var3;
        } catch (ClassCastException var4) {
            throw new CrashException(this.createCrashReport(var1, 9, var4));
        }
    }

    public boolean getBoolean(String var1) {
        return this.getByte(var1) != 0;
    }

    public void remove(String var1) {
        this.elements.remove(var1);
    }

    @Override
    public String toString() {
        String var1 = "{";

        for (String var3 : this.elements.keySet()) {
            var1 = var1 + var3 + ':' + this.elements.get(var3) + ',';
        }

        return var1 + "}";
    }

    public boolean isEmpty() {
        return this.elements.isEmpty();
    }

    private CrashReport createCrashReport(String var1, int var2, ClassCastException var3) {
        CrashReport var4 = CrashReport.of(var3, "Reading NBT data");
        CrashReportCategory var5 = var4.addCategory("Corrupt NBT tag", 1);
        var5.add("Tag type found", new NbtCompound__65511822(this, var1));
        var5.add("Tag type expected", new NbtCompound__78752861(this, var2));
        var5.add("Tag name", var1);
        if (this.getName() != null && this.getName().length() > 0) {
            var5.add("Tag parent", this.getName());
        }

        return var4;
    }

    @Override
    public NbtElement copy() {
        NbtCompound var1 = new NbtCompound(this.getName());

        for (String var3 : this.elements.keySet()) {
            var1.put(var3, ((NbtElement)this.elements.get(var3)).copy());
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtCompound var2 = (NbtCompound)var1;
            return this.elements.entrySet().equals(var2.elements.entrySet());
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.elements.hashCode();
    }
}

