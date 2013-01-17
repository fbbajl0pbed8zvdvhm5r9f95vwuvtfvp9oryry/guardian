package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class NameTransformer$3 extends NameTransformer {
    NameTransformer$3(String var1) {
        this.val$prefix = var1;
    }

    @Override
    public String transform(String var1) {
        return this.val$prefix + var1;
    }

    @Override
    public String reverse(String var1) {
        return var1.startsWith(this.val$prefix) ? var1.substring(this.val$prefix.length()) : null;
    }

    @Override
    public String toString() {
        return "[PrefixTransformer('" + this.val$prefix + "')]";
    }
}

