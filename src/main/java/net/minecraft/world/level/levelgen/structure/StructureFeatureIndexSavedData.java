package net.minecraft.world.level.levelgen.structure;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class StructureFeatureIndexSavedData extends SavedData {
    private static final String TAG_REMAINING_INDEXES = "Remaining";
    private static final String TAG_All_INDEXES = "All";
    private final LongSet all;
    private final LongSet remaining;

    private StructureFeatureIndexSavedData(LongSet all, LongSet remaining) {
        this.all = all;
        this.remaining = remaining;
    }

    public StructureFeatureIndexSavedData() {
        this(new LongOpenHashSet(), new LongOpenHashSet());
    }

    public static StructureFeatureIndexSavedData load(CompoundTag tag) {
        return new StructureFeatureIndexSavedData(new LongOpenHashSet(tag.getLongArray("All")), new LongOpenHashSet(tag.getLongArray("Remaining")));
    }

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

