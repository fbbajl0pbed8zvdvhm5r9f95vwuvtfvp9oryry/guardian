package net.minecraft.item;

public enum Item__Tier {
    WOOD(0, 59, 2.0F, 0, 15),
    STONE(1, 131, 4.0F, 1, 5),
    IRON(2, 250, 6.0F, 2, 14),
    DIAMOND(3, 1561, 8.0F, 3, 10),
    GOLD(0, 32, 12.0F, 0, 22);

    private final int level;
    private final int durability;
    private final float miningSpeed;
    private final int attackDamage;
    private final int enchantability;

    Item__Tier(int var3, int var4, float var5, int var6, int var7) {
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

    public int getAttackDamage() {
        return this.attackDamage;
    }

    public int getLevel() {
        return this.level;
    }

    public int getEnchantability() {
        return this.enchantability;
    }
}

