package net.minecraft.nbt;

import java.util.ArrayList;

class SnbtParser__ListEntry extends SnbtParser__Entry {
    protected ArrayList entries = new ArrayList();

    public SnbtParser__ListEntry(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement getValue() {
        NbtList var1 = new NbtList(this.key);

        for (SnbtParser__Entry var3 : this.entries) {
            var1.addElement(var3.getValue());
        }

        return var1;
    }
}

