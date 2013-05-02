package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class TemplePieces__DesertPyramid extends TemplePieces__ScatteredStructurePiece {
    private boolean[] hasChest = new boolean[4];
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Item.DIAMOND.id, 0, 1, 3, 3),
        new LootEntry(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new LootEntry(Item.GOLD_INGOT.id, 0, 2, 7, 15),
        new LootEntry(Item.EMERALD.id, 0, 1, 3, 2),
        new LootEntry(Item.BONE.id, 0, 4, 6, 20),
        new LootEntry(Item.ROTTEN_FLESH.id, 0, 3, 7, 16),
        new LootEntry(Item.SADDLE.id, 0, 1, 1, 3),
        new LootEntry(Item.IRON_HORSE_ARMOR.id, 0, 1, 1, 1),
        new LootEntry(Item.GOLDEN_HORSE_ARMOR.id, 0, 1, 1, 1),
        new LootEntry(Item.DIAMOND_HORSE_ARMOR.id, 0, 1, 1, 1)
    };

    public TemplePieces__DesertPyramid(Random var1, int var2, int var3) {
        super(var1, var2, 64, var3, 21, 15, 21);
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, -4, 0, this.width - 1, 0, this.depth - 1, Block.SANDSTONE.id, Block.SANDSTONE.id, false);

        for (int var4 = 1; var4 <= 9; var4++) {
            this.fillWithOutline(
                var1, var3, var4, var4, var4, this.width - 1 - var4, var4, this.depth - 1 - var4, Block.SANDSTONE.id, Block.SANDSTONE.id, false
            );
            this.fillWithOutline(var1, var3, var4 + 1, var4, var4 + 1, this.width - 2 - var4, var4, this.depth - 2 - var4, 0, 0, false);
        }

        for (int var13 = 0; var13 < this.width; var13++) {
            for (int var5 = 0; var5 < this.depth; var5++) {
                this.fillColumnDown(var1, Block.SANDSTONE.id, 0, var13, -5, var5, var3);
            }
        }

        int var14 = this.postProcessBlockMetadata(Block.SANDSTONE_STAIRS.id, 3);
        int var15 = this.postProcessBlockMetadata(Block.SANDSTONE_STAIRS.id, 2);
        int var6 = this.postProcessBlockMetadata(Block.SANDSTONE_STAIRS.id, 0);
        int var7 = this.postProcessBlockMetadata(Block.SANDSTONE_STAIRS.id, 1);
        byte var8 = 1;
        byte var9 = 11;
        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 9, 4, Block.SANDSTONE.id, 0, false);
        this.fillWithOutline(var1, var3, 1, 10, 1, 3, 10, 3, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var14, 2, 10, 0, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var15, 2, 10, 4, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var6, 0, 10, 2, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var7, 4, 10, 2, var3);
        this.fillWithOutline(var1, var3, this.width - 5, 0, 0, this.width - 1, 9, 4, Block.SANDSTONE.id, 0, false);
        this.fillWithOutline(var1, var3, this.width - 4, 10, 1, this.width - 2, 10, 3, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var14, this.width - 3, 10, 0, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var15, this.width - 3, 10, 4, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var6, this.width - 5, 10, 2, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var7, this.width - 1, 10, 2, var3);
        this.fillWithOutline(var1, var3, 8, 0, 0, 12, 4, 4, Block.SANDSTONE.id, 0, false);
        this.fillWithOutline(var1, var3, 9, 1, 0, 11, 3, 4, 0, 0, false);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 9, 1, 1, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 9, 2, 1, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 9, 3, 1, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 10, 3, 1, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 11, 3, 1, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 11, 2, 1, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 11, 1, 1, var3);
        this.fillWithOutline(var1, var3, 4, 1, 1, 8, 3, 3, Block.SANDSTONE.id, 0, false);
        this.fillWithOutline(var1, var3, 4, 1, 2, 8, 2, 2, 0, 0, false);
        this.fillWithOutline(var1, var3, 12, 1, 1, 16, 3, 3, Block.SANDSTONE.id, 0, false);
        this.fillWithOutline(var1, var3, 12, 1, 2, 16, 2, 2, 0, 0, false);
        this.fillWithOutline(var1, var3, 5, 4, 5, this.width - 6, 4, this.depth - 6, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, 9, 4, 9, 11, 4, 11, 0, 0, false);
        this.fillWithOutline(var1, var3, 8, 1, 8, 8, 3, 8, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, 12, 1, 8, 12, 3, 8, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, 8, 1, 12, 8, 3, 12, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, 12, 1, 12, 12, 3, 12, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, 1, 1, 5, 4, 4, 11, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, this.width - 5, 1, 5, this.width - 2, 4, 11, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, 6, 7, 9, 6, 7, 11, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, this.width - 7, 7, 9, this.width - 7, 7, 11, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, 5, 5, 9, 5, 7, 11, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, this.width - 6, 5, 9, this.width - 6, 7, 11, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.setBlockWithMetadata(var1, 0, 0, 5, 5, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 5, 6, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 6, 6, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, this.width - 6, 5, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, this.width - 6, 6, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, this.width - 7, 6, 10, var3);
        this.fillWithOutline(var1, var3, 2, 4, 4, 2, 6, 4, 0, 0, false);
        this.fillWithOutline(var1, var3, this.width - 3, 4, 4, this.width - 3, 6, 4, 0, 0, false);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var14, 2, 4, 5, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var14, 2, 3, 4, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var14, this.width - 3, 4, 5, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var14, this.width - 3, 3, 4, var3);
        this.fillWithOutline(var1, var3, 1, 1, 3, 2, 2, 3, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, this.width - 3, 1, 3, this.width - 2, 2, 3, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, 0, 1, 1, 2, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, 0, this.width - 2, 1, 2, var3);
        this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 1, 1, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.STONE_SLAB.id, 1, this.width - 2, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var7, 2, 1, 2, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE_STAIRS.id, var6, this.width - 3, 1, 2, var3);
        this.fillWithOutline(var1, var3, 4, 3, 5, 4, 3, 18, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, this.width - 5, 3, 5, this.width - 5, 3, 17, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, 3, 1, 5, 4, 2, 16, 0, 0, false);
        this.fillWithOutline(var1, var3, this.width - 6, 1, 5, this.width - 5, 2, 16, 0, 0, false);

        for (byte var10 = 5; var10 <= 17; var10 += 2) {
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 4, 1, var10, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, 4, 2, var10, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, this.width - 5, 1, var10, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, this.width - 5, 2, var10, var3);
        }

        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 10, 0, 7, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 10, 0, 8, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 9, 0, 9, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 11, 0, 9, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 8, 0, 10, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 12, 0, 10, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 7, 0, 10, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 13, 0, 10, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 9, 0, 11, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 11, 0, 11, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 10, 0, 12, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 10, 0, 13, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var9, 10, 0, 10, var3);

        for (int var16 = 0; var16 <= this.width - 1; var16 += this.width - 1) {
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 2, 1, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 2, 2, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 2, 3, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 3, 1, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 3, 2, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 3, 3, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 4, 1, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, var16, 4, 2, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 4, 3, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 5, 1, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 5, 2, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 5, 3, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 6, 1, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, var16, 6, 2, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 6, 3, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 7, 1, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 7, 2, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var16, 7, 3, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 8, 1, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 8, 2, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var16, 8, 3, var3);
        }

        for (int var17 = 2; var17 <= this.width - 3; var17 += this.width - 3 - 2) {
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 - 1, 2, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17, 2, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 + 1, 2, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 - 1, 3, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17, 3, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 + 1, 3, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17 - 1, 4, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, var17, 4, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17 + 1, 4, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 - 1, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 + 1, 5, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17 - 1, 6, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, var17, 6, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17 + 1, 6, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17 - 1, 7, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17, 7, 0, var3);
            this.setBlockWithMetadata(var1, Block.WOOL.id, var8, var17 + 1, 7, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 - 1, 8, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17, 8, 0, var3);
            this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, var17 + 1, 8, 0, var3);
        }

        this.fillWithOutline(var1, var3, 8, 4, 0, 12, 6, 0, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.setBlockWithMetadata(var1, 0, 0, 8, 6, 0, var3);
        this.setBlockWithMetadata(var1, 0, 0, 12, 6, 0, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 9, 5, 0, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, 10, 5, 0, var3);
        this.setBlockWithMetadata(var1, Block.WOOL.id, var8, 11, 5, 0, var3);
        this.fillWithOutline(var1, var3, 8, -14, 8, 12, -11, 12, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, 8, -10, 8, 12, -10, 12, Block.SANDSTONE.id, 1, Block.SANDSTONE.id, 1, false);
        this.fillWithOutline(var1, var3, 8, -9, 8, 12, -9, 12, Block.SANDSTONE.id, 2, Block.SANDSTONE.id, 2, false);
        this.fillWithOutline(var1, var3, 8, -8, 8, 12, -1, 12, Block.SANDSTONE.id, Block.SANDSTONE.id, false);
        this.fillWithOutline(var1, var3, 9, -11, 9, 11, -1, 11, 0, 0, false);
        this.setBlockWithMetadata(var1, Block.STONE_PRESSURE_PLATE.id, 0, 10, -11, 10, var3);
        this.fillWithOutline(var1, var3, 9, -13, 9, 11, -13, 11, Block.TNT.id, 0, false);
        this.setBlockWithMetadata(var1, 0, 0, 8, -11, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 8, -10, 10, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, 7, -10, 10, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 7, -11, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 12, -11, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 12, -10, 10, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, 13, -10, 10, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 13, -11, 10, var3);
        this.setBlockWithMetadata(var1, 0, 0, 10, -11, 8, var3);
        this.setBlockWithMetadata(var1, 0, 0, 10, -10, 8, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, 10, -10, 7, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 10, -11, 7, var3);
        this.setBlockWithMetadata(var1, 0, 0, 10, -11, 12, var3);
        this.setBlockWithMetadata(var1, 0, 0, 10, -10, 12, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 1, 10, -10, 13, var3);
        this.setBlockWithMetadata(var1, Block.SANDSTONE.id, 2, 10, -11, 13, var3);

        for (int var18 = 0; var18 < 4; var18++) {
            if (!this.hasChest[var18]) {
                int var11 = Facings.X_OFFSET[var18] * 2;
                int var12 = Facings.Z_OFFSET[var18] * 2;
                this.hasChest[var18] = this.placeChestWithLoot(
                    var1, var3, var2, 10 + var11, -11, 10 + var12, LootEntry.addAll(LOOT_ENTRIES, Item.ENCHANTED_BOOK.createLoot(var2)), 2 + var2.nextInt(5)
                );
            }
        }

        return true;
    }
}

