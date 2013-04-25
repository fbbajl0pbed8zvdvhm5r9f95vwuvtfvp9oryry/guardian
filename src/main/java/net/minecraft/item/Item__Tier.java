package net.minecraft.item;

import net.minecraft.block.Block;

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

    public int getRepairIngredient() {
        if (this == WOOD) {
            return Block.PLANKS.id;
        } else if (this == STONE) {
            return Block.COBBLESTONE.id;
        } else if (this == GOLD) {
            return Item.GOLD_INGOT.id;
        } else if (this == IRON) {
            return Item.IRON_INGOT.id;
        } else {
            return this == DIAMOND ? Item.DIAMOND.id : 0;
        }
    }
}

