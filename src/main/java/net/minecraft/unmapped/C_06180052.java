package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.saveddata.SavedData;

public class C_06180052 extends SavedData {
    private final Object2IntMap<String> f_54966443 = new Object2IntOpenHashMap<>();

    public C_06180052() {
        super("idcounts");
        this.f_54966443.defaultReturnValue(-1);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.f_54966443.clear();

        for (String string : nbtCompound.getKeys()) {
            if (nbtCompound.contains(string, 99)) {
                this.f_54966443.put(string, nbtCompound.getInt(string));
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        for (Entry<String> entry : this.f_54966443.object2IntEntrySet()) {
            nbtCompound.putInt(entry.getKey(), entry.getIntValue());
        }

        return nbtCompound;
    }

    public int m_81332412() {
        int i = this.f_54966443.getInt("map") + 1;
        this.f_54966443.put("map", i);
        this.markDirty();
        return i;
    }
}

