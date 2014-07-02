package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__FiveWayCrossing extends StrongholdPieces__StrongholdPiece {
    private boolean leftLow;
    private boolean leftHigh;
    private boolean rightLow;
    private boolean rightHigh;

    public StrongholdPieces__FiveWayCrossing() {
    }

    public StrongholdPieces__FiveWayCrossing(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
        this.leftLow = var2.nextBoolean();
        this.leftHigh = var2.nextBoolean();
        this.rightLow = var2.nextBoolean();
        this.rightHigh = var2.nextInt(3) > 0;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("leftLow", this.leftLow);
        var1.putBoolean("leftHigh", this.leftHigh);
        var1.putBoolean("rightLow", this.rightLow);
        var1.putBoolean("rightHigh", this.rightHigh);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.leftLow = var1.getBoolean("leftLow");
        this.leftHigh = var1.getBoolean("leftHigh");
        this.rightLow = var1.getBoolean("rightLow");
        this.rightHigh = var1.getBoolean("rightHigh");
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        int var4 = 3;
        int var5 = 5;
        if (this.facing == Direction.WEST || this.facing == Direction.NORTH) {
            var4 = 8 - var4;
            var5 = 8 - var5;
        }

        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 5, 1);
        if (this.leftLow) {
            this.generatePieceLeft((StrongholdPieces__Start)var1, var2, var3, var4, 1);
        }

        if (this.leftHigh) {
            this.generatePieceLeft((StrongholdPieces__Start)var1, var2, var3, var5, 7);
        }

        if (this.rightLow) {
            this.generatePieceRight((StrongholdPieces__Start)var1, var2, var3, var4, 1);
        }

        if (this.rightHigh) {
            this.generatePieceRight((StrongholdPieces__Start)var1, var2, var3, var5, 7);
        }
    }

    public static StrongholdPieces__FiveWayCrossing of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -4, -3, 0, 10, 9, 11, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__FiveWayCrossing(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 9, 8, 10, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 4, 3, 0);
        if (this.leftLow) {
            this.fillWithOutline(var1, var3, 0, 3, 1, 0, 5, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        if (this.rightLow) {
            this.fillWithOutline(var1, var3, 9, 3, 1, 9, 5, 3, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        if (this.leftHigh) {
            this.fillWithOutline(var1, var3, 0, 5, 7, 0, 7, 9, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        if (this.rightHigh) {
            this.fillWithOutline(var1, var3, 9, 5, 7, 9, 7, 9, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        }

        this.fillWithOutline(var1, var3, 5, 1, 10, 7, 3, 10, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fill(var1, var3, 1, 2, 1, 8, 2, 6, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 4, 1, 5, 4, 4, 9, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 8, 1, 5, 8, 4, 9, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 1, 4, 7, 3, 4, 9, false, var2, StrongholdPieces.m_89238063());
        this.fill(var1, var3, 1, 3, 5, 3, 3, 6, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 1, 3, 4, 3, 3, 4, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 6, 3, 4, 6, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fill(var1, var3, 5, 1, 7, 7, 1, 8, false, var2, StrongholdPieces.m_89238063());
        this.fillWithOutline(var1, var3, 5, 1, 9, 7, 1, 9, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 2, 7, 7, 2, 7, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fillWithOutline(var1, var3, 4, 5, 7, 4, 5, 9, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fillWithOutline(var1, var3, 8, 5, 7, 8, 5, 9, Blocks.STONE_SLAB.defaultState(), Blocks.STONE_SLAB.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 5, 7, 7, 5, 9, Blocks.DOUBLE_STONE_SLAB.defaultState(), Blocks.DOUBLE_STONE_SLAB.defaultState(), false);
        this.setBlockState(var1, Blocks.TORCH.defaultState(), 6, 5, 6, var3);
        return true;
    }
}

