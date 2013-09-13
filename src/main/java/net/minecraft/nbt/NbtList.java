package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class NbtList extends NbtElement {
    private List elements = new ArrayList();
    private byte type = 0;

    public NbtList() {
        super("");
    }

    public NbtList(String var1) {
        super(var1);
    }

    @Override
    void write(DataOutput var1) {
        if (!this.elements.isEmpty()) {
            this.type = ((NbtElement)this.elements.get(0)).getType();
        } else {
            this.type = 0;
        }

        var1.writeByte(this.type);
        var1.writeInt(this.elements.size());

        for (int var2 = 0; var2 < this.elements.size(); var2++) {
            ((NbtElement)this.elements.get(var2)).write(var1);
        }
    }

    @Override
    void read(DataInput var1, int var2) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.type = var1.readByte();
        int var3 = var1.readInt();
        this.elements = new ArrayList();

        for (int var4 = 0; var4 < var3; var4++) {
            NbtElement var5 = NbtElement.create(this.type, null);
            var5.read(var1, var2 + 1);
            this.elements.add(var5);
        }
    }

    @Override
    public byte getType() {
        return 9;
    }

    @Override
    public String toString() {
        String var1 = "[";
        int var2 = 0;

        for (NbtElement var4 : this.elements) {
            if (var4.getName().length() > 0) {
                var1 = var1 + var4.getName() + ':' + var4 + ',';
            } else {
                var1 = var1 + "" + var2 + ':' + var4 + ',';
            }

            var2++;
        }

        return var1 + "]";
    }

    public void addElement(NbtElement var1) {
        if (this.type == 0) {
            this.type = var1.getType();
        } else if (this.type != var1.getType()) {
            System.err.println("WARNING: Adding mismatching tag types to tag list");
            return;
        }

        this.elements.add(var1);
    }

    @Environment(EnvType.CLIENT)
    public void setElement(int var1, NbtElement var2) {
        if (this.type == 0) {
            this.type = var2.getType();
        } else if (this.type != var2.getType()) {
            System.err.println("WARNING: Adding mismatching tag types to tag list");
            return;
        }

        this.elements.set(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public NbtElement removeElement(int var1) {
        return (NbtElement)this.elements.remove(var1);
    }

    public NbtCompound getCompound(int var1) {
        if (var1 >= 0 && var1 < this.elements.size()) {
            NbtElement var2 = (NbtElement)this.elements.get(var1);
            return var2.getType() == 10 ? (NbtCompound)var2 : new NbtCompound();
        } else {
            return new NbtCompound();
        }
    }

    public int[] getIntArray(int var1) {
        if (var1 >= 0 && var1 < this.elements.size()) {
            NbtElement var2 = (NbtElement)this.elements.get(var1);
            return var2.getType() == 11 ? ((NbtIntArray)var2).value : new int[0];
        } else {
            return new int[0];
        }
    }

    public double getDouble(int var1) {
        if (var1 >= 0 && var1 < this.elements.size()) {
            NbtElement var2 = (NbtElement)this.elements.get(var1);
            return var2.getType() == 6 ? ((NbtDouble)var2).value : 0.0;
        } else {
            return 0.0;
        }
    }

    public float getFloat(int var1) {
        if (var1 >= 0 && var1 < this.elements.size()) {
            NbtElement var2 = (NbtElement)this.elements.get(var1);
            return var2.getType() == 5 ? ((NbtFloat)var2).value : 0.0F;
        } else {
            return 0.0F;
        }
    }

    public String getString(int var1) {
        if (var1 >= 0 && var1 < this.elements.size()) {
            NbtElement var2 = (NbtElement)this.elements.get(var1);
            return var2.getType() == 8 ? ((NbtString)var2).value : var2.toString();
        } else {
            return "";
        }
    }

    public int size() {
        return this.elements.size();
    }

    @Override
    public NbtElement copy() {
        NbtList var1 = new NbtList(this.getName());
        var1.type = this.type;

        for (NbtElement var3 : this.elements) {
            NbtElement var4 = var3.copy();
            var1.elements.add(var4);
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtList var2 = (NbtList)var1;
            if (this.type == var2.type) {
                return this.elements.equals(var2.elements);
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.elements.hashCode();
    }

    public int getElementType() {
        return this.type;
    }
}

