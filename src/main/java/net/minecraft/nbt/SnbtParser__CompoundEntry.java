package net.minecraft.nbt;

import java.util.ArrayList;

class SnbtParser__CompoundEntry extends SnbtParser__Entry {
    protected ArrayList entries = new ArrayList();

    public SnbtParser__CompoundEntry(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement getValue() {
        NbtCompound var1 = new NbtCompound(this.key);

        for (SnbtParser__Entry var3 : this.entries) {
            var1.put(var3.key, var3.getValue());
        }

        return var1;
    }
}

