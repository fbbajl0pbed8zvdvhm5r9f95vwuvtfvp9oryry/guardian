package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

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
    void read(DataInput var1) {
        this.data.clear();

        NbtElement var2;
        while ((var2 = NbtElement.readNbt(var1)).getType() != 0) {
            this.data.put(var2.getName(), var2);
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
        return !this.data.containsKey(var1) ? 0 : ((NbtByte)this.data.get(var1)).value;
    }

    public short getShort(String var1) {
        return !this.data.containsKey(var1) ? 0 : ((NbtShort)this.data.get(var1)).value;
    }

    public int getInt(String var1) {
        return !this.data.containsKey(var1) ? 0 : ((NbtInt)this.data.get(var1)).value;
    }

    public long getLong(String var1) {
        return !this.data.containsKey(var1) ? 0L : ((NbtLong)this.data.get(var1)).value;
    }

    public float getFloat(String var1) {
        return !this.data.containsKey(var1) ? 0.0F : ((NbtFloat)this.data.get(var1)).value;
    }

    public double getDouble(String var1) {
        return !this.data.containsKey(var1) ? 0.0 : ((NbtDouble)this.data.get(var1)).value;
    }

    public String getString(String var1) {
        return !this.data.containsKey(var1) ? "" : ((NbtString)this.data.get(var1)).value;
    }

    public byte[] getByteArray(String var1) {
        return !this.data.containsKey(var1) ? new byte[0] : ((NbtByteArray)this.data.get(var1)).value;
    }

    public int[] getIntArray(String var1) {
        return !this.data.containsKey(var1) ? new int[0] : ((NbtIntArray)this.data.get(var1)).value;
    }

    public NbtCompound getCompound(String var1) {
        return !this.data.containsKey(var1) ? new NbtCompound(var1) : (NbtCompound)this.data.get(var1);
    }

    public NbtList getList(String var1) {
        return !this.data.containsKey(var1) ? new NbtList(var1) : (NbtList)this.data.get(var1);
    }

    public boolean getBoolean(String var1) {
        return this.getByte(var1) != 0;
    }

    @Override
    public String toString() {
        return "" + this.data.size() + " entries";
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

