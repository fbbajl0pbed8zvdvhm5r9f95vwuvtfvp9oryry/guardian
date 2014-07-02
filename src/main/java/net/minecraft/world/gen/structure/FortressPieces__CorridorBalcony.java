package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__CorridorBalcony extends FortressPieces__FortressPiece {
    public FortressPieces__CorridorBalcony() {
    }

    public FortressPieces__CorridorBalcony(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        byte var4 = 1;
        if (this.facing == Direction.WEST || this.facing == Direction.NORTH) {
            var4 = 5;
        }

        this.generatePieceLeft((FortressPieces__Start)var1, var2, var3, 0, var4, var3.nextInt(8) > 0);
        this.generatePieceRight((FortressPieces__Start)var1, var2, var3, 0, var4, var3.nextInt(8) > 0);
    }

    public static FortressPieces__CorridorBalcony of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -3, 0, 0, 9, 7, 9, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__CorridorBalcony(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 0, 0, 8, 1, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 8, 5, 8, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 6, 0, 8, 6, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 2, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 2, 0, 8, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 3, 0, 1, 4, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 7, 3, 0, 7, 4, 0, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 8, 2, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 1, 4, 2, 2, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 1, 4, 7, 2, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 3, 8, 8, 3, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 3, 6, 0, 3, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 3, 6, 8, 3, 7, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 3, 4, 0, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 3, 4, 8, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 3, 5, 2, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 3, 5, 7, 5, 5, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 5, 1, 5, 5, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 7, 4, 5, 7, 5, 5, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);

        for (int var4 = 0; var4 <= 5; var4++) {
            for (int var5 = 0; var5 <= 8; var5++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var5, -1, var4, var3);
            }
        }

        return true;
    }
}

