package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.DyeColor;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;

public class MineshaftPieces {
    private static final List LOOT_TABLES = Lists.newArrayList(
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 5, 10),
        new WeightedRandomChestContent(Items.GOLD_INGOT, 0, 1, 3, 5),
        new WeightedRandomChestContent(Items.REDSTONE, 0, 4, 9, 5),
        new WeightedRandomChestContent(Items.DYE, DyeColor.BLUE.getSwappedId(), 4, 9, 5),
        new WeightedRandomChestContent(Items.DIAMOND, 0, 1, 2, 3),
        new WeightedRandomChestContent(Items.COAL, 0, 3, 8, 10),
        new WeightedRandomChestContent(Items.BREAD, 0, 1, 3, 15),
        new WeightedRandomChestContent(Items.IRON_PICKAXE, 0, 1, 1, 1),
        new WeightedRandomChestContent(Item.fromBlock(Blocks.RAIL), 0, 4, 8, 1),
        new WeightedRandomChestContent(Items.MELON_SEEDS, 0, 2, 4, 10),
        new WeightedRandomChestContent(Items.PUMPKIN_SEEDS, 0, 2, 4, 10),
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 3),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1)
    );

    public static void registerPieces() {
        StructurePieceManager.registerPiece(class_1254.class, "MSCorridor");
        StructurePieceManager.registerPiece(class_1255.class, "MSCrossing");
        StructurePieceManager.registerPiece(class_1256.class, "MSRoom");
        StructurePieceManager.registerPiece(class_1257.class, "MSStairs");
    }

    private static StructurePiece pickPiece(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        int var7 = var1.nextInt(100);
        if (var7 >= 80) {
            BlockBox var8 = class_1255.method_9236(var0, var1, var2, var3, var4, var5);
            if (var8 != null) {
                return new class_1255(var6, var1, var8, var5);
            }
        } else if (var7 >= 70) {
            BlockBox var9 = class_1257.method_9237(var0, var1, var2, var3, var4, var5);
            if (var9 != null) {
                return new class_1257(var6, var1, var9, var5);
            }
        } else {
            BlockBox var10 = class_1254.method_9235(var0, var1, var2, var3, var4, var5);
            if (var10 != null) {
                return new class_1254(var6, var1, var10, var5);
            }
        }

        return null;
    }

    private static StructurePiece pieceGenerator(StructurePiece var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (var7 > 8) {
            return null;
        }

        if (Math.abs(var3 - var0.getBoundingBox().minX) <= 80 && Math.abs(var5 - var0.getBoundingBox().minZ) <= 80) {
            StructurePiece var8 = pickPiece(var1, var2, var3, var4, var5, var6, var7 + 1);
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

