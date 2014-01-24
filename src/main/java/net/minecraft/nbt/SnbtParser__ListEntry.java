package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.List;

class SnbtParser__ListEntry extends SnbtParser__Entry {
    protected List entries = Lists.newArrayList();

    public SnbtParser__ListEntry(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement getValue() {
        NbtList var1 = new NbtList();

        for (SnbtParser__Entry var3 : this.entries) {
            var1.addElement(var3.getValue());
        }

        return var1;
    }
}

