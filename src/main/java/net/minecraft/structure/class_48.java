package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_48 extends class_53 {
    public class_48() {
    }

    public class_48(class_50 var1, int var2, Random var3, BlockBox var4, Direction var5) {
        super(var1, var2);
        this.facing = var5;
        this.boundingBox = var4;
    }

    public static class_48 method_103(class_50 var0, List var1, Random var2, int var3, int var4, int var5, Direction var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 5, 12, 9, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_48(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_6249 < 0) {
            this.field_6249 = this.method_113(var1, var3);
            if (this.field_6249 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_6249 - this.boundingBox.maxY + 12 - 1, 0);
        }

        this.fillWithOutline(var1, var3, 1, 1, 1, 3, 3, 7, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 1, 3, 9, 3, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 3, 0, 8, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 0, 3, 10, 0, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 10, 3, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 1, 4, 10, 3, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 4, 0, 4, 7, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 4, 4, 4, 7, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 8, 3, 4, 8, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 4, 3, 10, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 5, 3, 5, 7, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 9, 0, 4, 9, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 4, 0, 4, 4, 4, Blocks.COBBLESTONE.getDefaultState(), Blocks.COBBLESTONE.getDefaultState(), false);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 0, 11, 2, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 4, 11, 2, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 2, 11, 0, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 2, 11, 4, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 1, 1, 6, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 1, 1, 7, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 2, 1, 7, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 3, 1, 6, var3);
        this.setBlockState(var1, Blocks.COBBLESTONE.getDefaultState(), 3, 1, 7, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 1, 1, 5, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 2, 1, 6, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 3, 1, 5, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 1)), 1, 2, 7, var3);
        this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 0)), 3, 2, 7, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 2, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 3, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 6, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 7, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 6, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 7, 2, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 6, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 7, 0, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 6, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 7, 4, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 0, 3, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 4, 3, 6, var3);
        this.setBlockState(var1, Blocks.GLASS_PANE.getDefaultState(), 2, 3, 8, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.getOpposite()), 2, 4, 7, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.rotateYClockwise()), 1, 4, 6, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing.rotateYCounterclockwise()), 3, 4, 6, var3);
        this.setBlockState(var1, Blocks.TORCH.getDefaultState().with(TorchBlock.FACING, this.facing), 2, 4, 5, var3);
        int var4 = this.getData(Blocks.LADDER, 4);

        for (int var5 = 1; var5 <= 9; var5++) {
            this.setBlockState(var1, Blocks.LADDER.stateFromData(var4), 3, var5, 3, var3);
        }

        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 1, 0, var3);
        this.setBlockState(var1, Blocks.AIR.getDefaultState(), 2, 2, 0, var3);
        this.placeDoor(var1, var3, var2, 2, 1, 0, Direction.fromHorizontal(this.getData(Blocks.OAK_DOOR, 1)));
        if (this.getBlockAt(var1, 2, 0, -1, var3).getBlock().getMaterial() == Material.AIR
            && this.getBlockAt(var1, 2, -1, -1, var3).getBlock().getMaterial() != Material.AIR) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.stateFromData(this.getData(Blocks.STONE_STAIRS, 3)), 2, 0, -1, var3);
        }

        for (int var7 = 0; var7 < 9; var7++) {
            for (int var6 = 0; var6 < 5; var6++) {
                this.clearBlocksUpwards(var1, var6, 12, var7, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.COBBLESTONE.getDefaultState(), var6, -1, var7, var3);
            }
        }

        this.method_109(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int method_111(int var1, int var2) {
        return 2;
    }
}

