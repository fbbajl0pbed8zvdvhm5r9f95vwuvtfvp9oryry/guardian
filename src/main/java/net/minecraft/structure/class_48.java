package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_48 extends class_53 {
    private int field_23063 = -1;

    public class_48(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static class_48 method_103(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 5, 12, 9, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_48(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23063 < 0) {
            this.field_23063 = this.method_113(var1, var3);
            if (this.field_23063 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23063 - this.boundingBox.maxY + 12 - 1, 0);
        }

        this.method_62(var1, var3, 1, 1, 1, 3, 3, 7, 0, 0, false);
        this.method_62(var1, var3, 1, 5, 1, 3, 9, 3, 0, 0, false);
        this.method_62(var1, var3, 1, 0, 0, 3, 0, 8, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 1, 0, 3, 10, 0, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 1, 1, 0, 10, 3, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 4, 1, 1, 4, 10, 3, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 0, 4, 0, 4, 7, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 4, 0, 4, 4, 4, 7, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 1, 8, 3, 4, 8, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 5, 4, 3, 10, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 5, 5, 3, 5, 7, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 9, 0, 4, 9, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 4, 0, 4, 4, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 11, 2, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 11, 2, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 2, 11, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 2, 11, 4, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 1, 1, 6, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 1, 1, 7, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 2, 1, 7, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 3, 1, 6, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 3, 1, 7, var3);
        this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 1, 1, 5, var3);
        this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 2, 1, 6, var3);
        this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 3, 1, 5, var3);
        this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 1), 1, 2, 7, var3);
        this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 0), 3, 2, 7, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 3, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 3, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 6, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 7, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 6, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 7, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 6, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 7, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 6, 4, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 7, 4, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 3, 6, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 3, 6, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 3, 8, var3);
        this.method_56(var1, Block.TORCH.id, 0, 2, 4, 7, var3);
        this.method_56(var1, Block.TORCH.id, 0, 1, 4, 6, var3);
        this.method_56(var1, Block.TORCH.id, 0, 3, 4, 6, var3);
        this.method_56(var1, Block.TORCH.id, 0, 2, 4, 5, var3);
        int var4 = this.method_75(Block.LADDER_BLOCK.id, 4);

        for (int var5 = 1; var5 <= 9; var5++) {
            this.method_56(var1, Block.LADDER_BLOCK.id, var4, 3, var5, 3, var3);
        }

        this.method_56(var1, 0, 0, 2, 1, 0, var3);
        this.method_56(var1, 0, 0, 2, 2, 0, var3);
        this.method_67(var1, var3, var2, 2, 1, 0, this.method_75(Block.WOODEN_DOOR.id, 1));
        if (this.method_57(var1, 2, 0, -1, var3) == 0 && this.method_57(var1, 2, -1, -1, var3) != 0) {
            this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 2, 0, -1, var3);
        }

        for (int var7 = 0; var7 < 9; var7++) {
            for (int var6 = 0; var6 < 5; var6++) {
                this.clearBlocksUpwards(var1, var6, 12, var7, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var6, -1, var7, var3);
            }
        }

        this.method_109(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int method_111(int var1) {
        return 2;
    }
}

