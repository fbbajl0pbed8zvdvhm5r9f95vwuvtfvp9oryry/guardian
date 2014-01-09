package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.List;

class SnbtParser__CompoundEntry extends SnbtParser__Entry {
    protected List entries = Lists.newArrayList();

    public SnbtParser__CompoundEntry(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement getValue() {
        NbtCompound var1 = new NbtCompound();

        for (SnbtParser__Entry var3 : this.entries) {
            var1.put(var3.key, var3.getValue());
        }

        return var1;
    }
}

