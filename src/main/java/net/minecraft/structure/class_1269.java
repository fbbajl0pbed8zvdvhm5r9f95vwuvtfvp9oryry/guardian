package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1269 extends class_1274 {
    public class_1269(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4076((class_1278)var1, var2, var3, 0, 1, true);
    }

    public static class_1269 method_4066(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1269(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 0, 0, 4, 1, 4, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 0, 4, 5, 4, 0, 0, false);
        this.method_62(var1, var3, 4, 2, 0, 4, 5, 4, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 4, 3, 1, 4, 4, 1, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 4, 3, 3, 4, 4, 3, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICK_FENCE.id, false);
        this.method_62(var1, var3, 0, 2, 0, 0, 5, 0, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 2, 4, 3, 5, 4, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 1, 3, 4, 1, 4, 4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 3, 3, 4, 3, 4, 4, Block.NETHER_BRICK_FENCE.id, Block.NETHER_BRICKS.id, false);
        this.method_62(var1, var3, 0, 6, 0, 4, 6, 4, Block.NETHER_BRICKS.id, Block.NETHER_BRICKS.id, false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
                this.method_72(var1, Block.NETHER_BRICKS.id, 0, var4, -1, var5, var3);
            }
        }

        return true;
    }
}

