package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.ModelTransformations__Type;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class ItemRenderer__1348858 {
    static {
        try {
            f_1484361[ModelTransformations__Type.NONE.ordinal()] = 1;
        } catch (NoSuchFieldError var5) {
        }

        try {
            f_1484361[ModelTransformations__Type.THIRD_PERSON.ordinal()] = 2;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_1484361[ModelTransformations__Type.FIRST_PERSON.ordinal()] = 3;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_1484361[ModelTransformations__Type.HEAD.ordinal()] = 4;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_1484361[ModelTransformations__Type.GUI.ordinal()] = 5;
        } catch (NoSuchFieldError var1) {
        }
    }
}

