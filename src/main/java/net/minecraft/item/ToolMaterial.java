package net.minecraft.item;

import net.minecraft.block.Block;

public enum ToolMaterial {
    WOOD(0, 59, 2.0F, 0, 15),
    STONE(1, 131, 4.0F, 1, 5),
    IRON(2, 250, 6.0F, 2, 14),
    DIAMOND(3, 1561, 8.0F, 3, 10),
    GOLD(0, 32, 12.0F, 0, 22);

    private final int field_4370;
    private final int field_4371;
    private final float field_4372;
    private final int field_4373;
    private final int field_4374;

    ToolMaterial(int var3, int var4, float var5, int var6, int var7) {
        this.field_4370 = var3;
        this.field_4371 = var4;
        this.field_4372 = var5;
        this.field_4373 = var6;
        this.field_4374 = var7;
    }

    public int method_3399() {
        return this.field_4371;
    }

    public float method_3400() {
        return this.field_4372;
    }

    public int method_3401() {
        return this.field_4373;
    }

    public int method_3402() {
        return this.field_4370;
    }

    public int method_3403() {
        return this.field_4374;
    }

    public int method_4617() {
        if (this == WOOD) {
            return Block.PLANKS.id;
        } else if (this == STONE) {
            return Block.STONE_BRICKS.id;
        } else if (this == GOLD) {
            return Item.GOLD_INGOT.id;
        } else if (this == IRON) {
            return Item.IRON_INGOT.id;
        } else {
            return this == DIAMOND ? Item.DIAMOND.id : 0;
        }
    }
}

