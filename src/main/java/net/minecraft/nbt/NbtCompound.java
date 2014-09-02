package net.minecraft.nbt;

import com.google.common.collect.Maps;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_4879;
import net.minecraft.class_4880;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NbtCompound extends NbtElement {
    private static final Logger field_22364 = LogManager.getLogger();
    private Map data = Maps.newHashMap();

    @Override
    void write(DataOutput var1) {
        for (String var3 : this.data.keySet()) {
            NbtElement var4 = (NbtElement)this.data.get(var3);
            write(var3, var4, var1);
        }

        var1.writeByte(0);
    }

    @Override
    void read(DataInput var1, int var2, PositionTracker var3) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.data.clear();

        byte var4;
        while ((var4 = readByte(var1, var3)) != 0) {
            String var5 = readString(var1, var3);
            var3.add(16 * var5.length());
            NbtElement var6 = readNbt(var4, var5, var1, var2 + 1, var3);
            this.data.put(var5, var6);
        }
    }

    public Set getKeys() {
        return this.data.keySet();
    }

    @Override
    public byte getType() {
        return 10;
    }

    public void put(String var1, NbtElement var2) {
        this.data.put(var1, var2);
    }

    public void putByte(String var1, byte var2) {
        this.data.put(var1, new NbtByte(var2));
    }

    public void putShort(String var1, short var2) {
        this.data.put(var1, new NbtShort(var2));
    }

    public void putInt(String var1, int var2) {
        this.data.put(var1, new NbtInt(var2));
    }

    public void putLong(String var1, long var2) {
        this.data.put(var1, new NbtLong(var2));
    }

    public void putFloat(String var1, float var2) {
        this.data.put(var1, new NbtFloat(var2));
    }

    public void putDouble(String var1, double var2) {
        this.data.put(var1, new NbtDouble(var2));
    }

    public void putString(String var1, String var2) {
        this.data.put(var1, new NbtString(var2));
    }

    public void putByteArray(String var1, byte[] var2) {
        this.data.put(var1, new NbtByteArray(var2));
    }

    public void putIntArray(String var1, int[] var2) {
        this.data.put(var1, new NbtIntArray(var2));
    }

    public void putBoolean(String var1, boolean var2) {
        this.putByte(var1, (byte)(var2 ? 1 : 0));
    }

    public NbtElement get(String var1) {
        return (NbtElement)this.data.get(var1);
    }

    public byte getType(String var1) {
        NbtElement var2 = (NbtElement)this.data.get(var1);
        return var2 != null ? var2.getType() : 0;
    }

    public boolean contains(String var1) {
        return this.data.containsKey(var1);
    }

    public boolean contains(String var1, int var2) {
        byte var3 = this.getType(var1);
        if (var3 == var2) {
            return true;
        }

        if (var2 != 99) {
            if (var3 > 0) {
            }

            return false;
        } else {
            return var3 == 1 || var3 == 2 || var3 == 3 || var3 == 4 || var3 == 5 || var3 == 6;
        }
    }

    public byte getByte(String var1) {
        try {
            return !this.contains(var1, 99) ? 0 : ((AbstractNbtNumber)this.data.get(var1)).byteValue();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public short getShort(String var1) {
        try {
            return !this.contains(var1, 99) ? 0 : ((AbstractNbtNumber)this.data.get(var1)).shortValue();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public int getInt(String var1) {
        try {
            return !this.contains(var1, 99) ? 0 : ((AbstractNbtNumber)this.data.get(var1)).intValue();
        } catch (ClassCastException var3) {
            return 0;
        }
    }

    public long getLong(String var1) {
        try {
            return !this.contains(var1, 99) ? 0L : ((AbstractNbtNumber)this.data.get(var1)).longValue();
        } catch (ClassCastException var3) {
            return 0L;
        }
    }

    public float getFloat(String var1) {
        try {
            return !this.contains(var1, 99) ? 0.0F : ((AbstractNbtNumber)this.data.get(var1)).floatValue();
        } catch (ClassCastException var3) {
            return 0.0F;
        }
    }

    public double getDouble(String var1) {
        try {
            return !this.contains(var1, 99) ? 0.0 : ((AbstractNbtNumber)this.data.get(var1)).doubleValue();
        } catch (ClassCastException var3) {
            return 0.0;
        }
    }

    public String getString(String var1) {
        try {
            return !this.contains(var1, 8) ? "" : ((NbtElement)this.data.get(var1)).asString();
        } catch (ClassCastException var3) {
            return "";
        }
    }

    public byte[] getByteArray(String var1) {
        try {
            return !this.contains(var1, 7) ? new byte[0] : ((NbtByteArray)this.data.get(var1)).getArray();
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 7, var3));
        }
    }

    public int[] getIntArray(String var1) {
        try {
            return !this.contains(var1, 11) ? new int[0] : ((NbtIntArray)this.data.get(var1)).getIntArray();
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 11, var3));
        }
    }

    public NbtCompound getCompound(String var1) {
        try {
            return !this.contains(var1, 10) ? new NbtCompound() : (NbtCompound)this.data.get(var1);
        } catch (ClassCastException var3) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 10, var3));
        }
    }

    public NbtList getList(String var1, int var2) {
        try {
            if (this.getType(var1) != 9) {
                return new NbtList();
            }

            NbtList var3 = (NbtList)this.data.get(var1);
            return var3.size() > 0 && var3.getElementType() != var2 ? new NbtList() : var3;
        } catch (ClassCastException var4) {
            throw new CrashException(this.addDetailsToCrashReport(var1, 9, var4));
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
        String var1 = "{";

        for (String var3 : this.data.keySet()) {
            var1 = var1 + var3 + ':' + this.data.get(var3) + ',';
        }

        return var1 + "}";
    }

    @Override
    public boolean isEmpty() {
        return this.data.isEmpty();
    }

    private CrashReport addDetailsToCrashReport(String var1, int var2, ClassCastException var3) {
        CrashReport var4 = CrashReport.create(var3, "Reading NBT data");
        CrashReportSection var5 = var4.addElement("Corrupt NBT tag", 1);
        var5.add("Tag type found", new class_4879(this, var1));
        var5.add("Tag type expected", new class_4880(this, var2));
        var5.add("Tag name", var1);
        return var4;
    }

    @Override
    public NbtElement copy() {
        NbtCompound var1 = new NbtCompound();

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

    private static void write(String var0, NbtElement var1, DataOutput var2) {
        var2.writeByte(var1.getType());
        if (var1.getType() != 0) {
            var2.writeUTF(var0);
            var1.write(var2);
        }
    }

    private static byte readByte(DataInput var0, PositionTracker var1) {
        return var0.readByte();
    }

    private static String readString(DataInput var0, PositionTracker var1) {
        return var0.readUTF();
    }

    static NbtElement readNbt(byte var0, String var1, DataInput var2, int var3, PositionTracker var4) {
        NbtElement var5 = NbtElement.createFromType(var0);

        try {
            var5.read(var2, var3, var4);
            return var5;
        } catch (IOException var9) {
            CrashReport var7 = CrashReport.create(var9, "Loading NBT data");
            CrashReportSection var8 = var7.addElement("NBT Tag");
            var8.add("Tag name", var1);
            var8.add("Tag type", var0);
            throw new CrashException(var7);
        }
    }

    public void copyFrom(NbtCompound var1) {
        for (String var3 : var1.data.keySet()) {
            NbtElement var4 = (NbtElement)var1.data.get(var3);
            if (var4.getType() == 10) {
                if (this.contains(var3, 10)) {
                    NbtCompound var5 = this.getCompound(var3);
                    var5.copyFrom((NbtCompound)var4);
                } else {
                    this.put(var3, var4.copy());
                }
            } else {
                this.put(var3, var4.copy());
            }
        }
    }
}

