package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1276 extends class_1274 {
    public class_1276(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4075((class_1278)var1, var2, var3, 2, 0, false);
        this.method_4076((class_1278)var1, var2, var3, 0, 2, false);
        this.method_4077((class_1278)var1, var2, var3, 0, 2, false);
    }

    public static class_1276 method_4080(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -2, 0, 0, 7, 9, 7, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1276(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 0, 0, 6, 1, 6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 0, 6, 7, 6, 0, 0, false);
        this.method_62(var1, var3, 0, 2, 0, 1, 6, 0, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 6, 1, 6, 6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 2, 0, 6, 6, 0, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 5, 2, 6, 6, 6, 6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 0, 0, 6, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 5, 0, 6, 6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 6, 2, 0, 6, 6, 1, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 6, 2, 5, 6, 6, 6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 2, 6, 0, 4, 6, 0, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 2, 5, 0, 4, 5, 0, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 2, 6, 6, 4, 6, 6, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 2, 5, 6, 4, 5, 6, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 0, 6, 2, 0, 6, 4, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 5, 2, 0, 5, 4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 6, 6, 2, 6, 6, 4, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 6, 5, 2, 6, 5, 4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);

        for (int var4 = 0; var4 <= 6; var4++) {
            for (int var5 = 0; var5 <= 6; var5++) {
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var4, -1, var5, var3);
            }
        }

        return true;
    }
}

