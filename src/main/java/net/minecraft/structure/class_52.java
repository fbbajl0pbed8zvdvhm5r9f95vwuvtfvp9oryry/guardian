package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_52 extends class_53 {
    private int field_23065 = -1;

    public class_52(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
    }

    public static class_52 method_107(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 9, 7, 12, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_52(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23065 < 0) {
            this.field_23065 = this.method_113(var1, var3);
            if (this.field_23065 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23065 - this.boundingBox.maxY + 7 - 1, 0);
        }

        this.method_62(var1, var3, 1, 1, 1, 7, 4, 4, 0, 0, false);
        this.method_62(var1, var3, 2, 1, 6, 8, 4, 10, 0, 0, false);
        this.method_62(var1, var3, 2, 0, 5, 8, 0, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 0, 1, 7, 0, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 0, 0, 0, 3, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 8, 0, 0, 8, 3, 10, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 0, 0, 7, 2, 0, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 0, 5, 2, 1, 5, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 2, 0, 6, 2, 3, 10, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 3, 0, 10, 7, 3, 10, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 2, 0, 7, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 2, 5, 2, 3, 5, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 4, 1, 8, 4, 1, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 4, 4, 3, 4, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 0, 5, 2, 8, 5, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_56(var1, Block.PLANKS.id, 0, 0, 4, 2, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 0, 4, 3, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 8, 4, 2, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 8, 4, 3, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 8, 4, 4, var3);
        int var4 = this.method_75(Block.WOODEN_STAIRS.id, 3);
        int var5 = this.method_75(Block.WOODEN_STAIRS.id, 2);

        for (int var6 = -1; var6 <= 2; var6++) {
            for (int var7 = 0; var7 <= 8; var7++) {
                this.method_56(var1, Block.WOODEN_STAIRS.id, var4, var7, 4 + var6, var6, var3);
                if ((var6 > -1 || var7 <= 1) && (var6 > 0 || var7 <= 3) && (var6 > 1 || var7 <= 4 || var7 >= 6)) {
                    this.method_56(var1, Block.WOODEN_STAIRS.id, var5, var7, 4 + var6, 5 - var6, var3);
                }
            }
        }

        this.method_62(var1, var3, 3, 4, 5, 3, 4, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 7, 4, 2, 7, 4, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 4, 5, 4, 4, 5, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 6, 5, 4, 6, 5, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 5, 6, 3, 5, 6, 10, Block.PLANKS.id, Block.PLANKS.id, false);
        int var10 = this.method_75(Block.WOODEN_STAIRS.id, 0);

        for (int var11 = 4; var11 >= 1; var11--) {
            this.method_56(var1, Block.PLANKS.id, 0, var11, 2 + var11, 7 - var11, var3);

            for (int var8 = 8 - var11; var8 <= 10; var8++) {
                this.method_56(var1, Block.WOODEN_STAIRS.id, var10, var11, 2 + var11, var8, var3);
            }
        }

        int var12 = this.method_75(Block.WOODEN_STAIRS.id, 1);
        this.method_56(var1, Block.PLANKS.id, 0, 6, 6, 3, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 7, 5, 4, var3);
        this.method_56(var1, Block.WOODEN_STAIRS.id, var12, 6, 6, 4, var3);

        for (int var13 = 6; var13 <= 8; var13++) {
            for (int var9 = 5; var9 <= 10; var9++) {
                this.method_56(var1, Block.WOODEN_STAIRS.id, var12, var13, 12 - var13, var9, var3);
            }
        }

        this.method_56(var1, Block.LOG.id, 0, 0, 2, 1, var3);
        this.method_56(var1, Block.LOG.id, 0, 0, 2, 4, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 3, var3);
        this.method_56(var1, Block.LOG.id, 0, 4, 2, 0, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 5, 2, 0, var3);
        this.method_56(var1, Block.LOG.id, 0, 6, 2, 0, var3);
        this.method_56(var1, Block.LOG.id, 0, 8, 2, 1, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 3, var3);
        this.method_56(var1, Block.LOG.id, 0, 8, 2, 4, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 8, 2, 5, var3);
        this.method_56(var1, Block.LOG.id, 0, 8, 2, 6, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 7, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 8, 2, 8, var3);
        this.method_56(var1, Block.LOG.id, 0, 8, 2, 9, var3);
        this.method_56(var1, Block.LOG.id, 0, 2, 2, 6, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 2, 7, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 2, 8, var3);
        this.method_56(var1, Block.LOG.id, 0, 2, 2, 9, var3);
        this.method_56(var1, Block.LOG.id, 0, 4, 4, 10, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 5, 4, 10, var3);
        this.method_56(var1, Block.LOG.id, 0, 6, 4, 10, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 5, 5, 10, var3);
        this.method_56(var1, 0, 0, 2, 1, 0, var3);
        this.method_56(var1, 0, 0, 2, 2, 0, var3);
        this.method_56(var1, Block.TORCH.id, 0, 2, 3, 1, var3);
        this.method_67(var1, var3, var2, 2, 1, 0, this.method_75(Block.WOODEN_DOOR.id, 1));
        this.method_62(var1, var3, 1, 0, -1, 3, 2, -1, 0, 0, false);
        if (this.method_57(var1, 2, 0, -1, var3) == 0 && this.method_57(var1, 2, -1, -1, var3) != 0) {
            this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 2, 0, -1, var3);
        }

        for (int var14 = 0; var14 < 5; var14++) {
            for (int var16 = 0; var16 < 9; var16++) {
                this.clearBlocksUpwards(var1, var16, 7, var14, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var16, -1, var14, var3);
            }
        }

        for (int var15 = 5; var15 < 11; var15++) {
            for (int var17 = 2; var17 < 9; var17++) {
                this.clearBlocksUpwards(var1, var17, 7, var15, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var17, -1, var15, var3);
            }
        }

        this.method_109(var1, var3, 4, 1, 2, 2);
        return true;
    }
}

