package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__SmallCorridorCrossing extends FortressPieces__FortressPiece {
    public FortressPieces__SmallCorridorCrossing() {
    }

    public FortressPieces__SmallCorridorCrossing(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((FortressPieces__Start)var1, var2, var3, 1, 0, true);
        this.generatePieceLeft((FortressPieces__Start)var1, var2, var3, 0, 1, true);
        this.generatePieceRight((FortressPieces__Start)var1, var2, var3, 0, 1, true);
    }

    public static FortressPieces__SmallCorridorCrossing of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, 0, 0, 5, 7, 5, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new FortressPieces__SmallCorridorCrossing(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 0, 0, 4, 1, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 4, 5, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 0, 0, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 2, 0, 4, 5, 0, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 2, 4, 0, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 2, 4, 4, 5, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 6, 0, 4, 6, 4, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);

        for (int var4 = 0; var4 <= 4; var4++) {
            for (int var5 = 0; var5 <= 4; var5++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var4, -1, var5, var3);
            }
        }

        return true;
    }
}

