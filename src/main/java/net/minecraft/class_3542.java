package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.Sound;

public interface class_3542 {
    int method_15999(EquipmentSlot equipmentSlot);

    int method_16001(EquipmentSlot equipmentSlot);

    int method_15998();

    Sound method_16000();

    Ingredient method_16002();

    @Environment(EnvType.CLIENT)
    String method_16003();

    float method_16004();
}

