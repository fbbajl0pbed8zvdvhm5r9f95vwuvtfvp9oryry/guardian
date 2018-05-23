package net.minecraft.world.gen.structure;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class SavedStructureIndexData extends SavedData {
    private LongSet all = new LongOpenHashSet();
    private LongSet remaining = new LongOpenHashSet();

    public SavedStructureIndexData(String string) {
        super(string);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.all = new LongOpenHashSet(nbtCompound.getLongArray("All"));
        this.remaining = new LongOpenHashSet(nbtCompound.getLongArray("Remaining"));
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putLongArray("All", this.all.toLongArray());
        nbtCompound.putLongArray("Remaining", this.remaining.toLongArray());
        return nbtCompound;
    }

    public void add(long l) {
        this.all.add(l);
        this.remaining.add(l);
    }

    public boolean contains(long l) {
        return this.all.contains(l);
    }

    public boolean containsUnhandled(long l) {
        return this.remaining.contains(l);
    }

    public void remove(long l) {
        this.remaining.remove(l);
    }

    public LongSet getAll() {
        return this.all;
    }
}

