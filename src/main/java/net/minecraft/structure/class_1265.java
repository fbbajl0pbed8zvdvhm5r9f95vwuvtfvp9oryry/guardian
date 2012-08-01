package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1265 extends class_1274 {
    public class_1265(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4075((class_1278)var1, var2, var3, 1, 0, true);
    }

    public static class_1265 method_4062(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -7, 0, 5, 14, 10, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1265(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        int var4 = this.method_75(Block.NETHER_BRICK_STAIRS.id, 2);

        for (int var5 = 0; var5 <= 9; var5++) {
            int var6 = Math.max(1, 7 - var5);
            int var7 = Math.min(Math.max(var6 + 5, 14 - var5), 13);
            int var8 = var5;
            this.method_62(var1, var3, 0, 0, var8, 4, var6, var8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
            this.method_62(var1, var3, 1, var6 + 1, var8, 3, var7 - 1, var8, 0, 0, false);
            if (var5 <= 6) {
                this.method_56(var1, Block.NETHER_BRICK_STAIRS.id, var4, 1, var6 + 1, var8, var3);
                this.method_56(var1, Block.NETHER_BRICK_STAIRS.id, var4, 2, var6 + 1, var8, var3);
                this.method_56(var1, Block.NETHER_BRICK_STAIRS.id, var4, 3, var6 + 1, var8, var3);
            }

            this.method_62(var1, var3, 0, var7, var8, 4, var7, var8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
            this.method_62(var1, var3, 0, var6 + 1, var8, 0, var7 - 1, var8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
            this.method_62(var1, var3, 4, var6 + 1, var8, 4, var7 - 1, var8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
            if ((var5 & 1) == 0) {
                this.method_62(var1, var3, 0, var6 + 2, var8, 0, var6 + 3, var8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
                this.method_62(var1, var3, 4, var6 + 2, var8, 4, var6 + 3, var8, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            }

            for (int var9 = 0; var9 <= 4; var9++) {
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var9, -1, var8, var3);
            }
        }

        return true;
    }
}

