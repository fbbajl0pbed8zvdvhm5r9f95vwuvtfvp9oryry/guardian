package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.sound.SoundEvent;

public interface ArmorTier {
    int getDurability(EquipmentSlot equipmentSlot);

    int getProtection(EquipmentSlot equipmentSlot);

    int getEnchantability();

    SoundEvent getEquipSound();

    Ingredient getRepairIngredient();

    @Environment(EnvType.CLIENT)
    String getName();

    float getToughness();
}

