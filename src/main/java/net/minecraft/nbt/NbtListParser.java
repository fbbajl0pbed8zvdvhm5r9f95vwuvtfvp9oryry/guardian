package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.util.List;

class NbtListParser extends NbtParser {
    protected List field_11539 = Lists.newArrayList();

    public NbtListParser(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement parse() {
        NbtList var1 = new NbtList();

        for (NbtParser var3 : this.field_11539) {
            var1.add(var3.parse());
        }

        return var1;
    }
}

