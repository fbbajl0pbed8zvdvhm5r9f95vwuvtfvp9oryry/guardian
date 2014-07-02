package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__BlacksmithHouse extends VillagePieces__VillagePiece {
    private static final List LOOT_ENTRIES = Lists.newArrayList(
        new LootEntry(Items.DIAMOND, 0, 1, 3, 3),
        new LootEntry(Items.IRON_INGOT, 0, 1, 5, 10),
        new LootEntry(Items.GOLD_INGOT, 0, 1, 3, 5),
        new LootEntry(Items.BREAD, 0, 1, 3, 15),
        new LootEntry(Items.APPLE, 0, 1, 3, 15),
        new LootEntry(Items.IRON_PICKAXE, 0, 1, 1, 5),
        new LootEntry(Items.IRON_SWORD, 0, 1, 1, 5),
        new LootEntry(Items.IRON_CHESTPLATE, 0, 1, 1, 5),
        new LootEntry(Items.IRON_HELMET, 0, 1, 1, 5),
        new LootEntry(Items.IRON_LEGGINGS, 0, 1, 1, 5),
        new LootEntry(Items.IRON_BOOTS, 0, 1, 1, 5),
        new LootEntry(Item.byBlock(Blocks.OBSIDIAN), 0, 3, 7, 5),
        new LootEntry(Item.byBlock(Blocks.SAPLING), 0, 3, 7, 5),
        new LootEntry(Items.SADDLE, 0, 1, 1, 3),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 1),
        new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );
    private boolean hasChest;

    public VillagePieces__BlacksmithHouse() {
    }

    public VillagePieces__BlacksmithHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static VillagePieces__BlacksmithHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 10, 6, 7, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__BlacksmithHouse(var0, var7, var2, var8, var6)
            : null;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Chest", this.hasChest);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.hasChest = var1.getBoolean("Chest");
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

        this.fillWithOutline(var1, var3, 0, 1, 0, 9, 4, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 9, 0, 6, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 9, 4, 6, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 9, 5, 6, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 1, 8, 5, 5, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 2, 3, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 4, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 0, 3, 4, 0, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 6, 0, 4, 6, Blocks.LOG.defaultState(), Blocks.LOG.defaultState(), false);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 3, 3, 1, var3);
        this.fillWithOutline(var1, var3, 3, 1, 2, 3, 3, 2, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 3, 5, 3, 3, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 5, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 6, 5, 3, 6, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 1, 0, 5, 3, 0, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 1, 0, 9, 3, 0, Blocks.FENCE.defaultState(), Blocks.FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 1, 4, 9, 4, 6, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.setBlockState(var1, Blocks.FLOWING_LAVA.defaultState(), 7, 1, 5, var3);
        this.setBlockState(var1, Blocks.FLOWING_LAVA.defaultState(), 8, 1, 5, var3);
        this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), 9, 2, 5, var3);
        this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), 9, 2, 4, var3);
        this.fillWithOutline(var1, var3, 7, 2, 4, 8, 2, 5, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.COBBLESTONE.defaultState(), 6, 1, 3, var3);
        this.setBlockState(var1, Blocks.FURNACE.defaultState(), 6, 2, 3, var3);
        this.setBlockState(var1, Blocks.FURNACE.defaultState(), 6, 3, 3, var3);
        this.setBlockState(var1, Blocks.DOUBLE_STONE_SLAB.defaultState(), 8, 1, 1, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 2, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 2, 6, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 2, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 2, 2, 4, var3);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 1, 1, 5, var3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3)), 2, 1, 5, var3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 1)), 1, 1, 4, var3);
        if (!this.hasChest && var3.contains(new BlockPos(this.transformX(5, 5), this.transformY(1), this.transformZ(5, 5)))) {
            this.hasChest = true;
            this.placeChestWithLoot(var1, var3, var2, 5, 1, 5, LOOT_ENTRIES, 3 + var2.nextInt(6));
        }

        for (int var4 = 6; var4 <= 8; var4++) {
            if (this.getBlockState(var1, var4, 0, -1, var3).getBlock().getMaterial() == Material.AIR
                && this.getBlockState(var1, var4, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
                this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), var4, 0, -1, var3);
            }
        }

        for (int var6 = 0; var6 < 7; var6++) {
            for (int var5 = 0; var5 < 10; var5++) {
                this.fillAirColumnUp(var1, var5, 6, var6, var3);
                this.fillColumnDown(var1, Blocks.COBBLESTONE.defaultState(), var5, -1, var6, var3);
            }
        }

        this.spawnVillagers(var1, var3, 7, 1, 1, 1);
        return true;
    }

    @Override
    protected int getVillagerProfession(int var1, int var2) {
        return 3;
    }
}

