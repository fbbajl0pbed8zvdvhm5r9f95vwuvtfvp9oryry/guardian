package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class NbtList extends NbtElement {
    private List value = new ArrayList();
    private byte type;

    public NbtList() {
        super("");
    }

    public NbtList(String var1) {
        super(var1);
    }

    @Override
    void write(DataOutput var1) {
        if (!this.value.isEmpty()) {
            this.type = ((NbtElement)this.value.get(0)).getType();
        } else {
            this.type = 1;
        }

        var1.writeByte(this.type);
        var1.writeInt(this.value.size());

        for (int var2 = 0; var2 < this.value.size(); var2++) {
            ((NbtElement)this.value.get(var2)).write(var1);
        }
    }

    @Override
    void read(DataInput var1, int var2) {
        if (var2 > 512) {
            throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
        }

        this.type = var1.readByte();
        int var3 = var1.readInt();
        this.value = new ArrayList();

        for (int var4 = 0; var4 < var3; var4++) {
            NbtElement var5 = NbtElement.createByTypeId(this.type, null);
            var5.read(var1, var2 + 1);
            this.value.add(var5);
        }
    }

    @Override
    public byte getType() {
        return 9;
    }

    @Override
    public String toString() {
        return "" + this.value.size() + " entries of type " + NbtElement.typeToString(this.type);
    }

    public void addItem(NbtElement var1) {
        this.type = var1.getType();
        this.value.add(var1);
    }

    @Environment(EnvType.CLIENT)
    public NbtElement remove(int var1) {
        return (NbtElement)this.value.remove(var1);
    }

    public NbtElement getItem(int var1) {
        return (NbtElement)this.value.get(var1);
    }

    public int size() {
        return this.value.size();
    }

    @Override
    public NbtElement copy() {
        NbtList var1 = new NbtList(this.getName());
        var1.type = this.type;

        for (NbtElement var3 : this.value) {
            NbtElement var4 = var3.copy();
            var1.value.add(var4);
        }

        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (super.equals(var1)) {
            NbtList var2 = (NbtList)var1;
            if (this.type == var2.type) {
                return this.value.equals(var2.value);
            }
        }

        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode() ^ this.value.hashCode();
    }
}

