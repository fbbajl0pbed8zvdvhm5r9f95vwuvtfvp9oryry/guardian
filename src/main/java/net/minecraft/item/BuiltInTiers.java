package net.minecraft.item;

import java.util.function.Supplier;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.tag.ItemTags;
import net.minecraft.util.LazySupplier;

public enum BuiltInTiers implements Tier {
    WOOD(0, 59, 2.0F, 0.0F, 15, () -> Ingredient.of(ItemTags.PLANKS)),
    STONE(1, 131, 4.0F, 1.0F, 5, () -> Ingredient.of(Blocks.COBBLESTONE)),
    IRON(2, 250, 6.0F, 2.0F, 14, () -> Ingredient.of(Items.IRON_INGOT)),
    DIAMOND(3, 1561, 8.0F, 3.0F, 10, () -> Ingredient.of(Items.DIAMOND)),
    GOLD(0, 32, 12.0F, 0.0F, 22, () -> Ingredient.of(Items.GOLD_INGOT));

    private final int level;
    private final int durability;
    private final float miningSpeed;
    private final float attackDamage;
    private final int enchantability;
    private final LazySupplier<Ingredient> repairIngredient;

    BuiltInTiers(int i, int j, float f, float g, int k, Supplier<Ingredient> supplier) {
        this.level = i;
        this.durability = j;
        this.miningSpeed = f;
        this.attackDamage = g;
        this.enchantability = k;
        this.repairIngredient = new LazySupplier<>(supplier);
    }

    @Override
    public int getDurability() {
        return this.durability;
    }

    @Override
    public float getMiningSpeed() {
        return this.miningSpeed;
    }

    @Override
    public float getAttackDamage() {
        return this.attackDamage;
    }

    @Override
    public int getLevel() {
        return this.level;
    }

    @Override
    public int getEnchantability() {
        return this.enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngredient.get();
    }
}

