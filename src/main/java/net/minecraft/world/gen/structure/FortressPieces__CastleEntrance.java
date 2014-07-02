package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__CastleEntrance extends FortressPieces__FortressPiece {
    public FortressPieces__CastleEntrance() {
    }

    public FortressPieces__CastleEntrance(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 5, 3, true);
    }

    public static FortressPieces__CastleEntrance of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -5, -3, 0, 13, 14, 13, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__CastleEntrance(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 3, 0, 12, 4, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 12, 13, 12, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 0, 1, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 11, 5, 0, 12, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 5, 11, 4, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 5, 11, 10, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 9, 11, 7, 12, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 5, 0, 4, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 5, 0, 10, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 9, 0, 7, 12, 1, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 11, 2, 10, 12, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 8, 0, 7, 8, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);

        for (byte var4 = 1; var4 <= 11; var4 += 2) {
            this.fillWithOutline(
                var1, var3, var4, 10, 0, var4, 11, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                var1, var3, var4, 10, 12, var4, 11, 12, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                var1, var3, 0, 10, var4, 0, 11, var4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.fillWithOutline(
                var1, var3, 12, 10, var4, 12, 11, var4, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
            this.setBlockState(var1, Blocks.NETHER_BRICKS.defaultState(), var4, 13, 0, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICKS.defaultState(), var4, 13, 12, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICKS.defaultState(), 0, 13, var4, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICKS.defaultState(), 12, 13, var4, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), var4 + 1, 13, 0, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), var4 + 1, 13, 12, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, var4 + 1, var3);
            this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 12, 13, var4 + 1, var3);
        }

        this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 0, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 12, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 0, 13, 0, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 12, 13, 0, var3);

        for (byte var6 = 3; var6 <= 9; var6 += 2) {
            this.fillWithOutline(var1, var3, 1, 7, var6, 1, 8, var6, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
            this.fillWithOutline(
                var1, var3, 11, 7, var6, 11, 8, var6, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
        }

        this.fillWithOutline(var1, var3, 4, 2, 0, 8, 2, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 12, 2, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 0, 8, 1, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 9, 8, 1, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 4, 3, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 0, 4, 12, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

        for (int var7 = 4; var7 <= 8; var7++) {
            for (int var5 = 0; var5 <= 2; var5++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var7, -1, var5, var3);
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var7, -1, 12 - var5, var3);
            }
        }

        for (int var8 = 0; var8 <= 2; var8++) {
            for (int var10 = 4; var10 <= 8; var10++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var8, -1, var10, var3);
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), 12 - var8, -1, var10, var3);
            }
        }

        this.fillWithOutline(var1, var3, 5, 5, 5, 7, 5, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 1, 6, 6, 4, 6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.setBlockState(var1, Blocks.NETHER_BRICKS.defaultState(), 6, 0, 6, var3);
        this.setBlockState(var1, Blocks.FLOWING_LAVA.defaultState(), 6, 5, 6, var3);
        BlockPos var9 = new BlockPos(this.transformX(6, 6), this.transformY(5), this.transformZ(6, 6));
        if (var3.contains(var9)) {
            var1.tickBlockNow(Blocks.FLOWING_LAVA, var9, var2);
        }

        return true;
    }
}

