package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_47 extends class_53 {
    private int field_23062 = -1;
    private final boolean field_86;
    private final int field_87;

    public class_47(class_50 var1, int var2, Random var3, BlockBox var4, int var5) {
        super(var1, var2);
        this.field_65 = var5;
        this.boundingBox = var4;
        this.field_86 = var3.nextBoolean();
        this.field_87 = var3.nextInt(3);
    }

    public static class_47 method_102(class_50 var0, List var1, Random var2, int var3, int var4, int var5, int var6, int var7) {
        BlockBox var8 = BlockBox.rotated(var3, var4, var5, 0, 0, 0, 4, 6, 5, var6);
        return method_110(var8) && StructurePiece.getOverlappingPiece(var1, var8) == null ? new class_47(var0, var7, var2, var8, var6) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        if (this.field_23062 < 0) {
            this.field_23062 = this.method_113(var1, var3);
            if (this.field_23062 < 0) {
                return true;
            }

            this.boundingBox.move(0, this.field_23062 - this.boundingBox.maxY + 6 - 1, 0);
        }

        this.method_62(var1, var3, 1, 1, 1, 3, 5, 4, 0, 0, false);
        this.method_62(var1, var3, 0, 0, 0, 3, 0, 4, Block.STONE_BRICKS.id, Block.STONE_BRICKS.id, false);
        this.method_62(var1, var3, 1, 0, 1, 2, 0, 3, Block.DIRT.id, Block.DIRT.id, false);
        if (this.field_86) {
            this.method_62(var1, var3, 1, 4, 1, 2, 4, 3, Block.LOG.id, Block.LOG.id, false);
        } else {
            this.method_62(var1, var3, 1, 5, 1, 2, 5, 3, Block.LOG.id, Block.LOG.id, false);
        }

        this.method_56(var1, Block.LOG.id, 0, 1, 4, 0, var3);
        this.method_56(var1, Block.LOG.id, 0, 2, 4, 0, var3);
        this.method_56(var1, Block.LOG.id, 0, 1, 4, 4, var3);
        this.method_56(var1, Block.LOG.id, 0, 2, 4, 4, var3);
        this.method_56(var1, Block.LOG.id, 0, 0, 4, 1, var3);
        this.method_56(var1, Block.LOG.id, 0, 0, 4, 2, var3);
        this.method_56(var1, Block.LOG.id, 0, 0, 4, 3, var3);
        this.method_56(var1, Block.LOG.id, 0, 3, 4, 1, var3);
        this.method_56(var1, Block.LOG.id, 0, 3, 4, 2, var3);
        this.method_56(var1, Block.LOG.id, 0, 3, 4, 3, var3);
        this.method_62(var1, var3, 0, 1, 0, 0, 3, 0, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 3, 1, 0, 3, 3, 0, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 0, 1, 4, 0, 3, 4, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 3, 1, 4, 3, 3, 4, Block.LOG.id, Block.LOG.id, false);
        this.method_62(var1, var3, 0, 1, 1, 0, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 3, 1, 1, 3, 3, 3, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 1, 0, 2, 3, 0, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_62(var1, var3, 1, 1, 4, 2, 3, 4, Block.PLANKS.id, Block.PLANKS.id, false);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 0, 2, 2, var3);
        this.method_56(var1, Block.GLASS_PANE.id, 0, 3, 2, 2, var3);
        if (this.field_87 > 0) {
            this.method_56(var1, Block.WOODEN_FENCE.id, 0, this.field_87, 1, 3, var3);
            this.method_56(var1, Block.WOODEN_PRESSURE_PLATE.id, 0, this.field_87, 2, 3, var3);
        }

        this.method_56(var1, 0, 0, 1, 1, 0, var3);
        this.method_56(var1, 0, 0, 1, 2, 0, var3);
        this.method_67(var1, var3, var2, 1, 1, 0, this.method_75(Block.WOODEN_DOOR.id, 1));
        if (this.method_57(var1, 1, 0, -1, var3) == 0 && this.method_57(var1, 1, -1, -1, var3) != 0) {
            this.method_56(var1, Block.STONE_STAIRS.id, this.method_75(Block.STONE_STAIRS.id, 3), 1, 0, -1, var3);
        }

        for (int var4 = 0; var4 < 5; var4++) {
            for (int var5 = 0; var5 < 4; var5++) {
                this.clearBlocksUpwards(var1, var5, 6, var4, var3);
                this.method_72(var1, Block.STONE_BRICKS.id, 0, var5, -1, var4, var3);
            }
        }

        this.method_109(var1, var3, 1, 1, 2, 1);
        return true;
    }
}

