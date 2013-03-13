package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1267 extends class_1274 {
    public class_1267(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4075((class_1278)var1, var2, var3, 5, 3, true);
    }

    public static class_1267 method_4064(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -5, -3, 0, 13, 14, 13, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1267(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 3, 0, 12, 4, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 5, 0, 12, 13, 12, 0, 0, false);
        this.method_62(var1, var3, 0, 5, 0, 1, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 11, 5, 0, 12, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 2, 5, 11, 4, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 8, 5, 11, 10, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 9, 11, 7, 12, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 2, 5, 0, 4, 12, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 8, 5, 0, 10, 12, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 9, 0, 7, 12, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 2, 11, 2, 10, 12, 10, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 8, 0, 7, 8, 0, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);

        for (byte var4 = 1; var4 <= 11; var4 += 2) {
            this.method_62(var1, var3, var4, 10, 0, var4, 11, 0, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.method_62(var1, var3, var4, 10, 12, var4, 11, 12, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.method_62(var1, var3, 0, 10, var4, 0, 11, var4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.method_62(var1, var3, 12, 10, var4, 12, 11, var4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.method_56(var1, Block.NETHER_BRICKS.id, 0, var4, 13, 0, var3);
            this.method_56(var1, Block.NETHER_BRICKS.id, 0, var4, 13, 12, var3);
            this.method_56(var1, Block.NETHER_BRICKS.id, 0, 0, 13, var4, var3);
            this.method_56(var1, Block.NETHER_BRICKS.id, 0, 12, 13, var4, var3);
            this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, var4 + 1, 13, 0, var3);
            this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, var4 + 1, 13, 12, var3);
            this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, var4 + 1, var3);
            this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 12, 13, var4 + 1, var3);
        }

        this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, 0, var3);
        this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, 12, var3);
        this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 0, 13, 0, var3);
        this.method_56(var1, Block.NETHER_BRICK_FENCE.id, 0, 12, 13, 0, var3);

        for (byte var7 = 3; var7 <= 9; var7 += 2) {
            this.method_62(var1, var3, 1, 7, var7, 1, 8, var7, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
            this.method_62(var1, var3, 11, 7, var7, 11, 8, var7, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        }

        this.method_62(var1, var3, 4, 2, 0, 8, 2, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 4, 12, 2, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 4, 0, 0, 8, 1, 3, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 4, 0, 9, 8, 1, 12, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 0, 4, 3, 1, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 9, 0, 4, 12, 1, 8, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);

        for (int var8 = 4; var8 <= 8; var8++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var8, -1, var5, var3);
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var8, -1, 12 - var5, var3);
            }
        }

        for (int var9 = 0; var9 <= 2; var9++) {
            for (int var11 = 4; var11 <= 8; var11++) {
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var9, -1, var11, var3);
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, 12 - var9, -1, var11, var3);
            }
        }

        this.method_62(var1, var3, 5, 5, 5, 7, 5, 7, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 6, 1, 6, 6, 4, 6, 0, 0, false);
        this.method_56(var1, Block.NETHER_BRICKS.id, 0, 6, 0, 6, var3);
        this.method_56(var1, Block.FLOWING_LAVA.id, 0, 6, 5, 6, var3);
        int var10 = this.applyXTransform(6, 6);
        int var12 = this.applyYTransform(5);
        int var6 = this.applyZTransform(6, 6);
        if (var3.intersects(var10, var12, var6)) {
            var1.immediateUpdates = true;
            Block.BLOCKS[Block.FLOWING_LAVA.id].onTick(var1, var10, var12, var6, var2);
            var1.immediateUpdates = false;
        }

        return true;
    }
}

