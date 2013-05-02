package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;

public class MineshaftPieces {
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new LootEntry(Item.GOLD_INGOT.id, 0, 1, 3, 5),
        new LootEntry(Item.REDSTONE.id, 0, 4, 9, 5),
        new LootEntry(Item.DYE.id, 4, 4, 9, 5),
        new LootEntry(Item.DIAMOND.id, 0, 1, 2, 3),
        new LootEntry(Item.COAL.id, 0, 3, 8, 10),
        new LootEntry(Item.BREAD.id, 0, 1, 3, 15),
        new LootEntry(Item.IRON_PICKAXE.id, 0, 1, 1, 1),
        new LootEntry(Block.RAIL.id, 0, 4, 8, 1),
        new LootEntry(Item.MELON_SEEDS.id, 0, 2, 4, 10),
        new LootEntry(Item.PUMPKIN_SEEDS.id, 0, 2, 4, 10),
        new LootEntry(Item.SADDLE.id, 0, 1, 1, 3),
        new LootEntry(Item.IRON_HORSE_ARMOR.id, 0, 1, 1, 1)
    };

    private static StructurePiece createPiece(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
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

    private static StructurePiece generateNextPiece(StructurePiece var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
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

