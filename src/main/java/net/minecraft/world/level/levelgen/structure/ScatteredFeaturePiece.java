package net.minecraft.world.level.levelgen.structure;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;

public abstract class ScatteredFeaturePiece extends StructurePiece {
    protected final int width;
    protected final int height;
    protected final int depth;
    protected int heightPosition = -1;

    protected ScatteredFeaturePiece(StructurePieceType structurePieceType, Random random, int i, int j, int k, int l, int m, int n) {
        super(structurePieceType, 0);
        this.width = l;
        this.height = m;
        this.depth = n;
        this.setOrientation(Direction.Plane.HORIZONTAL.getRandomDirection(random));
        if (this.getOrientation().getAxis() == Direction.Axis.Z) {
            this.boundingBox = new BoundingBox(i, j, k, i + l - 1, j + m - 1, k + n - 1);
        } else {
            this.boundingBox = new BoundingBox(i, j, k, i + n - 1, j + m - 1, k + l - 1);
        }
    }

    protected ScatteredFeaturePiece(StructurePieceType structurePieceType, CompoundTag compoundTag) {
        super(structurePieceType, compoundTag);
        this.width = compoundTag.getInt("Width");
        this.height = compoundTag.getInt("Height");
        this.depth = compoundTag.getInt("Depth");
        this.heightPosition = compoundTag.getInt("HPos");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putInt("Width", this.width);
        compoundTag.putInt("Height", this.height);
        compoundTag.putInt("Depth", this.depth);
        compoundTag.putInt("HPos", this.heightPosition);
    }

    protected boolean updateAverageGroundHeight(LevelAccessor level, BoundingBox bounds, int height) {
        if (this.heightPosition >= 0) {
            return true;
        }

        int i = 0;
        int j = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int k = this.boundingBox.z0; k <= this.boundingBox.z1; k++) {
            for (int l = this.boundingBox.x0; l <= this.boundingBox.x1; l++) {
                mutableBlockPos.set(l, 64, k);
                if (bounds.isInside(mutableBlockPos)) {
                    i += level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos).getY();
                    j++;
                }
            }
        }

        if (j == 0) {
            return false;
        }

        this.heightPosition = i / j;
        this.boundingBox.move(0, this.heightPosition - this.boundingBox.y0 + height, 0);
        return true;
    }
}

