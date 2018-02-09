package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class C_92720481 extends SavedData {
    private LongArrayList f_98726541 = new LongArrayList();

    public C_92720481(String string) {
        super(string);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_98726541 = new LongArrayList(nbtCompound.getLongArray("Indexes"));
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putLongArray("Indexes", this.f_98726541);
        return nbtCompound;
    }

    public void m_50055775(long l) {
        this.f_98726541.add(l);
    }

    public boolean m_63228938(long l) {
        return this.f_98726541.contains(l);
    }

    public void m_59686203(long l) {
        this.f_98726541.remove(l);
    }
}

