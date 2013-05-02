package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class VillagePieces__BlacksmithHouse extends VillagePieces__VillagePiece {
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Item.DIAMOND.id, 0, 1, 3, 3),
        new LootEntry(Item.IRON_INGOT.id, 0, 1, 5, 10),
        new LootEntry(Item.GOLD_INGOT.id, 0, 1, 3, 5),
        new LootEntry(Item.BREAD.id, 0, 1, 3, 15),
        new LootEntry(Item.APPLE.id, 0, 1, 3, 15),
        new LootEntry(Item.IRON_PICKAXE.id, 0, 1, 1, 5),
        new LootEntry(Item.IRON_SWORD.id, 0, 1, 1, 5),
        new LootEntry(Item.IRON_CHESTPLATE.id, 0, 1, 1, 5),
        new LootEntry(Item.IRON_HELMET.id, 0, 1, 1, 5),
        new LootEntry(Item.IRON_LEGGINGS.id, 0, 1, 1, 5),
        new LootEntry(Item.IRON_BOOTS.id, 0, 1, 1, 5),
        new LootEntry(Block.OBSIDIAN.id, 0, 3, 7, 5),
        new LootEntry(Block.SAPLING.id, 0, 3, 7, 5),
        new LootEntry(Item.SADDLE.id, 0, 1, 1, 3),
        new LootEntry(Item.IRON_HORSE_ARMOR.id, 0, 1, 1, 1),
        new LootEntry(Item.GOLDEN_HORSE_ARMOR.id, 0, 1, 1, 1),
        new LootEntry(Item.DIAMOND_HORSE_ARMOR.id, 0, 1, 1, 1)
    };
    private int hpos = -1;
    private boolean hasChest;

    public VillagePieces__BlacksmithHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, int var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static VillagePieces__BlacksmithHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 10, 6, 7, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__BlacksmithHouse(var0, var7, var2, var8, var6)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 6 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 0, 1, 0, 9, 4, 6, 0, 0, false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 9, 0, 6, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 9, 4, 6, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 9, 5, 6, Block.STONE_SLAB.id, Block.STONE_SLAB.id, false);
        this.fillWithOutline(var1, var3, 1, 5, 1, 8, 5, 5, 0, 0, false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 4, 0, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 3, 1, 0, 3, 4, 0, Block.LOG.id, Block.LOG.id, false);
        this.fillWithOutline(var1, var3, 0, 1, 6, 0, 4, 6, Block.LOG.id, Block.LOG.id, false);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 3, 3, 1, var3);
        this.fillWithOutline(var1, var3, 3, 1, 2, 3, 3, 2, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 4, 1, 3, 5, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 5, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 1, 1, 6, 5, 3, 6, Block.PLANKS.id, Block.PLANKS.id, false);
        this.fillWithOutline(var1, var3, 5, 1, 0, 5, 3, 0, Block.FENCE.id, Block.FENCE.id, false);
        this.fillWithOutline(var1, var3, 9, 1, 0, 9, 3, 0, Block.FENCE.id, Block.FENCE.id, false);
        this.fillWithOutline(var1, var3, 6, 1, 4, 9, 4, 6, Block.COBBLESTONE.id, Block.COBBLESTONE.id, false);
        this.setBlockWithMetadata(var1, Block.FLOWING_LAVA.id, 0, 7, 1, 5, var3);
        this.setBlockWithMetadata(var1, Block.FLOWING_LAVA.id, 0, 8, 1, 5, var3);
        this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, 9, 2, 5, var3);
        this.setBlockWithMetadata(var1, Block.IRON_BARS.id, 0, 9, 2, 4, var3);
        this.fillWithOutline(var1, var3, 7, 2, 4, 8, 2, 5, 0, 0, false);
        this.setBlockWithMetadata(var1, Block.COBBLESTONE.id, 0, 6, 1, 3, var3);
        this.setBlockWithMetadata(var1, Block.FURNACE.id, 0, 6, 2, 3, var3);
        this.setBlockWithMetadata(var1, Block.FURNACE.id, 0, 6, 3, 3, var3);
        this.setBlockWithMetadata(var1, Block.DOUBLE_STONE_SLAB.id, 0, 8, 1, 1, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 0, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 2, 2, 6, var3);
        this.setBlockWithMetadata(var1, Block.GLASS_PANE.id, 0, 4, 2, 6, var3);
        this.setBlockWithMetadata(var1, Block.FENCE.id, 0, 2, 1, 4, var3);
        this.setBlockWithMetadata(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, 2, 2, 4, var3);
        this.setBlockWithMetadata(var1, Block.PLANKS.id, 0, 1, 1, 5, var3);
        this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 3), 2, 1, 5, var3);
        this.setBlockWithMetadata(var1, Block.OAK_STAIRS.id, this.postProcessBlockMetadata(Block.OAK_STAIRS.id, 1), 1, 1, 4, var3);
        if (!this.hasChest) {
            int var4 = this.transformY(1);
            int var5 = this.transformX(5, 5);
            int var6 = this.transformZ(5, 5);
            if (var3.contains(var5, var4, var6)) {
                this.hasChest = true;
                this.placeChestWithLoot(var1, var3, var2, 5, 1, 5, LOOT_ENTRIES, 3 + var2.nextInt(6));
            }
        }

        for (int var7 = 6; var7 <= 8; var7++) {
            if (this.getBlock(var1, var7, 0, -1, var3) == 0 && this.getBlock(var1, var7, -1, -1, var3) != 0) {
                this.setBlockWithMetadata(var1, Block.STONE_STAIRS.id, this.postProcessBlockMetadata(Block.STONE_STAIRS.id, 3), var7, 0, -1, var3);
            }
        }

        for (int var8 = 0; var8 < 7; var8++) {
            for (int var9 = 0; var9 < 10; var9++) {
                this.fillAirColumnUp(var1, var9, 6, var8, var3);
                this.fillColumnDown(var1, Block.COBBLESTONE.id, 0, var9, -1, var8, var3);
            }
        }

        this.spawnVillagers(var1, var3, 7, 1, 1, 1);
        return true;
    }

    @Override
    protected int getVillagerProfession(int var1) {
        return 3;
    }
}

