package net.minecraft.world.level.levelgen.structure;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class StructureFeatureIndexSavedData extends SavedData {
    private LongSet all = new LongOpenHashSet();
    private LongSet remaining = new LongOpenHashSet();

    public StructureFeatureIndexSavedData(String string) {
        super(string);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        this.all = new LongOpenHashSet(compoundTag.getLongArray("All"));
        this.remaining = new LongOpenHashSet(compoundTag.getLongArray("Remaining"));
    }

    /**
     * Used to save the {@code SavedData} to a {@code CompoundTag}
     * 
     * @param compound the {@code CompoundTag} to save the {@code SavedData} to
     */
    @Override
    public CompoundTag save(CompoundTag compound) {
        compound.putLongArray("All", this.all.toLongArray());
        compound.putLongArray("Remaining", this.remaining.toLongArray());
        return compound;
    }

    public void addIndex(long chunkPos) {
        this.all.add(chunkPos);
        this.remaining.add(chunkPos);
    }

    public boolean hasStartIndex(long chunkPos) {
        return this.all.contains(chunkPos);
    }

    public boolean hasUnhandledIndex(long chunkPos) {
        return this.remaining.contains(chunkPos);
    }

    public void removeIndex(long chunkPos) {
        this.remaining.remove(chunkPos);
    }

    public LongSet getAll() {
        return this.all;
    }
}

