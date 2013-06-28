package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_45 extends class_53 {
    private int field_23060 = -1;

    public class_45(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static class_45 method_100(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 7, 11, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_45(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23060 < 0) {
            this.field_23060 = this.method_113(var1, var3);
            if (this.field_23060 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23060 - this.boundingBox.maxY + 7 - 1, 0);
        }

        this.method_62(var1, var3, 1, 1, 1, 7, 4, 4, 0, 0, false);
        this.method_62(var1, var3, 2, 1, 6, 8, 4, 10, 0, 0, false);
        this.method_62(var1, var3, 2, 0, 6, 8, 0, 10, Block.DIRT.id, Block.DIRT.id, false);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 6, 0, 6, var3);
        this.method_62(var1, var3, 2, 1, 6, 2, 1, 10, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
        this.method_62(var1, var3, 8, 1, 6, 8, 1, 10, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
        this.method_62(var1, var3, 3, 1, 10, 7, 1, 10, Block.WOODEN_FENCE.id, Block.WOODEN_FENCE.id, false);
        this.method_62(var1, var3, 1, 0, 1, 7, 0, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 0, 0, 0, 3, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 8, 0, 0, 8, 3, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 0, 0, 7, 1, 0, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 0, 5, 7, 1, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 2, 0, 7, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 2, 5, 7, 3, 5, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 4, 1, 8, 4, 1, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 4, 4, 8, 4, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 5, 2, 8, 5, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_56(var1, Block.PLANKS.id, 0, 0, 4, 2, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 0, 4, 3, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 8, 4, 2, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 8, 4, 3, var3);
        int var4 = this.method_75(Block.WOODEN_STAIRS.id, 3);
        int var5 = this.method_75(Block.WOODEN_STAIRS.id, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.method_56(var1, Block.WOODEN_STAIRS.id, var4, var7, 4 + var6, var6, var3);
                this.method_56(var1, Block.WOODEN_STAIRS.id, var5, var7, 4 + var6, 5 - var6, var3);
            }
        }

        this.method_56(var1, Block.LOG.id, 0, 0, 2, 1, var3);
        this.method_56(var1, Block.LOG.id, 0, 0, 2, 4, var3);
        this.method_56(var1, Block.LOG.id, 0, 8, 2, 1, var3);
        this.method_56(var1, Block.LOG.id, 0, 8, 2, 4, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 3, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 3, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 2, 5, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 3, 2, 5, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 5, 2, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 6, 2, 5, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 2, 1, 3, var3);
        this.method_56(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, 2, 2, 3, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 1, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, this.method_75(Block.WOODEN_STAIRS.id, 3), 2, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, this.method_75(Block.WOODEN_STAIRS.id, 1), 1, 1, 3, var3);
        this.method_62(var1, var3, 5, 0, 1, 7, 0, 3, Block.DOUBLE_STONE_SLAB.id, Block.DOUBLE_STONE_SLAB.id, false);
        this.method_56(var1, Block.DOUBLE_STONE_SLAB.id, 0, 6, 1, 1, var3);
        this.method_56(var1, Block.DOUBLE_STONE_SLAB.id, 0, 6, 1, 2, var3);
        this.method_56(var1, 0, 0, 2, 1, 0, var3);
        this.method_56(var1, 0, 0, 2, 2, 0, var3);
        this.method_56(var1, Block.TORCH.id, 0, 2, 3, 1, var3);
        this.method_67(var1, var3, var2, 2, 1, 0, this.method_75(Block.WOODEN_DOOR.id, 1));
        if (this.method_57(var1, 2, 0, -1, var3) == 0 && this.method_57(var1, 2, -1, -1, var3) != 0) {
            this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 2, 0, -1, var3);
        }

        this.method_56(var1, 0, 0, 6, 1, 5, var3);
        this.method_56(var1, 0, 0, 6, 2, 5, var3);
        this.method_56(var1, Block.TORCH.id, 0, 6, 3, 4, var3);
        this.method_67(var1, var3, var2, 6, 1, 5, this.method_75(Block.WOODEN_DOOR.id, 1));

        for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 9; var9++) {
                this.clearBlocksUpwards(var1, var9, 7, var8, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var9, -1, var8, var3);
            }
        }

        this.method_109(var1, var3, 4, 1, 2, 2);
        return true;
    }

    @Override
    protected int method_111(int var1) {
        return var1 == 0 ? 4 : 0;
    }
}

