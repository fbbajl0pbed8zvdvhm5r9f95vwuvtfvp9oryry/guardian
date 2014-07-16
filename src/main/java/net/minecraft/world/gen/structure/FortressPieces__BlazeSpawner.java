package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FortressPieces__BlazeSpawner extends FortressPieces__FortressPiece {
    private boolean shouldGenerateMobSpawner;

    public FortressPieces__BlazeSpawner() {
    }

    public FortressPieces__BlazeSpawner(int var1, Random var2, StructureBox var3, Direction var4) {
        super(var1);
        this.facing = var4;
        this.bounds = var3;
    }

    @Override
    protected void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.shouldGenerateMobSpawner = var1.getBoolean("Mob");
    }

    @Override
    protected void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putBoolean("Mob", this.shouldGenerateMobSpawner);
    }

    public static FortressPieces__BlazeSpawner of(List var0, Random var1, int var2, int var3, int var4, int var5, Direction var6) {
        StructureBox var7 = StructureBox.orient(var2, var3, var4, -2, 0, 0, 7, 8, 9, var6);
        return isValidBounds(var7) && StructurePiece.getIntersectingPiece(var0, var7) == null ? new FortressPieces__BlazeSpawner(var5, var1, var7, var6) : null;
    }

    @Override
    public boolean postProcess(World var1, Random var2, StructureBox var3) {
        this.fillWithOutline(var1, var3, 0, 2, 0, 6, 7, 7, Blocks.AIR.defaultState(), Blocks.AIR.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 0, 0, 5, 1, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 1, 5, 2, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 3, 2, 5, 3, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 4, 3, 5, 4, 7, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 2, 0, 1, 4, 2, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 2, 0, 5, 4, 2, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 2, 1, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 5, 5, 2, 5, 5, 3, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 0, 5, 3, 0, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 5, 3, 6, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 5, 8, 5, 5, 8, Blocks.NETHER_BRICKS.defaultState(), Blocks.NETHER_BRICKS.defaultState(), false);
        this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 1, 6, 3, var3);
        this.setBlockState(var1, Blocks.NETHER_BRICK_FENCE.defaultState(), 5, 6, 3, var3);
        this.fillWithOutline(var1, var3, 0, 6, 3, 0, 6, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 6, 6, 3, 6, 6, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 1, 6, 8, 5, 7, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        this.fillWithOutline(var1, var3, 2, 8, 8, 4, 8, 8, Blocks.NETHER_BRICK_FENCE.defaultState(), Blocks.NETHER_BRICK_FENCE.defaultState(), false);
        if (!this.shouldGenerateMobSpawner) {
            BlockPos var4 = new BlockPos(this.transformX(3, 5), this.transformY(5), this.transformZ(3, 5));
            if (var3.contains(var4)) {
                this.shouldGenerateMobSpawner = true;
                var1.setBlockState(var4, Blocks.MOB_SPAWNER.defaultState(), 2);
                BlockEntity var5 = var1.getBlockEntity(var4);
                if (var5 instanceof MobSpawnerBlockEntity) {
                    ((MobSpawnerBlockEntity)var5).getSpawner().setType("Blaze");
                }
            }
        }

        for (int var6 = 0; var6 <= 6; var6++) {
            for (int var7 = 0; var7 <= 6; var7++) {
                this.fillColumnDown(var1, Blocks.NETHER_BRICKS.defaultState(), var6, -1, var7, var3);
            }
        }

        return true;
    }
}

