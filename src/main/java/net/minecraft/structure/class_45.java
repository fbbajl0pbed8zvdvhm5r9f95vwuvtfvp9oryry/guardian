package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_45 extends class_53 {
    public class_45() {
    }

    public class_45(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
    }

    public static class_45 method_100(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 7, 11, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_45(var0, var7, var2, var8, var6) : null;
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
        this.fillWithOutline(var1, var3, 2, 0, 6, 8, 0, 10, Blocks.DIRT.getDefaultState(), Blocks.DIRT.getDefaultState(), false);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 6, 0, 6, var3);
        this.fillWithOutline(var1, var3, 2, 1, 6, 2, 1, 10, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 1, 6, 8, 1, 10, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 3, 1, 10, 7, 1, 10, Blocks.OAK_FENCE.getDefaultState(), Blocks.OAK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 1, 7, 0, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 0, 3, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 8, 0, 0, 8, 3, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 7, 1, 0, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 5, 7, 1, 5, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 7, 3, 0, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 5, 7, 3, 5, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 1, 8, 4, 1, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 4, 8, 4, 4, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 2, 8, 5, 3, Blocks.PLANKS.getDefaultState(), Blocks.PLANKS.getDefaultState(), false);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 0, 4, 2, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 0, 4, 3, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 4, 2, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 8, 4, 3, var3);
        int var4 = this.getData(Blocks.WOODEN_STAIRS, 3);
        int var5 = this.getData(Blocks.WOODEN_STAIRS, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var4), var7, 4 + var6, var6, var3);
                this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(var5), var7, 4 + var6, 5 - var6, var3);
            }
        }

        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 2, 1, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 0, 2, 4, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 8, 2, 1, var3);
        this.setBlockState(var1, Blocks.LOG.getDefaultState(), 8, 2, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 8, 2, 3, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 3, 2, 5, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 5, 2, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 6, 2, 5, var3);
        this.setBlockState(var1, Blocks.OAK_FENCE.getDefaultState(), 2, 1, 3, var3);
        this.setBlockState(var1, Blocks.WOODEN_PRESSURE_PLATE.getDefaultState(), 2, 2, 3, var3);
        this.setBlockState(var1, Blocks.PLANKS.getDefaultState(), 1, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(this.getData(Blocks.WOODEN_STAIRS, 3)), 2, 1, 4, var3);
        this.setBlockState(var1, Blocks.WOODEN_STAIRS.stateFromData(this.getData(Blocks.WOODEN_STAIRS, 1)), 1, 1, 3, var3);
        this.fillWithOutline(var1, var3, 5, 0, 1, 7, 0, 3, Blocks.DOUBLE_STONE_SLAB.getDefaultState(), Blocks.DOUBLE_STONE_SLAB.getDefaultState(), false);
        this.setBlockState(var1, Blocks.DOUBLE_STONE_SLAB.getDefaultState(), 6, 1, 1, var3);
        this.setBlockState(var1, Blocks.DOUBLE_STONE_SLAB.getDefaultState(), 6, 1, 2, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 2, 0, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing), 2, 3, 1, var3);
        this.placeDoor(var1, var3, var2, 2, 1, 0, Direction.fromHorizontal(this.getData(Blocks.OAK_DOOR, 1)));
        if (this.getBlockAt(var1, 2, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockAt(var1, 2, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 2, 0, -1, var3);
        }

        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 6, 1, 5, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 6, 2, 5, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.getOpposite()), 6, 3, 4, var3);
        this.placeDoor(var1, var3, var2, 6, 1, 5, Direction.fromHorizontal(this.getData(Blocks.OAK_DOOR, 1)));

        for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.clearBlocksUpwards(var1, var9, 7, var8, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var9, -1, var8, var3);
            }
        }

        this.method_109(var1, var3, 4, 1, 2, 2);
        return true;
    }

    @Override
    protected int method_111(int var1, int var2) {
        return var1 == 0 ? 4 : super.method_111(var1, var2);
    }
}

