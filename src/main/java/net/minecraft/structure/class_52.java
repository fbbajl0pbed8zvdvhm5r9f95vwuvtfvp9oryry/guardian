package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_52 extends class_53 {
    public class_52() {
    }

    public class_52(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
    }

    public static class_52 method_107(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 7, 12, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_52(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 7 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 7, 4, 4, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 2, 1, 6, 8, 4, 10, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 2, 0, 5, 8, 0, 10, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 7, 0, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 3, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 0, 0, 8, 3, 10, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 7, 2, 0, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 5, 2, 1, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 2, 0, 6, 2, 3, 10, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 0, 10, 7, 3, 10, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 3, 0, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 5, 2, 3, 5, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 1, 8, 4, 1, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 4, 3, 4, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 2, 8, 5, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 0, 4, 2, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 0, 4, 3, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 4, 2, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 4, 3, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 4, 4, var3);
        int var4 = this.getData(Blocks.WOODEN_STAIRS, 3);
        int var5 = this.getData(Blocks.WOODEN_STAIRS, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var4), var7, 4 + var6, var6, var3);
                if ((var6 > -1 || var7 <= 1) && (var6 > 0 || var7 <= 3) && (var6 > 1 || var7 <= 4 || var7 >= 6)) {
                    this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var5), var7, 4 + var6, 5 - var6, var3);
                }
            }
        }

        this.fillWithOutline(var1, var3, 3, 4, 5, 3, 4, 10, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 7, 4, 2, 7, 4, 10, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 5, 4, 4, 5, 10, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 6, 5, 4, 6, 5, 10, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 5, 6, 3, 5, 6, 10, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        int var10 = this.getData(Blocks.WOODEN_STAIRS, 0);

        for (int var11 = 4; var11 >= 1; var11--) {
            this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), var11, 2 + var11, 7 - var11, var3);

            for (int var8 = 8 - var11; var8 <= 10; var8++) {
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var10), var11, 2 + var11, var8, var3);
            }
        }

        int var12 = this.getData(Blocks.WOODEN_STAIRS, 1);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 6, 6, 3, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 7, 5, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var12), 6, 6, 4, var3);

        for (int var13 = 6; var13 <= 8; var13++) {
            for (int var9 = 5; var9 <= 10; var9++) {
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var12), var13, 12 - var13, var9, var3);
            }
        }

        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 2, 1, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 2, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 3, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 4, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 5, 2, 0, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 6, 2, 0, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 8, 2, 1, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 3, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 8, 2, 4, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 2, 5, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 8, 2, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 7, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 8, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 8, 2, 9, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 2, 2, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 2, 7, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 2, 8, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 2, 2, 9, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 4, 4, 10, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 5, 4, 10, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 6, 4, 10, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 5, 5, 10, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 2, 0, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing), 2, 3, 1, var3);
        this.placeDoor(var1, var3, var2, 2, 1, 0, Direction.fromHorizontal(this.getData(Blocks.OAK_DOOR, 1)));
        this.fillWithOutline(var1, var3, 1, 0, -1, 3, 2, -1, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        if (this.getBlockAt(var1, 2, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockAt(var1, 2, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 2, 0, -1, var3);
        }

        for (int var14 = 0; var14 < 5; var14++) {
            for (int var16 = 0; var16 < 9; var16++) {
                this.clearBlocksUpwards(var1, var16, 7, var14, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var16, -1, var14, var3);
            }
        }

        for (int var15 = 5; var15 < 11; var15++) {
            for (int var17 = 2; var17 < 9; var17++) {
                this.clearBlocksUpwards(var1, var17, 7, var15, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var17, -1, var15, var3);
            }
        }

        this.method_109(var1, var3, 4, 1, 2, 2);
        return true;
    }
}

