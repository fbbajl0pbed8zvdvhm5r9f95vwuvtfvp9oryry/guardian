package net.minecraft.item;

import net.minecraft.crafting.recipe.Ingredient;

public interface Tier {
    int getDurability();

    float getMiningSpeed();

    float getAttackDamage();

    int getLevel();

    int getEnchantability();

    Ingredient getRepairIngredient();
}

