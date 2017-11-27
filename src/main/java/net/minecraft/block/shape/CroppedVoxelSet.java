package net.minecraft.block.shape;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
final class CroppedVoxelSet extends VoxelSet {
    private final VoxelSet parent;
    final int minX;
    final int minY;
    final int minZ;
    final int maxX;
    final int maxY;
    final int maxZ;

    public CroppedVoxelSet(VoxelSet voxelSet, int i, int j, int k, int l, int m, int n) {
        super(l - i, m - j, n - k);
        this.parent = voxelSet;
        this.minX = i;
        this.minY = j;
        this.minZ = k;
        this.maxX = l;
        this.maxY = m;
        this.maxZ = n;
    }

    @Override
    public boolean contains(int i, int j, int k) {
        return this.parent.contains(this.minX + i, this.minY + j, this.minZ + k);
    }

    @Override
    public boolean set(int i, int j, int k, boolean bl, boolean bl2) {
        return this.parent.set(this.minX + i, this.minY + j, this.minZ + k, bl, bl2);
    }

    @Override
    public int min(Direction.Axis axis) {
        return Math.max(0, this.parent.min(axis) - axis.choose(this.minX, this.minY, this.minZ));
    }

    @Override
    public int max(Direction.Axis axis) {
        return Math.min(axis.choose(this.maxX, this.maxY, this.maxZ), this.parent.max(axis) - axis.choose(this.minX, this.minY, this.minZ));
    }
}

