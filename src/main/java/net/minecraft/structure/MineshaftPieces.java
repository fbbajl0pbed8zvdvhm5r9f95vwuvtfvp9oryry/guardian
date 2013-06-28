package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;

public class MineshaftPieces {
    private static final WeightedRandomChestContent[] field_4910 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new WeightedRandomChestContent(Item.GOLD_INGOT.id, 0, 1, 3, 5),
        new WeightedRandomChestContent(Item.REDSTONE.id, 0, 4, 9, 5),
        new WeightedRandomChestContent(Item.DYES.id, 4, 4, 9, 5),
        new WeightedRandomChestContent(Item.DIAMOND.id, 0, 1, 2, 3),
        new WeightedRandomChestContent(Item.COAL.id, 0, 3, 8, 10),
        new WeightedRandomChestContent(Item.BREAD.id, 0, 1, 3, 15),
        new WeightedRandomChestContent(Item.IRON_PICKAXE.id, 0, 1, 1, 1),
        new WeightedRandomChestContent(Block.RAIL_BLOCK.id, 0, 4, 8, 1),
        new WeightedRandomChestContent(Item.MELON_SEEDS.id, 0, 2, 4, 10),
        new WeightedRandomChestContent(Item.PUMPKIN_SEEDS.id, 0, 2, 4, 10),
        new WeightedRandomChestContent(Item.SADDLE.id, 0, 1, 1, 3),
        new WeightedRandomChestContent(Item.IRON_HORSE_ARMOR.id, 0, 1, 1, 1)
    };

    private static StructurePiece method_4049(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = var1.nextInt(100);
        if (var7 >= 80) {
            BlockBox var8 = class_1255.method_4052(var0, var1, var2, var3, var4, var5);
            if (var8 != null) {
                return new class_1255(var6, var1, var8, var5);
            }
        } else if (var7 >= 70) {
            BlockBox var9 = class_1257.method_4053(var0, var1, var2, var3, var4, var5);
            if (var9 != null) {
                return new class_1257(var6, var1, var9, var5);
            }
        } else {
            BlockBox var10 = class_1254.method_4051(var0, var1, var2, var3, var4, var5);
            if (var10 != null) {
                return new class_1254(var6, var1, var10, var5);
            }
        }

        return null;
    }

    private static StructurePiece method_4050(StructurePiece var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        if (var7 > 8) {
            return null;
        }

        if (Math.abs(var3 - var0.getBoundingBox().minX) <= 80 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 80) {
            StructurePiece var8 = method_4049(var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                var1.add(var8);
                var8.fillOpenings(var0, var1, var2);
            }

            return var8;
        } else {
            return null;
        }
    }
}

