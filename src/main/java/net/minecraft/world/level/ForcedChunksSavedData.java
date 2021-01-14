package net.minecraft.world.level;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class ForcedChunksSavedData extends SavedData {
    private LongSet chunks = new LongOpenHashSet();

    public ForcedChunksSavedData() {
        super("chunks");
    }

    @Override
    public void load(CompoundTag compoundTag) {
        this.chunks = new LongOpenHashSet(compoundTag.getLongArray("Forced"));
    }

    /**
     * Used to save the {@code SavedData} to a {@code CompoundTag}
     * 
     * @param compound the {@code CompoundTag} to save the {@code SavedData} to
     */
    @Override
    public CompoundTag save(CompoundTag compound) {
        compound.putLongArray("Forced", this.chunks.toLongArray());
        return compound;
    }

    public LongSet getChunks() {
        return this.chunks;
    }
}

