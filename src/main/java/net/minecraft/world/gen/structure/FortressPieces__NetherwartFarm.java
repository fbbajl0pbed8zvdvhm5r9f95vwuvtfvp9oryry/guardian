package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__NetherwartFarm extends FortressPieces__FortressPiece {
    public FortressPieces__NetherwartFarm() {
    }

    public FortressPieces__NetherwartFarm(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 5, 3, true);
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 5, 11, true);
    }

    public static FortressPieces__NetherwartFarm of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -5, -3, 0, 13, 14, 13, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__NetherwartFarm(var6, var1, var7, var5)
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

        for (byte var9 = 3; var9 <= 9; var9 += 2) {
            this.fillWithOutline(var1, var3, 1, 7, var9, 1, 8, var9, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
            this.fillWithOutline(
                var1, var3, 11, 7, var9, 11, 8, var9, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
            );
        }

        int var10 = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 3);

        for (int var5 = 0; var5 <= 6; var5++) {
            int var6 = var5 + 4;

            for (int var7 = 5; var7 <= 7; var7++) {
                this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var10), var7, 5 + var5, var6, var3);
            }

            if (var6 >= 5 && var6 <= 8) {
                this.fillWithOutline(var1, var3, 5, 5, var6, 7, var5 + 4, var6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            } else if (var6 >= 9 && var6 <= 10) {
                this.fillWithOutline(var1, var3, 5, 8, var6, 7, var5 + 4, var6, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            }

            if (var5 >= 1) {
                this.fillWithOutline(var1, var3, 5, 6 + var5, var6, 7, 9 + var5, var6, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            }
        }

        for (int var11 = 5; var11 <= 7; var11++) {
            this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var10), var11, 12, 11, var3);
        }

        this.fillWithOutline(var1, var3, 5, 6, 7, 5, 7, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 7, 6, 7, 7, 7, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 13, 12, 7, 13, 12, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 5, 2, 3, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 5, 9, 3, 5, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 5, 4, 2, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 5, 2, 10, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 5, 9, 10, 5, 10, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 10, 5, 4, 10, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        int var12 = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 0);
        int var13 = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 1);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var13), 4, 5, 2, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var13), 4, 5, 3, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var13), 4, 5, 9, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var13), 4, 5, 10, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var12), 8, 5, 2, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var12), 8, 5, 3, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var12), 8, 5, 9, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var12), 8, 5, 10, var3);
        this.fillWithOutline(var1, var3, 3, 4, 4, 4, 4, 8, Blocks.SOUL_SAND.defaultState(), Blocks.SOUL_SAND.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 4, 4, 9, 4, 8, Blocks.SOUL_SAND.defaultState(), Blocks.SOUL_SAND.defaultState(), false);
        this.fillWithOutline(var1, var3, 3, 5, 4, 4, 5, 8, Blocks.NETHER_WART.defaultState(), Blocks.NETHER_WART.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 5, 4, 9, 5, 8, Blocks.NETHER_WART.defaultState(), Blocks.NETHER_WART.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 2, 0, 8, 2, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 12, 2, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 0, 8, 1, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 0, 9, 8, 1, 12, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 0, 4, 3, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 9, 0, 4, 12, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

        for (int var14 = 4; var14 <= 8; var14++) {
            for (int var8 = 0; var8 <= 2; var8++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var14, -1, var8, var3);
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var14, -1, 12 - var8, var3);
            }
        }

        for (int var15 = 0; var15 <= 2; var15++) {
            for (int var16 = 4; var16 <= 8; var16++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var15, -1, var16, var3);
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), 12 - var15, -1, var16, var3);
            }
        }

        return true;
    }
}

