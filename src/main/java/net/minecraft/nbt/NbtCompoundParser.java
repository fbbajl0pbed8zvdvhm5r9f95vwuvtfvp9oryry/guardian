package net.minecraft.nbt;

import java.util.ArrayList;

class NbtCompoundParser extends NbtParser {
    protected ArrayList parsers = new ArrayList();

    public NbtCompoundParser(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement parse() {
        NbtCompound var1 = new NbtCompound();

        for (NbtParser var3 : this.parsers) {
            var1.put(var3.key, var3.parse());
        }

        return var1;
    }
}

