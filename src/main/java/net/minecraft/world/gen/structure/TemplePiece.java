package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.structure.template.StructureManager;

public abstract class TemplePiece extends StructurePiece {
    protected int width;
    protected int height;
    protected int depth;
    protected int hPos = -1;

    public TemplePiece() {
    }

    protected TemplePiece(Random random, int i, int j, int k, int l, int m, int n) {
        super(0);
        this.width = l;
        this.height = m;
        this.depth = n;
        this.setFacing(Direction.Plane.HORIZONTAL.pick(random));
        if (this.getFacing().getAxis() == Direction.Axis.Z) {
            this.bounds = new StructureBox(i, j, k, i + l - 1, j + m - 1, k + n - 1);
        } else {
            this.bounds = new StructureBox(i, j, k, i + n - 1, j + m - 1, k + l - 1);
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("Width", this.width);
        nbtCompound.putInt("Height", this.height);
        nbtCompound.putInt("Depth", this.depth);
        nbtCompound.putInt("HPos", this.hPos);
    }

    @Override
    protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
        this.width = nbtCompound.getInt("Width");
        this.height = nbtCompound.getInt("Height");
        this.depth = nbtCompound.getInt("Depth");
        this.hPos = nbtCompound.getInt("HPos");
    }

    protected boolean updateHPos(WorldAccess worldAccess, StructureBox structureBox, int i) {
        if (this.hPos >= 0) {
            return true;
        }

        int j = 0;
        int k = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = this.bounds.minZ; l <= this.bounds.maxZ; l++) {
            for (int m = this.bounds.minX; m <= this.bounds.maxX; m++) {
                mutable.set(m, 64, l);
                if (structureBox.contains(mutable)) {
                    j += Math.max(
                        worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, mutable).getY(),
                        worldAccess.getChunkSource().getGenerator().getSpawnHeight()
                    );
                    k++;
                }
            }
        }

        if (k == 0) {
            return false;
        }

        this.hPos = j / k;
        this.bounds.move(0, this.hPos - this.bounds.minY + i, 0);
        return true;
    }
}

