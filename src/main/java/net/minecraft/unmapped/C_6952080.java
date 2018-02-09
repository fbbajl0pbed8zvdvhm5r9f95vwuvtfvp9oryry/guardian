package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class C_6952080 extends SavedData {
    private LongArrayList f_2123354 = new LongArrayList();

    public C_6952080(String string) {
        super(string);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_2123354 = new LongArrayList(nbtCompound.getLongArray("Indexes"));
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putLongArray("Indexes", this.f_2123354);
        return nbtCompound;
    }

    public void m_7632863(long l) {
        this.f_2123354.add(l);
    }

    public boolean m_2929887(long l) {
        return this.f_2123354.contains(l);
    }

    public void m_8374213(long l) {
        this.f_2123354.remove(l);
    }
}

