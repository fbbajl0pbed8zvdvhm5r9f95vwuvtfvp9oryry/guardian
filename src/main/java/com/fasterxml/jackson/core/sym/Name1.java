package com.fasterxml.jackson.core.sym;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Name1 extends Name {
    static final Name1 sEmptyName = new Name1("", 0, 0);
    final int mQuad;

    Name1(String var1, int var2, int var3) {
        super(var1, var2);
        this.mQuad = var3;
    }

    static final Name1 getEmptyName() {
        return sEmptyName;
    }

    @Override
    public boolean equals(int var1) {
        return var1 == this.mQuad;
    }

    @Override
    public boolean equals(int var1, int var2) {
        return var1 == this.mQuad && var2 == 0;
    }

    @Override
    public boolean equals(int[] var1, int var2) {
        return var2 == 1 && var1[0] == this.mQuad;
    }
}

