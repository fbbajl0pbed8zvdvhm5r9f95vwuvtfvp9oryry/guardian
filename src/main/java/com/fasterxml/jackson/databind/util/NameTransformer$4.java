package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class NameTransformer$4 extends NameTransformer {
    NameTransformer$4(String var1) {
        this.val$suffix = var1;
    }

    @Override
    public String transform(String var1) {
        return var1 + this.val$suffix;
    }

    @Override
    public String reverse(String var1) {
        return var1.endsWith(this.val$suffix) ? var1.substring(0, var1.length() - this.val$suffix.length()) : null;
    }

    @Override
    public String toString() {
        return "[SuffixTransformer('" + this.val$suffix + "')]";
    }
}

