package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneSlabBlock__Variant;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class StrongholdPieces__SpiralStaircase extends StrongholdPieces__StrongholdPiece {
    private boolean isSource;

    public StrongholdPieces__SpiralStaircase() {
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public StrongholdPieces__SpiralStaircase(int var1, Random var2, int var3, int var4) {
        super(var1);
        this.isSource = true;
        this.facing = Direction__Plane.HORIZONTAL.pick(var2);
        this.entranceType = StrongholdPieces__StrongholdPiece__EntranceType.OPENING;
        switch (this.facing) {
            case NORTH:
            case SOUTH:
                this.bounds = new StructureBox(var3, 64, var4, var3 + 5 - 1, 74, var4 + 5 - 1);
                break;
            default:
                this.bounds = new StructureBox(var3, 64, var4, var3 + 5 - 1, 74, var4 + 5 - 1);
        }
    }

    public StrongholdPieces__SpiralStaircase(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.isSource = false;
        this.facing = var4;
        this.entranceType = this.pickEntranceType(var2);
        this.bounds = var3;
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Source", this.isSource);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.isSource = var1.getBoolean("Source");
    }

    @Override
    public void addChildren(StructurePiece var1, List var2, Random var3) {
        if (this.isSource) {
            StrongholdPieces.setType(StrongholdPieces__FiveWayCrossing.class);
        }

        this.generatePieceForward((StrongholdPieces__Start)var1, var2, var3, 1, 1);
    }

    public static StrongholdPieces__SpiralStaircase of(List var0, Random var1, int var2, int var3, int var4, Direction var5, int var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -7, 0, 5, 11, 5, var5);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null
            ? new StrongholdPieces__SpiralStaircase(var6, var1, var7, var5)
            : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        this.fill(var1, var3, 0, 0, 0, 4, 10, 4, true, var2, StrongholdPieces.m_89238063());
        this.generateEntrance(var1, var2, var3, this.entranceType, 1, 7, 0);
        this.generateEntrance(var1, var2, var3, StrongholdPieces__StrongholdPiece__EntranceType.OPENING, 1, 1, 4);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 2, 6, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 5, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.STONE.getId()), 1, 6, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 5, 2, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 4, 3, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.STONE.getId()), 1, 5, 3, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 2, 4, 3, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 3, 3, 3, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.STONE.getId()), 3, 4, 3, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 3, 3, 2, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 3, 2, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.STONE.getId()), 3, 3, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 2, 2, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 1, 1, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.STONE.getId()), 1, 2, 1, var3);
        this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 1, 2, var3);
        this.setBlockState(var1, Blocks.STONE_SLAB.getStateFromMetadata(StoneSlabBlock__Variant.STONE.getId()), 1, 1, 3, var3);
        return true;
    }
}

