package net.minecraft.nbt;

import java.util.ArrayList;

class NbtListParser extends NbtParser {
    protected ArrayList parsers = new ArrayList();

    public NbtListParser(String var1) {
        this.key = var1;
    }

    @Override
    public NbtElement parse() {
        NbtList var1 = new NbtList();

        for (NbtParser var3 : this.parsers) {
            var1.add(var3.parse());
        }

        return var1;
    }
}

