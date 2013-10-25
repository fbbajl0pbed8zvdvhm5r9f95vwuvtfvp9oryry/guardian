package net.minecraft.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_5 extends class_8 {
    private boolean[] field_5 = new boolean[4];
    private static final WeightedRandomChestContent[] field_6 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Items.DIAMOND, 0, 1, 3, 3),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 10),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 2, 7, 15),
        new WeightedRandomChestContent(Items.EMERALD, 0, 1, 3, 2),
        new WeightedRandomChestContent(Items.BONE, 0, 4, 6, 20),
        new WeightedRandomChestContent(Items.ROTTEN_FLESH, 0, 3, 7, 16),
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    };

    public class_5() {
    }

    public class_5(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 21, 15, 21);
    }

    @Override
    protected void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("hasPlacedChest0", this.field_5[0]);
        var1.putBoolean("hasPlacedChest1", this.field_5[1]);
        var1.putBoolean("hasPlacedChest2", this.field_5[2]);
        var1.putBoolean("hasPlacedChest3", this.field_5[3]);
    }

    @Override
    protected void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_5[0] = var1.getBoolean("hasPlacedChest0");
        this.field_5[1] = var1.getBoolean("hasPlacedChest1");
        this.field_5[2] = var1.getBoolean("hasPlacedChest2");
        this.field_5[3] = var1.getBoolean("hasPlacedChest3");
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, -4, 0, this.field_14 - 1, 0, this.field_16 - 1, Blocks.SANDSTONE, Blocks.SANDSTONE, false);

        for (int var4 = 1; var4 <= 9; var4++) {
            this.method_62(var1, var3, var4, var4, var4, this.field_14 - 1 - var4, var4, this.field_16 - 1 - var4, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
            this.method_62(var1, var3, var4 + 1, var4, var4 + 1, this.field_14 - 2 - var4, var4, this.field_16 - 2 - var4, Blocks.AIR, Blocks.AIR, false);
        }

        for (int var13 = 0; var13 < this.field_14; var13++) {
            for (int var5 = 0; var5 < this.field_16; var5++) {
                byte var6 = -5;
                this.method_72(var1, Blocks.SANDSTONE, 0, var13, var6, var5, var3);
            }
        }

        int var14 = this.getData(Blocks.SANDSTONE_STAIRS, 3);
        int var15 = this.getData(Blocks.SANDSTONE_STAIRS, 2);
        int var16 = this.getData(Blocks.SANDSTONE_STAIRS, 0);
        int var7 = this.getData(Blocks.SANDSTONE_STAIRS, 1);
        byte var8 = 1;
        byte var9 = 11;
        this.method_62(var1, var3, 0, 0, 0, 4, 9, 4, Blocks.SANDSTONE, Blocks.AIR, false);
        this.method_62(var1, var3, 1, 10, 1, 3, 10, 3, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var14, 2, 10, 0, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var15, 2, 10, 4, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var16, 0, 10, 2, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var7, 4, 10, 2, var3);
        this.method_62(var1, var3, this.field_14 - 5, 0, 0, this.field_14 - 1, 9, 4, Blocks.SANDSTONE, Blocks.AIR, false);
        this.method_62(var1, var3, this.field_14 - 4, 10, 1, this.field_14 - 2, 10, 3, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var14, this.field_14 - 3, 10, 0, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var15, this.field_14 - 3, 10, 4, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var16, this.field_14 - 5, 10, 2, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var7, this.field_14 - 1, 10, 2, var3);
        this.method_62(var1, var3, 8, 0, 0, 12, 4, 4, Blocks.SANDSTONE, Blocks.AIR, false);
        this.method_62(var1, var3, 9, 1, 0, 11, 3, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_56(var1, Blocks.SANDSTONE, 2, 9, 1, 1, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 9, 2, 1, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 9, 3, 1, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 10, 3, 1, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 11, 3, 1, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 11, 2, 1, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 11, 1, 1, var3);
        this.method_62(var1, var3, 4, 1, 1, 8, 3, 3, Blocks.SANDSTONE, Blocks.AIR, false);
        this.method_62(var1, var3, 4, 1, 2, 8, 2, 2, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 12, 1, 1, 16, 3, 3, Blocks.SANDSTONE, Blocks.AIR, false);
        this.method_62(var1, var3, 12, 1, 2, 16, 2, 2, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 5, 4, 5, this.field_14 - 6, 4, this.field_16 - 6, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, 9, 4, 9, 11, 4, 11, Blocks.AIR, Blocks.AIR, false);
        this.method_6568(var1, var3, 8, 1, 8, 8, 3, 8, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_6568(var1, var3, 12, 1, 8, 12, 3, 8, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_6568(var1, var3, 8, 1, 12, 8, 3, 12, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_6568(var1, var3, 12, 1, 12, 12, 3, 12, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_62(var1, var3, 1, 1, 5, 4, 4, 11, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, this.field_14 - 5, 1, 5, this.field_14 - 2, 4, 11, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, 6, 7, 9, 6, 7, 11, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, this.field_14 - 7, 7, 9, this.field_14 - 7, 7, 11, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_6568(var1, var3, 5, 5, 9, 5, 7, 11, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_6568(var1, var3, this.field_14 - 6, 5, 9, this.field_14 - 6, 7, 11, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_56(var1, Blocks.AIR, 0, 5, 5, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, 5, 6, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, 6, 6, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, this.field_14 - 6, 5, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, this.field_14 - 6, 6, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, this.field_14 - 7, 6, 10, var3);
        this.method_62(var1, var3, 2, 4, 4, 2, 6, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, this.field_14 - 3, 4, 4, this.field_14 - 3, 6, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var14, 2, 4, 5, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var14, 2, 3, 4, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var14, this.field_14 - 3, 4, 5, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var14, this.field_14 - 3, 3, 4, var3);
        this.method_62(var1, var3, 1, 1, 3, 2, 2, 3, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, this.field_14 - 3, 1, 3, this.field_14 - 2, 2, 3, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, 0, 1, 1, 2, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, 0, this.field_14 - 2, 1, 2, var3);
        this.method_56(var1, Blocks.STONE_SLAB, 1, 1, 2, 2, var3);
        this.method_56(var1, Blocks.STONE_SLAB, 1, this.field_14 - 2, 2, 2, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var7, 2, 1, 2, var3);
        this.method_56(var1, Blocks.SANDSTONE_STAIRS, var16, this.field_14 - 3, 1, 2, var3);
        this.method_62(var1, var3, 4, 3, 5, 4, 3, 18, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, this.field_14 - 5, 3, 5, this.field_14 - 5, 3, 17, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, 3, 1, 5, 4, 2, 16, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, this.field_14 - 6, 1, 5, this.field_14 - 5, 2, 16, Blocks.AIR, Blocks.AIR, false);

        for (byte var10 = 5; var10 <= 17; var10 += 2) {
            this.method_56(var1, Blocks.SANDSTONE, 2, 4, 1, var10, var3);
            this.method_56(var1, Blocks.SANDSTONE, 1, 4, 2, var10, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, this.field_14 - 5, 1, var10, var3);
            this.method_56(var1, Blocks.SANDSTONE, 1, this.field_14 - 5, 2, var10, var3);
        }

        this.method_56(var1, Blocks.WOOL, var8, 10, 0, 7, var3);
        this.method_56(var1, Blocks.WOOL, var8, 10, 0, 8, var3);
        this.method_56(var1, Blocks.WOOL, var8, 9, 0, 9, var3);
        this.method_56(var1, Blocks.WOOL, var8, 11, 0, 9, var3);
        this.method_56(var1, Blocks.WOOL, var8, 8, 0, 10, var3);
        this.method_56(var1, Blocks.WOOL, var8, 12, 0, 10, var3);
        this.method_56(var1, Blocks.WOOL, var8, 7, 0, 10, var3);
        this.method_56(var1, Blocks.WOOL, var8, 13, 0, 10, var3);
        this.method_56(var1, Blocks.WOOL, var8, 9, 0, 11, var3);
        this.method_56(var1, Blocks.WOOL, var8, 11, 0, 11, var3);
        this.method_56(var1, Blocks.WOOL, var8, 10, 0, 12, var3);
        this.method_56(var1, Blocks.WOOL, var8, 10, 0, 13, var3);
        this.method_56(var1, Blocks.WOOL, var9, 10, 0, 10, var3);

        for (int var17 = 0; var17 <= this.field_14 - 1; var17 += this.field_14 - 1) {
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 2, 1, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 2, 2, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 2, 3, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 3, 1, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 3, 2, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 3, 3, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 4, 1, var3);
            this.method_56(var1, Blocks.SANDSTONE, 1, var17, 4, 2, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 4, 3, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 5, 1, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 5, 2, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 5, 3, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 6, 1, var3);
            this.method_56(var1, Blocks.SANDSTONE, 1, var17, 6, 2, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 6, 3, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 7, 1, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 7, 2, var3);
            this.method_56(var1, Blocks.WOOL, var8, var17, 7, 3, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 8, 1, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 8, 2, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var17, 8, 3, var3);
        }

        for (int var18 = 2; var18 <= this.field_14 - 3; var18 += this.field_14 - 3 - 2) {
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 - 1, 2, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18, 2, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 + 1, 2, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 - 1, 3, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18, 3, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 + 1, 3, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18 - 1, 4, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 1, var18, 4, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18 + 1, 4, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 - 1, 5, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18, 5, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 + 1, 5, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18 - 1, 6, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 1, var18, 6, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18 + 1, 6, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18 - 1, 7, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18, 7, 0, var3);
            this.method_56(var1, Blocks.WOOL, var8, var18 + 1, 7, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 - 1, 8, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18, 8, 0, var3);
            this.method_56(var1, Blocks.SANDSTONE, 2, var18 + 1, 8, 0, var3);
        }

        this.method_6568(var1, var3, 8, 4, 0, 12, 6, 0, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_56(var1, Blocks.AIR, 0, 8, 6, 0, var3);
        this.method_56(var1, Blocks.AIR, 0, 12, 6, 0, var3);
        this.method_56(var1, Blocks.WOOL, var8, 9, 5, 0, var3);
        this.method_56(var1, Blocks.SANDSTONE, 1, 10, 5, 0, var3);
        this.method_56(var1, Blocks.WOOL, var8, 11, 5, 0, var3);
        this.method_6568(var1, var3, 8, -14, 8, 12, -11, 12, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_6568(var1, var3, 8, -10, 8, 12, -10, 12, Blocks.SANDSTONE, 1, Blocks.SANDSTONE, 1, false);
        this.method_6568(var1, var3, 8, -9, 8, 12, -9, 12, Blocks.SANDSTONE, 2, Blocks.SANDSTONE, 2, false);
        this.method_62(var1, var3, 8, -8, 8, 12, -1, 12, Blocks.SANDSTONE, Blocks.SANDSTONE, false);
        this.method_62(var1, var3, 9, -11, 9, 11, -1, 11, Blocks.AIR, Blocks.AIR, false);
        this.method_56(var1, Blocks.STONE_PRESSURE_PLATE, 0, 10, -11, 10, var3);
        this.method_62(var1, var3, 9, -13, 9, 11, -13, 11, Blocks.TNT, Blocks.AIR, false);
        this.method_56(var1, Blocks.AIR, 0, 8, -11, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, 8, -10, 10, var3);
        this.method_56(var1, Blocks.SANDSTONE, 1, 7, -10, 10, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 7, -11, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, 12, -11, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, 12, -10, 10, var3);
        this.method_56(var1, Blocks.SANDSTONE, 1, 13, -10, 10, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 13, -11, 10, var3);
        this.method_56(var1, Blocks.AIR, 0, 10, -11, 8, var3);
        this.method_56(var1, Blocks.AIR, 0, 10, -10, 8, var3);
        this.method_56(var1, Blocks.SANDSTONE, 1, 10, -10, 7, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 10, -11, 7, var3);
        this.method_56(var1, Blocks.AIR, 0, 10, -11, 12, var3);
        this.method_56(var1, Blocks.AIR, 0, 10, -10, 12, var3);
        this.method_56(var1, Blocks.SANDSTONE, 1, 10, -10, 13, var3);
        this.method_56(var1, Blocks.SANDSTONE, 2, 10, -11, 13, var3);

        for (int var19 = 0; var19 < 4; var19++) {
            if (!this.field_5[var19]) {
                int var11 = Axis.OFFSET_X[var19] * 2;
                int var12 = Axis.OFFSET_Z[var19] * 2;
                this.field_5[var19] = this.method_69(
                    var1,
                    var3,
                    var2,
                    10 + var11,
                    -11,
                    10 + var12,
                    WeightedRandomChestContent.union(field_6, Items.ENCHANTED_BOOK.getLootTable(var2)),
                    2 + var2.nextInt(5)
                );
            }
        }

        return true;
    }
}

