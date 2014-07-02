package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class StrongholdPieces__PlainCorridor extends StrongholdPieces__StrongholdPiece {
    private int steps;

    public StrongholdPieces__PlainCorridor() {
    }

    public StrongholdPieces__PlainCorridor(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
        this.steps = var4 != Direction.NORTH && var4 != Direction.SOUTH ? var3.getSpanX() : var3.getSpanZ();
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putInt("Steps", this.steps);
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.steps = var1.getInt("Steps");
    }

    public static StructureBox findSize(List var0, Random var1, int var2, int var3, int var4, Direction var5) {
        byte var6 = 3;
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -1, -1, 0, 5, 5, 4, var5);
        StructurePiece var8 = StructurePiece.getIntersectingPiece(var0, var7);
        if (var8 == null) {
            return null;
        }

        if (var8.getBounds().minY == var7.minY) {
            for (int var9 = 3; var9 >= 1; var9--) {
                var7 = StructureBox.orient(var2, var3, var4, -1, -1, 0, 5, 5, var9 - 1, var5);
                if (!var8.getBounds().intersects(var7)) {
                    return StructureBox.orient(var2, var3, var4, -1, -1, 0, 5, 5, var9, var5);
                }
            }
        }

        return null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        if (this.bordersOnLiquids(var1, var3)) {
            return false;
        }

        for (int var4 = 0; var4 < this.steps; var4++) {
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 0, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 2, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 3, 0, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 4, 0, var4, var3);

            for (int var5 = 1; var5 <= 3; var5++) {
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 0, var5, var4, var3);
                this.setBlockState(var1, Blocks.AIR.defaultState(), 1, var5, var4, var3);
                this.setBlockState(var1, Blocks.AIR.defaultState(), 2, var5, var4, var3);
                this.setBlockState(var1, Blocks.AIR.defaultState(), 3, var5, var4, var3);
                this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 4, var5, var4, var3);
            }

            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 0, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 1, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 2, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 3, 4, var4, var3);
            this.setBlockState(var1, Blocks.STONE_BRICKS.defaultState(), 4, 4, var4, var3);
        }

        return true;
    }
}

