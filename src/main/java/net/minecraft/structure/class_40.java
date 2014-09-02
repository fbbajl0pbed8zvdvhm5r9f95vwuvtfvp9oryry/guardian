package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_40 extends class_53 {
    public class_40() {
    }

    public class_40(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
    }

    public static class_40 method_94(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 9, 6, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_40(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 9 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 7, 5, 4, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 8, 0, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 8, 5, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 6, 1, 8, 6, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 7, 2, 8, 7, 3, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        int var4 = this.getData(Blocks.WOODEN_STAIRS, 3);
        int var5 = this.getData(Blocks.WOODEN_STAIRS, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var4), var7, 6 + var6, var6, var3);
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var5), var7, 6 + var6, 5 - var6, var3);
            }
        }

        this.fillWithOutline(var1, var3, 0, 1, 0, 0, 1, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 5, 8, 1, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 1, 0, 8, 1, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 2, 1, 0, 7, 1, 0, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 4, 0, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 5, 0, 4, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 2, 5, 8, 4, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 2, 0, 8, 4, 0, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 1, 0, 4, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 5, 7, 4, 5, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 2, 1, 8, 4, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 4, 0, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 5, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 6, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 3, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 5, 3, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 6, 3, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 3, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 3, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 3, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 5, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 6, 2, 5, var3);
        this.fillWithOutline(var1, var3, 1, 4, 1, 7, 4, 1, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 4, 7, 4, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 3, 4, 7, 3, 4, Blocks.BOOKSHELF.getDefaultState(), Blocks.BOOKSHELF.getDefaultState(), false);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 7, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(this.getData(Blocks.WOODEN_STAIRS, 0)), 7, 1, 3, var3);
        int var9 = this.getData(Blocks.WOODEN_STAIRS, 3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var9), 6, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var9), 5, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var9), 4, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var9), 3, 1, 4, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 6, 1, 3, var3);
        this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.getDefaultState(), 6, 2, 3, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 4, 1, 3, var3);
        this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.getDefaultState(), 4, 2, 3, var3);
        this.setBlockState(var1, Blocks.CRAFTING_TABLE.getDefaultState(), 7, 1, 1, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 1, 2, 0, var3);
        this.placeDoor(var1, var3, var2, 1, 1, 0, Direction.fromHorizontal(this.getData(Blocks.OAK_DOOR, 1)));
        if (this.getBlockAt(var1, 1, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockAt(var1, 1, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 1, 0, -1, var3);
        }

        for (int var10 = 0; var10 < 6; var10++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.clearBlocksUpwards(var1, var8, 9, var10, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var8, -1, var10, var3);
            }
        }

        this.method_109(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int method_111(int var1, int var2) {
        return 1;
    }
}

