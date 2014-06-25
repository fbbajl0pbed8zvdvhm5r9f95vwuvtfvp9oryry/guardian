package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__ButcherHouse extends VillagePieces__VillagePiece {
    public VillagePieces__ButcherHouse() {
    }

    public VillagePieces__ButcherHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static VillagePieces__ButcherHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 9, 7, 11, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__ButcherHouse(var0, var7, var2, var8, var6)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 7 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 7, 4, 4, Blocks.AIR, Blocks.AIR, false);
        this.fillWithOutline(var1, var3, 2, 1, 6, 8, 4, 10, Blocks.AIR, Blocks.AIR, false);
        this.fillWithOutline(var1, var3, 2, 0, 6, 8, 0, 10, Blocks.DIRT, Blocks.DIRT, false);
        this.setBlockWithMetadata(var1, Blocks.COBBLESTONE, 0, 6, 0, 6, var3);
        this.fillWithOutline(var1, var3, 2, 1, 6, 2, 1, 10, Blocks.FENCE, Blocks.FENCE, false);
        this.fillWithOutline(var1, var3, 8, 1, 6, 8, 1, 10, Blocks.FENCE, Blocks.FENCE, false);
        this.fillWithOutline(var1, var3, 3, 1, 10, 7, 1, 10, Blocks.FENCE, Blocks.FENCE, false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 7, 0, 4, Blocks.PLANKS, Blocks.PLANKS, false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 3, 5, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.fillWithOutline(var1, var3, 8, 0, 0, 8, 3, 5, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 7, 1, 0, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.fillWithOutline(var1, var3, 1, 0, 5, 7, 1, 5, Blocks.COBBLESTONE, Blocks.COBBLESTONE, false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 3, 0, Blocks.PLANKS, Blocks.PLANKS, false);
        this.fillWithOutline(var1, var3, 1, 2, 5, 7, 3, 5, Blocks.PLANKS, Blocks.PLANKS, false);
        this.fillWithOutline(var1, var3, 0, 4, 1, 8, 4, 1, Blocks.PLANKS, Blocks.PLANKS, false);
        this.fillWithOutline(var1, var3, 0, 4, 4, 8, 4, 4, Blocks.PLANKS, Blocks.PLANKS, false);
        this.fillWithOutline(var1, var3, 0, 5, 2, 8, 5, 3, Blocks.PLANKS, Blocks.PLANKS, false);
        this.setBlockWithMetadata(var1, Blocks.PLANKS, 0, 0, 4, 2, var3);
        this.setBlockWithMetadata(var1, Blocks.PLANKS, 0, 0, 4, 3, var3);
        this.setBlockWithMetadata(var1, Blocks.PLANKS, 0, 8, 4, 2, var3);
        this.setBlockWithMetadata(var1, Blocks.PLANKS, 0, 8, 4, 3, var3);
        int var4 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
        int var5 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.setBlockWithMetadata(var1, Blocks.OAK_STAIRS, var4, var7, 4 + var6, var6, var3);
                this.setBlockWithMetadata(var1, Blocks.OAK_STAIRS, var5, var7, 4 + var6, 5 - var6, var3);
            }
        }

        this.setBlockWithMetadata(var1, Blocks.LOG, 0, 0, 2, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.LOG, 0, 0, 2, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.LOG, 0, 8, 2, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.LOG, 0, 8, 2, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 0, 2, 2, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 0, 2, 3, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 8, 2, 2, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 8, 2, 3, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 2, 2, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 3, 2, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 5, 2, 0, var3);
        this.setBlockWithMetadata(var1, Blocks.GLASS_PANE, 0, 6, 2, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.FENCE, 0, 2, 1, 3, var3);
        this.setBlockWithMetadata(var1, Blocks.WOODEN_PRESSURE_PLATE, 0, 2, 2, 3, var3);
        this.setBlockWithMetadata(var1, Blocks.PLANKS, 0, 1, 1, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.OAK_STAIRS, this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3), 2, 1, 4, var3);
        this.setBlockWithMetadata(var1, Blocks.OAK_STAIRS, this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 1), 1, 1, 3, var3);
        this.fillWithOutline(var1, var3, 5, 0, 1, 7, 0, 3, Blocks.DOUBLE_STONE_SLAB, Blocks.DOUBLE_STONE_SLAB, false);
        this.setBlockWithMetadata(var1, Blocks.DOUBLE_STONE_SLAB, 0, 6, 1, 1, var3);
        this.setBlockWithMetadata(var1, Blocks.DOUBLE_STONE_SLAB, 0, 6, 1, 2, var3);
        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 2, 1, 0, var3);
        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 2, 2, 0, var3);
        this.setBlockWithMetadata(var1, Blocks.TORCH, 0, 2, 3, 1, var3);
        this.placeWoodenDoor(var1, var3, var2, 2, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
        if (this.getBlock(var1, 2, 0, -1, var3).getMaterial() == Material.AIR && this.getBlock(var1, 2, -1, -1, var3).getMaterial() != Material.AIR) {
            this.setBlockWithMetadata(var1, Blocks.STONE_STAIRS, this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3), 2, 0, -1, var3);
        }

        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 6, 1, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.AIR, 0, 6, 2, 5, var3);
        this.setBlockWithMetadata(var1, Blocks.TORCH, Direction.UP.getId(), 6, 3, 4, var3);
        this.placeWoodenDoor(var1, var3, var2, 6, 1, 5, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));

        for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.fillAirColumnUp(var1, var9, 7, var8, var3);
                this.fillColumnDown(var1, Blocks.COBBLESTONE, 0, var9, -1, var8, var3);
            }
        }

        this.spawnVillagers(var1, var3, 4, 1, 2, 2);
        return true;
    }

    @Override
    protected int getVillagerProfession(int var1, int var2) {
        return var1 == 0 ? 4 : super.getVillagerProfession(var1, var2);
    }
}

