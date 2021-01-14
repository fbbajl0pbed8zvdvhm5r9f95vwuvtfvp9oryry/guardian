package net.minecraft.world.level.saveddata.maps;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

public class MapIndex extends SavedData {
    private final Object2IntMap<String> usedAuxIds = new Object2IntOpenHashMap<>();

    public MapIndex() {
        super("idcounts");
        this.usedAuxIds.defaultReturnValue(-1);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        this.usedAuxIds.clear();

        for (String string : compoundTag.getAllKeys()) {
            if (compoundTag.contains(string, 99)) {
                this.usedAuxIds.put(string, compoundTag.getInt(string));
            }
        }
    }

    /**
     * Used to save the {@code SavedData} to a {@code CompoundTag}
     * 
     * @param compound the {@code CompoundTag} to save the {@code SavedData} to
     */
    @Override
    public CompoundTag save(CompoundTag compound) {
        for (Entry<String> entry : this.usedAuxIds.object2IntEntrySet()) {
            compound.putInt(entry.getKey(), entry.getIntValue());
        }

        return compound;
    }

    public int getFreeAuxValueForMap() {
        int i = this.usedAuxIds.getInt("map") + 1;
        this.usedAuxIds.put("map", i);
        this.setDirty();
        return i;
    }
}

