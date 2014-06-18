package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.UseAction;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ItemInHandRenderer__0502676 {
    static {
        try {
            f_7242933[UseAction.NONE.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_7242933[UseAction.EAT.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_7242933[UseAction.DRINK.ordinal()] = 3;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_7242933[UseAction.BLOCK.ordinal()] = 4;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_7242933[UseAction.BOW.ordinal()] = 5;
        } catch (NoSuchFieldError var1) {
        }
    }
}

