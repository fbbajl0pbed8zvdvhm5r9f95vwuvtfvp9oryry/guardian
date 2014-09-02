package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.UseAction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class class_4784 {
    static {
        try {
            field_10793[UseAction.NONE.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            field_10793[UseAction.EAT.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        try {
            field_10793[UseAction.DRINK.ordinal()] = 3;
        } catch (NoSuchFieldError var3) {
        }

        try {
            field_10793[UseAction.BLOCK.ordinal()] = 4;
        } catch (NoSuchFieldError var2) {
        }

        try {
            field_10793[UseAction.BOW.ordinal()] = 5;
        } catch (NoSuchFieldError var1) {
        }
    }
}

