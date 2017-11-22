package net.minecraft.block.shape;

import java.util.BitSet;

public final class BitSetVoxelSet extends VoxelSet {
    private final BitSet storage;

    public BitSetVoxelSet(int i, int j, int k) {
        this(i, j, k, new BitSet(i * j * k));
    }

    protected BitSetVoxelSet(int i, int j, int k, BitSet bitSet) {
        super(i, j, k);
        this.storage = bitSet;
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
    }

    protected int index(int i, int j, int k) {
        return (i * this.sizeY + j) * this.sizeZ + k;
    }

    @Override
    public boolean contains(int i, int j, int k) {
        return this.storage.get(this.index(i, j, k));
    }

    @Override
    public boolean set(int i, int j, int k, boolean bl) {
        int l = this.index(i, j, k);
        boolean bl2 = this.storage.get(l);
        this.storage.set(l, bl);
        return bl2;
    }

    @Override
    public boolean isEmpty() {
        return this.storage.isEmpty();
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
        indexMerger.forMergedIndexes(
            (i, j, k) -> indexMerger2.forMergedIndexes(
                (l, m, n) -> indexMerger3.forMergedIndexes(
                    (o, p, q) -> {
                        bitSetVoxelSet.storage
                            .set(
                                bitSetVoxelSet.index(k, n, q), booleanOp.apply(voxelSet.containsWithinBounds(i, l, o), voxelSet2.containsWithinBounds(j, m, p))
                            );
                        return true;
                    }
                )
            )
        );
        return bitSetVoxelSet;
    }
}

