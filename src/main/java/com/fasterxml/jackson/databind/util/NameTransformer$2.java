package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class NameTransformer$2 extends NameTransformer {
    NameTransformer$2(String var1, String var2) {
        this.val$prefix = var1;
        this.val$suffix = var2;
    }

    @Override
    public String transform(String var1) {
        return this.val$prefix + var1 + this.val$suffix;
    }

    @Override
    public String reverse(String var1) {
        if (var1.startsWith(this.val$prefix)) {
            String var2 = var1.substring(this.val$prefix.length());
            if (var2.endsWith(this.val$suffix)) {
                return var2.substring(0, var2.length() - this.val$suffix.length());
            }
        }

        return null;
    }

    @Override
    public String toString() {
        return "[PreAndSuffixTransformer('" + this.val$prefix + "','" + this.val$suffix + "')]";
    }
}

