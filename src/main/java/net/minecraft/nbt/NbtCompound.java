package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.ExpectedNbtTypeProvider;
import net.minecraft.util.crash.provider.FoundNbtTypeProvider;

public class NbtCompound extends NbtElement {
    private Map data = new HashMap();

    public NbtCompound() {
        super("");
    }

    public NbtCompound(String var1) {
        super(var1);
    }

    @Override
    void write(DataOutput var1) {
        for (NbtElement var3 : this.data.values()) {
            NbtElement.writeNbt(var3, var1);
        }

        var1.writeByte(0);
    }

    @Override
    void read(DataInput var1, int var2) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.data.clear();

        NbtElement var3;
        while ((var3 = NbtElement.readNbt(var1, var2 + 1)).getType() != 0) {
            this.data.put(var3.getName(), var3);
        }
    }

    public Collection values() {
        return this.data.values();
    }

    @Override
    public byte getType() {
        return 10;
    }

    public void put(String var1, NbtElement var2) {
        this.data.put(var1, var2.withName(var1));
    }

    public void putByte(String var1, byte var2) {
        this.data.put(var1, new NbtByte(var1, var2));
    }

    public void putShort(String var1, short var2) {
        this.data.put(var1, new NbtShort(var1, var2));
    }

    public void putInt(String var1, int var2) {
        this.data.put(var1, new NbtInt(var1, var2));
    }

    public void putLong(String var1, long var2) {
        this.data.put(var1, new NbtLong(var1, var2));
    }

    public void putFloat(String var1, float var2) {
        this.data.put(var1, new NbtFloat(var1, var2));
    }

    public void putDouble(String var1, double var2) {
        this.data.put(var1, new NbtDouble(var1, var2));
    }

    public void putString(String var1, String var2) {
        this.data.put(var1, new NbtString(var1, var2));
    }

    public void putByteArray(String var1, byte[] var2) {
        this.data.put(var1, new NbtByteArray(var1, var2));
    }

    public void putIntArray(String var1, int[] var2) {
        this.data.put(var1, new NbtIntArray(var1, var2));
    }

    public void put(String var1, NbtCompound var2) {
        this.data.put(var1, var2.withName(var1));
    }

    public void putBoolean(String var1, boolean var2) {
        this.putByte(var1, (byte)(var2 ? 1 : 0));
    }

    public NbtElement get(String var1) {
        return (NbtElement)this.data.get(var1);
    }

    public boolean contains(String var1) {
        return this.data.containsKey(var1);
    }

    public byte getByte(String var1) {
        try {
            return !this.data.containsKey(var1) ? 0 : ((NbtByte)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 1, var3));
        }
    }

    public short getShort(String var1) {
        try {
            return !this.data.containsKey(var1) ? 0 : ((NbtShort)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 2, var3));
        }
    }

    public int getInt(String var1) {
        try {
            return !this.data.containsKey(var1) ? 0 : ((NbtInt)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 3, var3));
        }
    }

    public long getLong(String var1) {
        try {
            return !this.data.containsKey(var1) ? 0L : ((NbtLong)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 4, var3));
        }
    }

    public float getFloat(String var1) {
        try {
            return !this.data.containsKey(var1) ? 0.0F : ((NbtFloat)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 5, var3));
        }
    }

    public double getDouble(String var1) {
        try {
            return !this.data.containsKey(var1) ? 0.0 : ((NbtDouble)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 6, var3));
        }
    }

    public String getString(String var1) {
        try {
            return !this.data.containsKey(var1) ? "" : ((NbtString)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 8, var3));
        }
    }

    public byte[] getByteArray(String var1) {
        try {
            return !this.data.containsKey(var1) ? new byte[0] : ((NbtByteArray)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 7, var3));
        }
    }

    public int[] getIntArray(String var1) {
        try {
            return !this.data.containsKey(var1) ? new int[0] : ((NbtIntArray)this.data.get(var1)).value;
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 11, var3));
        }
    }

    public NbtCompound getCompound(String var1) {
        try {
            return !this.data.containsKey(var1) ? new NbtCompound(var1) : (NbtCompound)this.data.get(var1);
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 10, var3));
        }
    }

    public NbtList getList(String var1) {
        try {
            return !this.data.containsKey(var1) ? new NbtList(var1) : (NbtList)this.data.get(var1);
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 9, var3));
        }
    }

    public boolean getBoolean(String var1) {
        return this.getByte(var1) != 0;
    }

    public void remove(String var1) {
        this.data.remove(var1);
    }

    @Override
    public String toString() {
        String var1 = this.getName() + ":[";

        for (String var3 : this.data.keySet()) {
            var1 = var1 + var3 + ":" + this.data.get(var3) + ",";
        }

        return var1 + "]";
    }

    public boolean isEmpty() {
        return this.data.isEmpty();
    }

    private CrashReport addDetailsToCrashReport(String var1, int var2, ClassCastException var3) {
        CrashReport var4 = CrashReport.create(var3, "Reading NBT data");
        CrashReportSection var5 = var4.method_4083("Corrupt NBT tag", 1);
        var5.add("Tag type found", new FoundNbtTypeProvider(this, var1));
        var5.add("Tag type expected", new ExpectedNbtTypeProvider(this, var2));
        var5.add("Tag name", var1);
        if (this.getName() != null && this.getName().length() > 0) {
            var5.add("Tag parent", this.getName());
        }

        return var4;
    }

    @Override
    public NbtElement copy() {
        NbtCompound var1 = new NbtCompound(this.getName());

        for (String var3 : this.data.keySet()) {
            var1.put(var3, ((NbtElement)this.data.get(var3)).copy());
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtCompound var2 = (NbtCompound)var1;
            return this.data.entrySet().equals(var2.data.entrySet());
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.data.hashCode();
    }
}

