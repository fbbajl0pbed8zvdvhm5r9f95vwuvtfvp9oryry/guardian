package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__LeftTurn extends StrongholdPieces__StrongholdPiece {
    public StrongholdPieces__LeftTurn() {
    }

    public StrongholdPieces__LeftTurn(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        if (this.facing != Direction.NORTH && this.facing != Direction.EAST) {
            this.generatePieceRight((StrongholdPieces__Start)var1, var2, var3, 1, 1);
        } else {
            this.generatePieceLeft((StrongholdPieces__Start)var1, var2, var3, 1, 1);
        }
    }

    public static StrongholdPieces__LeftTurn of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -1, 0, 5, 5, 5, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null ? new StrongholdPieces__LeftTurn(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 4, 4, 4, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 1, 0);
        if (this.facing != Direction.NORTH && this.facing != Direction.EAST) {
            this.fillWithOutline(var1, var3, 4, 1, 1, 4, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        } else {
            this.fillWithOutline(var1, var3, 0, 1, 1, 0, 3, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        return true;
    }
}

