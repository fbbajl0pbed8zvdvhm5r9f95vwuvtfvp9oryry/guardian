package net.minecraft.block.shape;

import java.util.BitSet;
import net.minecraft.util.math.Direction;

public final class BitSetVoxelSet extends VoxelSet {
    private final BitSet storage;
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;

    public BitSetVoxelSet(int i, int j, int k) {
        this(i, j, k, i, j, k, 0, 0, 0);
    }

    public BitSetVoxelSet(int i, int j, int k, int l, int m, int n, int o, int p, int q) {
        super(i, j, k);
        this.storage = new BitSet(i * j * k);
        this.minX = l;
        this.minY = m;
        this.minZ = n;
        this.maxX = o;
        this.maxY = p;
        this.maxZ = q;
    }

    public BitSetVoxelSet(VoxelSet voxelSet) {
        super(voxelSet.sizeX, voxelSet.sizeY, voxelSet.sizeZ);
        if (voxelSet instanceof BitSetVoxelSet) {
            this.storage = (BitSet)((BitSetVoxelSet)voxelSet).storage.clone();
        } else {
            this.storage = new BitSet(this.sizeX * this.sizeY * this.sizeZ);

            for (int i = 0; i < this.sizeX; i++) {
                for (int j = 0; j < this.sizeY; j++) {
                    for (int k = 0; k < this.sizeZ; k++) {
                        if (voxelSet.contains(i, j, k)) {
                            this.storage.set(this.index(i, j, k));
                        }
                    }
                }
            }
        }

        this.minX = voxelSet.min(Direction.Axis.X);
        this.minY = voxelSet.min(Direction.Axis.Y);
        this.minZ = voxelSet.min(Direction.Axis.Z);
        this.maxX = voxelSet.max(Direction.Axis.X);
        this.maxY = voxelSet.max(Direction.Axis.Y);
        this.maxZ = voxelSet.max(Direction.Axis.Z);
    }

    protected int index(int i, int j, int k) {
        return (i * this.sizeY + j) * this.sizeZ + k;
    }

    @Override
    public boolean contains(int i, int j, int k) {
        return this.storage.get(this.index(i, j, k));
    }

    @Override
    public boolean set(int i, int j, int k, boolean bl, boolean bl2) {
        int l = this.index(i, j, k);
        boolean bl3 = this.storage.get(l);
        this.storage.set(l, bl2);
        if (bl && bl2) {
            this.minX = Math.min(this.minX, i);
            this.minY = Math.min(this.minY, j);
            this.minZ = Math.min(this.minZ, k);
            this.maxX = Math.max(this.maxX, i + 1);
            this.maxY = Math.max(this.maxY, j + 1);
            this.maxZ = Math.max(this.maxZ, k + 1);
        }

        return bl3;
    }

    @Override
    public boolean isEmpty() {
        return this.storage.isEmpty();
    }

    @Override
    public int min(Direction.Axis axis) {
        return axis.choose(this.minX, this.minY, this.minZ);
    }

    @Override
    public int max(Direction.Axis axis) {
        return axis.choose(this.maxX, this.maxY, this.maxZ);
    }

    @Override
    protected boolean containsWithinBoundsZ(int i, int j, int k, int l) {
        if (k < 0 || l < 0 || i < 0) {
            return false;
        } else {
            return k < this.sizeX && l < this.sizeY && j <= this.sizeZ ? this.storage.nextClearBit(this.index(k, l, i)) >= this.index(k, l, j) : false;
        }
    }

    @Override
    protected void setZ(int i, int j, int k, int l, boolean bl) {
        this.storage.set(this.index(k, l, i), this.index(k, l, j), bl);
    }

    static BitSetVoxelSet join(
        VoxelSet voxelSet, VoxelSet voxelSet2, IndexMerger indexMerger, IndexMerger indexMerger2, IndexMerger indexMerger3, BooleanOp booleanOp
    ) {
        BitSetVoxelSet bitSetVoxelSet = new BitSetVoxelSet(indexMerger.size() - 1, indexMerger2.size() - 1, indexMerger3.size() - 1);
        int[] is = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
        indexMerger.forMergedIndexes((i, j, k) -> {
            boolean[] bls = new boolean[]{false};
            boolean bl = indexMerger2.forMergedIndexes((l, m, n) -> {
                boolean[] bls2 = new boolean[]{false};
                boolean blx = indexMerger3.forMergedIndexes((o, p, q) -> {
                    boolean blxx = booleanOp.apply(voxelSet.containsWithinBounds(i, l, o), voxelSet2.containsWithinBounds(j, m, p));
                    if (blxx) {
                        bitSetVoxelSet.storage.set(bitSetVoxelSet.index(k, n, q));
                        is[2] = Math.min(is[2], q);
                        is[5] = Math.max(is[5], q);
                        bls2[0] = true;
                    }

                    return true;
                });
                if (bls2[0]) {
                    is[1] = Math.min(is[1], n);
                    is[4] = Math.max(is[4], n);
                    bls[0] = true;
                }

                return blx;
            });
            if (bls[0]) {
                is[0] = Math.min(is[0], k);
                is[3] = Math.max(is[3], k);
            }

            return bl;
        });
        bitSetVoxelSet.minX = is[0];
        bitSetVoxelSet.minY = is[1];
        bitSetVoxelSet.minZ = is[2];
        bitSetVoxelSet.maxX = is[3] + 1;
        bitSetVoxelSet.maxY = is[4] + 1;
        bitSetVoxelSet.maxZ = is[5] + 1;
        return bitSetVoxelSet;
    }
}

