package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_46 extends class_53 {
    private int field_23061 = -1;
    private final boolean field_84;

    public class_46(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
        this.field_84 = var3.nextBoolean();
    }

    public static class_46 method_101(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 5, 6, 5, var6);
        return StructurePiece.getOverlappingPiece(var1, var8) != null ? null : new class_46(var0, var7, var2, var8, var6);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23061 < 0) {
            this.field_23061 = this.method_113(var1, var3);
            if (this.field_23061 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23061 - this.boundingBox.maxY + 6 - 1, 0);
        }

        this.method_62(var1, var3, 0, 0, 0, 4, 0, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 0, 4, 0, 4, 4, 4, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 1, 4, 1, 3, 4, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 1, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 2, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 3, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 1, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 2, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 3, 0, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 1, 4, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 2, 4, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 0, 3, 4, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 1, 4, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 2, 4, var3);
        this.method_56(var1, Block.STONE_BRICKS.id, 0, 4, 3, 4, var3);
        this.method_62(var1, var3, 0, 1, 1, 0, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 4, 1, 1, 4, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 1, 4, 3, 3, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 2, 2, 4, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 4, 2, 2, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 1, 1, 0, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 1, 2, 0, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 1, 3, 0, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 2, 3, 0, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 3, 3, 0, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 3, 2, 0, var3);
        this.method_56(var1, Block.PLANKS.id, 0, 3, 1, 0, var3);
        if (this.method_57(var1, 2, 0, -1, var3) == 0 && this.method_57(var1, 2, -1, -1, var3) != 0) {
            this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 2, 0, -1, var3);
        }

        this.method_62(var1, var3, 1, 1, 1, 3, 3, 3, 0, 0, false);
        if (this.field_84) {
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 0, 5, 0, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 5, 0, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 2, 5, 0, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 3, 5, 0, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 5, 0, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 0, 5, 4, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 1, 5, 4, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 2, 5, 4, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 3, 5, 4, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 5, 4, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 5, 1, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 5, 2, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 4, 5, 3, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 0, 5, 1, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 0, 5, 2, var3);
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, 0, 5, 3, var3);
        }

        if (this.field_84) {
            int var4 = this.method_75(Block.LADDER_BLOCK.id, 3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var4, 3, 1, 3, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var4, 3, 2, 3, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var4, 3, 3, 3, var3);
            this.method_56(var1, Block.LADDER_BLOCK.id, var4, 3, 4, 3, var3);
        }

        this.method_56(var1, Block.TORCH.id, 0, 2, 3, 1, var3);

        for (int var6 = 0; var6 < 5; var6++) {
            for (int var5 = 0; var5 < 5; var5++) {
                this.clearBlocksUpwards(var1, var5, 6, var6, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var5, -1, var6, var3);
            }
        }

        this.method_109(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

