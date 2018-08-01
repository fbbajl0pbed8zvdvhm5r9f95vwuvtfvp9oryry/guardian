package net.minecraft.world.chunk;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class SavedForcedChunkData extends SavedData {
    private LongSet forced = new LongOpenHashSet();

    public SavedForcedChunkData(String string) {
        super(string);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.forced = new LongOpenHashSet(nbtCompound.getLongArray("Forced"));
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putLongArray("Forced", this.forced.toLongArray());
        return nbtCompound;
    }

    public LongSet getForcedChunks() {
        return this.forced;
    }
}

