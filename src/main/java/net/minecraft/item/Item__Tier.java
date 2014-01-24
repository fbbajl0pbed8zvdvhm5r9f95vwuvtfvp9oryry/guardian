package net.minecraft.item;

import net.minecraft.block.Blocks;

public enum Item__Tier {
    WOOD(0, 59, 2.0F, 0.0F, 15),
    STONE(1, 131, 4.0F, 1.0F, 5),
    IRON(2, 250, 6.0F, 2.0F, 14),
    DIAMOND(3, 1561, 8.0F, 3.0F, 10),
    GOLD(0, 32, 12.0F, 0.0F, 22);

    private final int level;
    private final int durability;
    private final float miningSpeed;
    private final float attackDamage;
    private final int enchantability;

    Item__Tier(int var3, int var4, float var5, float var6, int var7) {
        this.level = var3;
        this.durability = var4;
        this.miningSpeed = var5;
        this.attackDamage = var6;
        this.enchantability = var7;
    }

    public int getDurability() {
        return this.durability;
    }

    public float getMiningSpeed() {
        return this.miningSpeed;
    }

    public float getAttackDamage() {
        return this.attackDamage;
    }

    public int getLevel() {
        return this.level;
    }

    public int getEnchantability() {
        return this.enchantability;
    }

    public Item getRepairIngredient() {
        if (this == WOOD) {
            return Item.byBlock(Blocks.PLANKS);
        } else if (this == STONE) {
            return Item.byBlock(Blocks.COBBLESTONE);
        } else if (this == GOLD) {
            return Items.GOLD_INGOT;
        } else if (this == IRON) {
            return Items.IRON_INGOT;
        } else {
            return this == DIAMOND ? Items.DIAMOND : null;
        }
    }
}

