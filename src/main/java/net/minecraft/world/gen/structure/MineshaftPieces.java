package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;

public class MineshaftPieces {
    private static final List LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.IRON_INGOT, 0, 1, 5, 10),
        new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 5),
        new LootEntry(Items.REDSTONE, 0, 4, 9, 5),
        new LootEntry(Items.DYE, DyeColor.BLUE.getMetadata(), 4, 9, 5),
        new LootEntry(Items.DIAMOND, 0, 1, 2, 3),
        new LootEntry(Items.COAL, 0, 3, 8, 10),
        new LootEntry(Items.BREAD, 0, 1, 3, 15),
        new LootEntry(Items.IRON_PICKAXE, 0, 1, 1, 1),
        new LootEntry(Item.byBlock(Blocks.RAIL), 0, 4, 8, 1),
        new LootEntry(Items.MELON_SEEDS, 0, 2, 4, 10),
        new LootEntry(Items.PUMPKIN_SEEDS, 0, 2, 4, 10),
        new LootEntry(Items.SADDLE, 0, 1, 1, 3),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1)
    );

    public static void register() {
        StructureRegistry.registerPiece(MineshaftPieces__Corridor.class, "MSCorridor");
        StructureRegistry.registerPiece(MineshaftPieces__Crossing.class, "MSCrossing");
        StructureRegistry.registerPiece(MineshaftPieces__Room.class, "MSRoom");
        StructureRegistry.registerPiece(MineshaftPieces__Stairs.class, "MSStairs");
    }

    private static StructurePiece createPiece(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        int var7 = var1.nextInt(100);
        if (var7 >= 80) {
            StructureBox var8 = MineshaftPieces__Crossing.findSize(var0, var1, var2, var3, var4, var5);
            if (var8 != null) {
                return new MineshaftPieces__Crossing(var6, var1, var8, var5);
            }
        } else if (var7 >= 70) {
            StructureBox var9 = MineshaftPieces__Stairs.findSize(var0, var1, var2, var3, var4, var5);
            if (var9 != null) {
                return new MineshaftPieces__Stairs(var6, var1, var9, var5);
            }
        } else {
            StructureBox var10 = MineshaftPieces__Corridor.findSize(var0, var1, var2, var3, var4, var5);
            if (var10 != null) {
                return new MineshaftPieces__Corridor(var6, var1, var10, var5);
            }
        }

        return null;
    }

    private static StructurePiece generateNextPiece(StructurePiece var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        if (var7 > 8) {
            return null;
        }

        if (Math.abs(var3 - var0.getBounds().minX) <= 80 && Math.abs(var5 - var0.getBounds().minZ) <= 80) {
            StructurePiece var8 = createPiece(var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                var1.add(var8);
                var8.addChildren(var0, var1, var2);
            }

            return var8;
        } else {
            return null;
        }
    }
}

