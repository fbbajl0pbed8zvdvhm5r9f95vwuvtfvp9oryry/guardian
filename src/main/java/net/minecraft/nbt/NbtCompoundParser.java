package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.List;

class NbtCompoundParser extends NbtParser {
    protected List field_11538 = Lists.newArrayList();

    public NbtCompoundParser(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement parse() {
        NbtCompound var1 = new NbtCompound();

        for (NbtParser var3 : this.field_11538) {
            var1.put(var3.key, var3.parse());
        }

        return var1;
    }
}

