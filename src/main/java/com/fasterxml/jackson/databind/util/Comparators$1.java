package com.fasterxml.jackson.databind.util;

import java.lang.reflect.Array;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class Comparators$1 {
    Comparators$1(Object var1, int var2) {
        this.val$defaultValue = var1;
        this.val$length = var2;
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 != null && var1.getClass() == this.val$defaultValue.getClass()) {
            if (Array.getLength(var1) != this.val$length) {
                return false;
            }

            for (int var2 = 0; var2 < this.val$length; var2++) {
                Object var3 = Array.get(this.val$defaultValue, var2);
                Object var4 = Array.get(var1, var2);
                if (var3 != var4 && var3 != null && !var3.equals(var4)) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }
}

