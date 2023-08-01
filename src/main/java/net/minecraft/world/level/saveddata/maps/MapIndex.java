package net.minecraft.world.level.saveddata.maps;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public class MapIndex extends SavedData {
    public static final String FILE_NAME = "idcounts";
    private final Object2IntMap<String> usedAuxIds = new Object2IntOpenHashMap();

    public static SavedData.Factory<MapIndex> factory() {
        return new SavedData.Factory(MapIndex::new, MapIndex::load, DataFixTypes.SAVED_DATA_MAP_INDEX);
    }

    public MapIndex() {
        this.usedAuxIds.defaultReturnValue(-1);
    }

    public static MapIndex load(CompoundTag compoundTag) {
        MapIndex mapIndex = new MapIndex();
        Iterator var2 = compoundTag.getAllKeys().iterator();

        while(var2.hasNext()) {
            String string = (String)var2.next();
            if (compoundTag.contains(string, 99)) {
                mapIndex.usedAuxIds.put(string, compoundTag.getInt(string));
            }
        }

        return mapIndex;
    }

    public CompoundTag save(CompoundTag compoundTag) {
        ObjectIterator var2 = this.usedAuxIds.object2IntEntrySet().iterator();

        while(var2.hasNext()) {
            Object2IntMap.Entry<String> entry = (Object2IntMap.Entry)var2.next();
            compoundTag.putInt((String)entry.getKey(), entry.getIntValue());
        }

        return compoundTag;
    }

    public int getFreeAuxValueForMap() {
        int i = this.usedAuxIds.getInt("map") + 1;
        this.usedAuxIds.put("map", i);
        this.setDirty();
        return i;
    }
}

