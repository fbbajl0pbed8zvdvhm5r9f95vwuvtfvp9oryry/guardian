package net.minecraft.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1264 extends class_1274 {
    public class_1264() {
    }

    public class_1264(int var1, Random var2, BlockBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.boundingBox = var3;
    }

    @Override
    public void fillOpenings(StructurePiece var1, List var2, Random var3) {
        this.method_4075((class_1278)var1, var2, var3, 1, 3, false);
    }

    public static class_1264 method_4061(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        BlockBox var7 = BlockBox.rotated(var2, var3, var4, -1, -3, 0, 5, 10, 19, var5);
        return method_4072(var7) && StructurePiece.getOverlappingPiece(var0, var7) == null ? new class_1264(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockBox var3) {
        this.fillWithOutline(var1, var3, 0, 3, 0, 4, 4, 18, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 0, 3, 7, 18, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 0, 5, 18, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 5, 0, 4, 5, 18, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 4, 2, 5, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 13, 4, 2, 18, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 1, 3, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 15, 4, 1, 18, Blocks.NETHER_BRICKS.getDefaultState(), Blocks.NETHER_BRICKS.getDefaultState(), false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.fillAirAndLiquidsDownwards(var1, Blocks.NETHER_BRICKS.getDefaultState(), var4, -1, var5, var3);
                this.fillAirAndLiquidsDownwards(var1, Blocks.NETHER_BRICKS.getDefaultState(), var4, -1, 18 - var5, var3);
            }
        }

        this.fillWithOutline(var1, var3, 0, 1, 1, 0, 4, 1, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 3, 4, 0, 4, 4, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 3, 14, 0, 4, 14, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 0, 1, 17, 0, 4, 17, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 1, 4, 4, 1, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 3, 4, 4, 4, 4, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 3, 14, 4, 4, 14, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        this.fillWithOutline(var1, var3, 4, 1, 17, 4, 4, 17, Blocks.NETHER_BRICK_FENCE.getDefaultState(), Blocks.NETHER_BRICK_FENCE.getDefaultState(), false);
        return true;
    }
}

