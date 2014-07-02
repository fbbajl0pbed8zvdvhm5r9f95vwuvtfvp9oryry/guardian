package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__RightTurn extends StrongholdPieces__LeftTurn {
    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        if (this.facing != Direction.NORTH && this.facing != Direction.EAST) {
            this.generatePieceLeft((StrongholdPieces__Start)var1, var2, var3, 1, 1);
        } else {
            this.generatePieceRight((StrongholdPieces__Start)var1, var2, var3, 1, 1);
        }
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 4, 4, 4, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 1, 0);
        if (this.facing != Direction.NORTH && this.facing != Direction.EAST) {
            this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        } else {
            this.fillWithOutline(var1, var3, 4, 1, 1, 4, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        return true;
    }
}

