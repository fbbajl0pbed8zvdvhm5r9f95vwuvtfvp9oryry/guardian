package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__StraightStairs extends StrongholdPieces__StrongholdPiece {
    public StrongholdPieces__StraightStairs() {
    }

    public StrongholdPieces__StraightStairs(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 1, 1);
    }

    public static StrongholdPieces__StraightStairs of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -7, 0, 5, 11, 8, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__StraightStairs(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 4, 10, 7, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 7, 0);
        this.generateEntrance(var1, var2, var3, StrongholdPieces__StrongholdPiece__EntranceType.OPENING, 1, 1, 7);
        int var4 = this.postProcessBlockMetadata(Blocks.STONE_STAIRS, 2);

        for (int var5 = 0; var5 < 6; var5++) {
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(var4), 1, 6 - var5, 1 + var5, var3);
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(var4), 2, 6 - var5, 1 + var5, var3);
            this.setBlockState(var1, Blocks.STONE_STAIRS.getStateFromMetadata(var4), 3, 6 - var5, 1 + var5, var3);
            if (var5 < 5) {
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 5 - var5, 1 + var5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 2, 5 - var5, 1 + var5, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 3, 5 - var5, 1 + var5, var3);
            }
        }

        return true;
    }
}

