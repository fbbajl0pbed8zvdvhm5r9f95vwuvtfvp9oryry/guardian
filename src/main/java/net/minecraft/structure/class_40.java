package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_40 extends class_53 {
    private int field_23056 = -1;

    public class_40(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static class_40 method_94(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 9, 6, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_40(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23056 < 0) {
            this.field_23056 = this.method_113(var1, var3);
            if (this.field_23056 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23056 - this.boundingBox.maxY + 9 - 1, 0);
        }

        this.method_62(var1, var3, 1, 1, 1, 7, 5, 4, 0, 0, false);
        this.method_62(var1, var3, 0, 0, 0, 8, 0, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 5, 0, 8, 5, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 6, 1, 8, 6, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 7, 2, 8, 7, 3, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        int var4 = this.method_75(Block.WOODEN_STAIRS.id, 3);
        int var5 = this.method_75(Block.WOODEN_STAIRS.id, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.method_56(var1, Block.WOODEN_STAIRS.id, var4, var7, 6 + var6, var6, var3);
                this.method_56(var1, Block.WOODEN_STAIRS.id, var5, var7, 6 + var6, 5 - var6, var3);
            }
        }

        this.method_62(var1, var3, 0, 1, 0, 0, 1, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 1, 5, 8, 1, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 8, 1, 0, 8, 1, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 2, 1, 0, 7, 1, 0, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 0, 0, 4, 0, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 5, 0, 4, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 8, 2, 5, 8, 4, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 8, 2, 0, 8, 4, 0, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 1, 0, 4, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 2, 5, 7, 4, 5, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 8, 2, 1, 8, 4, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 2, 0, 7, 4, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 2, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 5, 2, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 6, 2, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 3, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 5, 3, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 6, 3, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 3, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 3, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 3, 3, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 3, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 3, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 3, 3, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 2, 5, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 3, 2, 5, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 5, 2, 5, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 6, 2, 5, var3);
        this.method_62(var1, var3, 1, 4, 1, 7, 4, 1, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 4, 4, 7, 4, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 3, 4, 7, 3, 4, Block.BOOKSHELF.id, Block.BOOKSHELF.id, false);
        this.method_56(var1, Block.PLANKS.id, 0, 7, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, this.method_75(Block.WOODEN_STAIRS.id, 0), 7, 1, 3, var3);
        int var9 = this.method_75(Block.WOODEN_STAIRS.id, 3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, var9, 6, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, var9, 5, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, var9, 4, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, var9, 3, 1, 4, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 6, 1, 3, var3);
        this.method_56(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, 6, 2, 3, var3);
        this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 1, 3, var3);
        this.method_56(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, 4, 2, 3, var3);
        this.method_56(var1, Block.CRAFTING_TABLE.id, 0, 7, 1, 1, var3);
        this.method_56(var1, 0, 0, 1, 1, 0, var3);
        this.method_56(var1, 0, 0, 1, 2, 0, var3);
        this.method_67(var1, var3, var2, 1, 1, 0, this.method_75(Block.WOODEN_DOOR.id, 1));
        if (this.method_57(var1, 1, 0, -1, var3) == 0 && this.method_57(var1, 1, -1, -1, var3) != 0) {
            this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 1, 0, -1, var3);
        }

        for (int var10 = 0; var10 < 6; var10++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.clearBlocksUpwards(var1, var8, 9, var10, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var8, -1, var10, var3);
            }
        }

        this.method_109(var1, var3, 2, 1, 2, 1);
        return true;
    }

    @Override
    protected int method_111(int var1) {
        return 1;
    }
}

