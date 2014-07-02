package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__StraightCorridor extends StrongholdPieces__StrongholdPiece {
    private boolean left;
    private boolean right;

    public StrongholdPieces__StraightCorridor() {
    }

    public StrongholdPieces__StraightCorridor(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
        this.left = var2.nextInt(2) == 0;
        this.right = var2.nextInt(2) == 0;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Left", this.left);
        var1.putBoolean("Right", this.right);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.left = var1.getBoolean("Left");
        this.right = var1.getBoolean("Right");
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 1, 1);
        if (this.left) {
            this.generatePieceLeft((StrongholdPieces__Start)var1, var2, var3, 1, 2);
        }

        if (this.right) {
            this.generatePieceRight((StrongholdPieces__Start)var1, var2, var3, 1, 2);
        }
    }

    public static StrongholdPieces__StraightCorridor of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -1, 0, 5, 5, 7, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__StraightCorridor(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 4, 4, 6, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 1, 0);
        this.generateEntrance(var1, var2, var3, StrongholdPieces__StrongholdPiece__EntranceType.OPENING, 1, 1, 6);
        this.setBlockStateWithThreshold(var1, var3, var2, 0.1F, 1, 2, 1, Blocks.TORCH.defaultState());
        this.setBlockStateWithThreshold(var1, var3, var2, 0.1F, 3, 2, 1, Blocks.TORCH.defaultState());
        this.setBlockStateWithThreshold(var1, var3, var2, 0.1F, 1, 2, 5, Blocks.TORCH.defaultState());
        this.setBlockStateWithThreshold(var1, var3, var2, 0.1F, 3, 2, 5, Blocks.TORCH.defaultState());
        if (this.left) {
            this.fillWithOutline(var1, var3, 0, 1, 2, 0, 3, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        if (this.right) {
            this.fillWithOutline(var1, var3, 4, 1, 2, 4, 3, 4, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        return true;
    }
}

