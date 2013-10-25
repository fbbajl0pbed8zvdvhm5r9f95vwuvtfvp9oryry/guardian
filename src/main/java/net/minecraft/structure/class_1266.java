package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public class class_1266 extends class_1274 {
    public class_1266() {
    }

    public class_1266(int var1, Random var2, BlockBox var3, int var4) {
        super(var1);
        this.field_65 = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        byte var4 = 1;
        if (this.field_65 == 1 || this.field_65 == 2) {
            var4 = 5;
        }

        this.method_4076((class_1278)var1, var2, var3, 0, var4, var3.nextInt(8) > 0);
        this.method_4077((class_1278)var1, var2, var3, 0, var4, var3.nextInt(8) > 0);
    }

    public static class_1266 method_4063(List var0, Random var1, int var2, int var3, int var4, int var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -3, 0, 0, 9, 7, 9, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1266(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.method_62(var1, var3, 0, 0, 0, 8, 1, 8, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 2, 0, 8, 5, 8, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 0, 6, 0, 8, 6, 5, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 0, 2, 0, 2, 5, 0, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 6, 2, 0, 8, 5, 0, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 1, 3, 0, 1, 4, 0, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 7, 3, 0, 7, 4, 0, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 0, 2, 4, 8, 2, 8, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 1, 1, 4, 2, 2, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 6, 1, 4, 7, 2, 4, Blocks.AIR, Blocks.AIR, false);
        this.method_62(var1, var3, 0, 3, 8, 8, 3, 8, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 0, 3, 6, 0, 3, 7, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 8, 3, 6, 8, 3, 7, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 0, 3, 4, 0, 5, 5, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 8, 3, 4, 8, 5, 5, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 1, 3, 5, 2, 5, 5, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 6, 3, 5, 7, 5, 5, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICKS, false);
        this.method_62(var1, var3, 1, 4, 5, 1, 5, 5, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);
        this.method_62(var1, var3, 7, 4, 5, 7, 5, 5, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_FENCE, false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 8; var5++) {
                this.method_72(var1, Blocks.NETHER_BRICKS, 0, var5, -1, var4, var3);
            }
        }

        return true;
    }
}

