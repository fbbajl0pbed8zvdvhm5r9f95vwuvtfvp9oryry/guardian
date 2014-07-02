package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VillagePieces__LibrarianHouse extends VillagePieces__VillagePiece {
    public VillagePieces__LibrarianHouse() {
    }

    public VillagePieces__LibrarianHouse(VillagePieces__Start var1, int var2, Random var3, StructureBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.bounds = var4;
    }

    public static VillagePieces__LibrarianHouse of(VillagePieces__Start var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        StructureBox var8 = StructureBox.orient(var3, var4, var5, 0, 0, 0, 9, 9, 6, var6);
        return isValidBounds(var8) && StructurePiece.getIntersectingPiece(var1, var8) == null
            ? new VillagePieces__LibrarianHouse(var0, var7, var2, var8, var6)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.hpos < 0) {
            this.hpos = this.updateHeight(var1, var3);
            if (this.hpos < 0) {
                return true;
            }

            this.bounds.move(0, this.hpos - this.bounds.maxY + 9 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 7, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 8, 0, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 8, 5, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 6, 1, 8, 6, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 7, 2, 8, 7, 3, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        int var4 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
        int var5 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(var4), var7, 6 + var6, var6, var3);
                this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(var5), var7, 6 + var6, 5 - var6, var3);
            }
        }

        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 5, 8, 1, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 1, 0, 8, 1, 4, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 1, 0, 7, 1, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 4, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 5, 0, 4, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 2, 5, 8, 4, 5, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 2, 0, 8, 4, 0, Blocks.COBBLESTONE.defaultState(), Blocks.COBBLESTONE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 1, 0, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 5, 7, 4, 5, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 2, 1, 8, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 4, 0, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 5, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 6, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 4, 3, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 5, 3, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 6, 3, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 2, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 0, 3, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 8, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 8, 2, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 8, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 8, 3, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 2, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 3, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 5, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.defaultState(), 6, 2, 5, var3);
        this.fillWithOutline(var1, var3, 1, 4, 1, 7, 4, 1, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 4, 7, 4, 4, Blocks.PLANKS.defaultState(), Blocks.PLANKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 3, 4, 7, 3, 4, Blocks.BOOKSHELF.defaultState(), Blocks.BOOKSHELF.defaultState(), false);
        this.setBlockState(var1, Blocks.PLANKS.defaultState(), 7, 1, 4, var3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 0)), 7, 1, 3, var3);
        int var9 = this.postProcessBlockMetadata(Blocks.OAK_STAIRS, 3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(var9), 6, 1, 4, var3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(var9), 5, 1, 4, var3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(var9), 4, 1, 4, var3);
        this.setBlockState(var1, Blocks.OAK_STAIRS.getStateFromMetadata(var9), 3, 1, 4, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 6, 1, 3, var3);
        this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 6, 2, 3, var3);
        this.setBlockState(var1, Blocks.FENCE.defaultState(), 4, 1, 3, var3);
        this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.defaultState(), 4, 2, 3, var3);
        this.setBlockState(var1, Blocks.CRAFTING_TABLE.defaultState(), 7, 1, 1, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.defaultState(), 1, 2, 0, var3);
        this.placeWoodenDoor(var1, var3, var2, 1, 1, 0, Direction.byIdHorizontal(this.postProcessBlockMetadata(Blocks.WOODEN_DOOR, 1)));
        if (this.getBlockState(var1, 1, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockState(var1, 1, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 3)), 1, 0, -1, var3);
        }

        for (int var10 = 0; var10 < 6; var10++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.fillAirColumnUp(var1, var8, 9, var10, var3);
                this.fillColumnDown(var1, Blocks.COBBLESTONE.defaultState(), var8, -1, var10, var3);
            }
        }

        this.spawnVillagers(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int getVillagerProfession(int var1, int var2) {
        return 1;
    }
}

