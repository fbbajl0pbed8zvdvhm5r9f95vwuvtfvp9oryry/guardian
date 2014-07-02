package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__Prison extends StrongholdPieces__StrongholdPiece {
    public StrongholdPieces__Prison() {
    }

    public StrongholdPieces__Prison(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 1, 1);
    }

    public static StrongholdPieces__Prison of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -1, 0, 9, 5, 11, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null ? new StrongholdPieces__Prison(var6, var1, var7, var5) : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 8, 4, 10, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 1, 0);
        this.fillWithOutline(var1, var3, 1, 1, 10, 3, 3, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fill(var1, var3, 4, 1, 1, 4, 3, 1, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 1, 3, 4, 3, 3, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 1, 7, 4, 3, 7, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 1, 9, 4, 3, 9, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 4, 1, 4, 4, 3, 6, Blocks.IRON_BARS.defaultState(), Blocks.IRON_BARS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 1, 5, 7, 3, 5, Blocks.IRON_BARS.defaultState(), Blocks.IRON_BARS.defaultState(), false);
        this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), 4, 3, 2, var3);
        this.setBlockState(var1, Blocks.IRON_BARS.defaultState(), 4, 3, 8, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.IRON_DOOR, 3)), 4, 1, 2, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.IRON_DOOR, 3) + 8), 4, 2, 2, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.IRON_DOOR, 3)), 4, 1, 8, var3);
        this.setBlockState(var1, Blocks.IRON_DOOR.getStateFromMetadata(this.postProcessBlockMetadata(Blocks.IRON_DOOR, 3) + 8), 4, 2, 8, var3);
        return true;
    }
}

