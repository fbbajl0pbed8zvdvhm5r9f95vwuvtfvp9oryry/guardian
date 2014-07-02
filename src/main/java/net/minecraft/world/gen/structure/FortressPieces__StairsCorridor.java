package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__StairsCorridor extends FortressPieces__FortressPiece {
    public FortressPieces__StairsCorridor() {
    }

    public FortressPieces__StairsCorridor(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 1, 0, true);
    }

    public static FortressPieces__StairsCorridor of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -7, 0, 5, 14, 10, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__StairsCorridor(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        int var4 = this.postProcessBlockMetadata(Blocks.NETHER_BRICK_STAIRS, 2);

        for (int var5 = 0; var5 <= 9; var5++) {
            int var6 = Math.max(1, 7 - var5);
            int var7 = Math.min(Math.max(var6 + 5, 14 - var5), 13);
            int var8 = var5;
            this.fillWithOutline(var1, var3, 0, 0, var8, 4, var6, var8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(var1, var3, 1, var6 + 1, var8, 3, var7 - 1, var8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
            if (var5 <= 6) {
                this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var4), 1, var6 + 1, var8, var3);
                this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var4), 2, var6 + 1, var8, var3);
                this.setBlockState(var1, Blocks.NETHER_BRICK_STAIRS.getStateFromMetadata(var4), 3, var6 + 1, var8, var3);
            }

            this.fillWithOutline(var1, var3, 0, var7, var8, 4, var7, var8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
            this.fillWithOutline(
                var1, var3, 0, var6 + 1, var8, 0, var7 - 1, var8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
            );
            this.fillWithOutline(
                var1, var3, 4, var6 + 1, var8, 4, var7 - 1, var8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false
            );
            if ((var5 & 1) == 0) {
                this.fillWithOutline(
                    var1, var3, 0, var6 + 2, var8, 0, var6 + 3, var8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
                this.fillWithOutline(
                    var1, var3, 4, var6 + 2, var8, 4, var6 + 3, var8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false
                );
            }

            for (int var9 = 0; var9 <= 4; var9++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var9, -1, var8, var3);
            }
        }

        return true;
    }
}

