package net.minecraft.item;

import net.minecraft.block.Blocks;

public enum ToolMaterial {
    WOOD(0, 59, 2.0F, 0.0F, 15),
    STONE(1, 131, 4.0F, 1.0F, 5),
    IRON(2, 250, 6.0F, 2.0F, 14),
    DIAMOND(3, 1561, 8.0F, 3.0F, 10),
    GOLD(0, 32, 12.0F, 0.0F, 22);

    private final int field_4370;
    private final int field_4371;
    private final float field_4372;
    private final float field_6948;
    private final int field_4374;

    ToolMaterial(int var3, int var4, float var5, float var6, int var7) {
        this.field_4370 = var3;
        this.field_4371 = var4;
        this.field_4372 = var5;
        this.field_6948 = var6;
        this.field_4374 = var7;
    }

    public int method_3399() {
        return this.field_4371;
    }

    public float method_3400() {
        return this.field_4372;
    }

    public float method_3401() {
        return this.field_6948;
    }

    public int method_3402() {
        return this.field_4370;
    }

    public int method_3403() {
        return this.field_4374;
    }

    public Item method_6370() {
        if (this == WOOD) {
            return Item.fromBlock(Blocks.PLANKS);
        } else if (this == STONE) {
            return Item.fromBlock(Blocks.COBBLESTONE);
        } else if (this == GOLD) {
            return Items.GOLD_INGOT;
        } else if (this == IRON) {
            return Items.IRON_INGOT;
        } else {
            return this == DIAMOND ? Items.DIAMOND : null;
        }
    }
}

