package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class NbtList<T extends NbtElement> extends NbtElement {
    private List<T> elements = new ArrayList<>();
    private byte type;

    public NbtList() {
        super("");
    }

    public NbtList(String var1) {
        super(var1);
    }

    @Override
    void write(DataOutput var1) {
        if (!this.elements.isEmpty()) {
            this.type = this.elements.get(0).getType();
        } else {
            this.type = 1;
        }

        var1.writeByte(this.type);
        var1.writeInt(this.elements.size());

        for (int var2 = 0; var2 < this.elements.size(); var2++) {
            this.elements.get(var2).write(var1);
        }
    }

    @Override
    void read(DataInput var1) {
        this.type = var1.readByte();
        int var2 = var1.readInt();
        this.elements = new ArrayList<>();

        for (int var3 = 0; var3 < var2; var3++) {
            NbtElement var4 = NbtElement.create(this.type, null);
            var4.read(var1);
            this.elements.add((T)var4);
        }
    }

    @Override
    public byte getType() {
        return 9;
    }

    @Override
    public String toString() {
        return "" + this.elements.size() + " entries of type " + NbtElement.getName(this.type);
    }

    public void addElement(T var1) {
        this.type = var1.getType();
        this.elements.add((T)var1);
    }

    @Environment(EnvType.CLIENT)
    public T removeElement(int var1) {
        return this.elements.remove(var1);
    }

    public T get(int var1) {
        return this.elements.get(var1);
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
            var1.elements.add((T)var4);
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
}

