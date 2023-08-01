package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class LegacyStructureDataHandler {
    private static final Map<String, String> CURRENT_TO_LEGACY_MAP = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
        hashMap.put("Village", "Village");
        hashMap.put("Mineshaft", "Mineshaft");
        hashMap.put("Mansion", "Mansion");
        hashMap.put("Igloo", "Temple");
        hashMap.put("Desert_Pyramid", "Temple");
        hashMap.put("Jungle_Pyramid", "Temple");
        hashMap.put("Swamp_Hut", "Temple");
        hashMap.put("Stronghold", "Stronghold");
        hashMap.put("Monument", "Monument");
        hashMap.put("Fortress", "Fortress");
        hashMap.put("EndCity", "EndCity");
    });
    private static final Map<String, String> LEGACY_TO_CURRENT_MAP = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
        hashMap.put("Iglu", "Igloo");
        hashMap.put("TeDP", "Desert_Pyramid");
        hashMap.put("TeJP", "Jungle_Pyramid");
        hashMap.put("TeSH", "Swamp_Hut");
    });
    private static final Set<String> OLD_STRUCTURE_REGISTRY_KEYS = Set.of("pillager_outpost", "mineshaft", "mansion", "jungle_pyramid", "desert_pyramid", "igloo", "ruined_portal", "shipwreck", "swamp_hut", "stronghold", "monument", "ocean_ruin", "fortress", "endcity", "buried_treasure", "village", "nether_fossil", "bastion_remnant");
    private final boolean hasLegacyData;
    private final Map<String, Long2ObjectMap<CompoundTag>> dataMap = Maps.newHashMap();
    private final Map<String, StructureFeatureIndexSavedData> indexMap = Maps.newHashMap();
    private final List<String> legacyKeys;
    private final List<String> currentKeys;

    public LegacyStructureDataHandler(@Nullable DimensionDataStorage dimensionDataStorage, List<String> list, List<String> list2) {
        this.legacyKeys = list;
        this.currentKeys = list2;
        this.populateCaches(dimensionDataStorage);
        boolean bl = false;

        String string;
        for(Iterator var5 = this.currentKeys.iterator(); var5.hasNext(); bl |= this.dataMap.get(string) != null) {
            string = (String)var5.next();
        }

        this.hasLegacyData = bl;
    }

    public void removeIndex(long l) {
        Iterator var3 = this.legacyKeys.iterator();

        while(var3.hasNext()) {
            String string = (String)var3.next();
            StructureFeatureIndexSavedData structureFeatureIndexSavedData = (StructureFeatureIndexSavedData)this.indexMap.get(string);
            if (structureFeatureIndexSavedData != null && structureFeatureIndexSavedData.hasUnhandledIndex(l)) {
                structureFeatureIndexSavedData.removeIndex(l);
                structureFeatureIndexSavedData.setDirty();
            }
        }

    }

    public CompoundTag updateFromLegacy(CompoundTag compoundTag) {
        CompoundTag compoundTag2 = compoundTag.getCompound("Level");
        ChunkPos chunkPos = new ChunkPos(compoundTag2.getInt("xPos"), compoundTag2.getInt("zPos"));
        if (this.isUnhandledStructureStart(chunkPos.x, chunkPos.z)) {
            compoundTag = this.updateStructureStart(compoundTag, chunkPos);
        }

        CompoundTag compoundTag3 = compoundTag2.getCompound("Structures");
        CompoundTag compoundTag4 = compoundTag3.getCompound("References");
        Iterator var6 = this.currentKeys.iterator();

        while(true) {
            String string;
            boolean bl;
            do {
                do {
                    if (!var6.hasNext()) {
                        compoundTag3.put("References", compoundTag4);
                        compoundTag2.put("Structures", compoundTag3);
                        compoundTag.put("Level", compoundTag2);
                        return compoundTag;
                    }

                    string = (String)var6.next();
                    bl = OLD_STRUCTURE_REGISTRY_KEYS.contains(string.toLowerCase(Locale.ROOT));
                } while(compoundTag4.contains(string, 12));
            } while(!bl);

            int i = true;
            LongList longList = new LongArrayList();

            for(int j = chunkPos.x - 8; j <= chunkPos.x + 8; ++j) {
                for(int k = chunkPos.z - 8; k <= chunkPos.z + 8; ++k) {
                    if (this.hasLegacyStart(j, k, string)) {
                        longList.add(ChunkPos.asLong(j, k));
                    }
                }
            }

            compoundTag4.putLongArray(string, (List)longList);
        }
    }

    private boolean hasLegacyStart(int i, int j, String string) {
        if (!this.hasLegacyData) {
            return false;
        } else {
            return this.dataMap.get(string) != null && ((StructureFeatureIndexSavedData)this.indexMap.get(CURRENT_TO_LEGACY_MAP.get(string))).hasStartIndex(ChunkPos.asLong(i, j));
        }
    }

    private boolean isUnhandledStructureStart(int i, int j) {
        if (!this.hasLegacyData) {
            return false;
        } else {
            Iterator var3 = this.currentKeys.iterator();

            String string;
            do {
                if (!var3.hasNext()) {
                    return false;
                }

                string = (String)var3.next();
            } while(this.dataMap.get(string) == null || !((StructureFeatureIndexSavedData)this.indexMap.get(CURRENT_TO_LEGACY_MAP.get(string))).hasUnhandledIndex(ChunkPos.asLong(i, j)));

            return true;
        }
    }

    private CompoundTag updateStructureStart(CompoundTag compoundTag, ChunkPos chunkPos) {
        CompoundTag compoundTag2 = compoundTag.getCompound("Level");
        CompoundTag compoundTag3 = compoundTag2.getCompound("Structures");
        CompoundTag compoundTag4 = compoundTag3.getCompound("Starts");
        Iterator var6 = this.currentKeys.iterator();

        while(var6.hasNext()) {
            String string = (String)var6.next();
            Long2ObjectMap<CompoundTag> long2ObjectMap = (Long2ObjectMap)this.dataMap.get(string);
            if (long2ObjectMap != null) {
                long l = chunkPos.toLong();
                if (((StructureFeatureIndexSavedData)this.indexMap.get(CURRENT_TO_LEGACY_MAP.get(string))).hasUnhandledIndex(l)) {
                    CompoundTag compoundTag5 = (CompoundTag)long2ObjectMap.get(l);
                    if (compoundTag5 != null) {
                        compoundTag4.put(string, compoundTag5);
                    }
                }
            }
        }

        compoundTag3.put("Starts", compoundTag4);
        compoundTag2.put("Structures", compoundTag3);
        compoundTag.put("Level", compoundTag2);
        return compoundTag;
    }

    private void populateCaches(@Nullable DimensionDataStorage dimensionDataStorage) {
        if (dimensionDataStorage != null) {
            Iterator var2 = this.legacyKeys.iterator();

            while(var2.hasNext()) {
                String string = (String)var2.next();
                CompoundTag compoundTag = new CompoundTag();

                try {
                    compoundTag = dimensionDataStorage.readTagFromDisk(string, DataFixTypes.SAVED_DATA_STRUCTURE_FEATURE_INDICES, 1493).getCompound("data").getCompound("Features");
                    if (compoundTag.isEmpty()) {
                        continue;
                    }
                } catch (IOException var13) {
                }

                Iterator var5 = compoundTag.getAllKeys().iterator();

                while(var5.hasNext()) {
                    String string2 = (String)var5.next();
                    CompoundTag compoundTag2 = compoundTag.getCompound(string2);
                    long l = ChunkPos.asLong(compoundTag2.getInt("ChunkX"), compoundTag2.getInt("ChunkZ"));
                    ListTag listTag = compoundTag2.getList("Children", 10);
                    String string5;
                    if (!listTag.isEmpty()) {
                        string5 = listTag.getCompound(0).getString("id");
                        String string4 = (String)LEGACY_TO_CURRENT_MAP.get(string5);
                        if (string4 != null) {
                            compoundTag2.putString("id", string4);
                        }
                    }

                    string5 = compoundTag2.getString("id");
                    ((Long2ObjectMap)this.dataMap.computeIfAbsent(string5, (stringx) -> {
                        return new Long2ObjectOpenHashMap();
                    })).put(l, compoundTag2);
                }

                String string6 = string + "_index";
                StructureFeatureIndexSavedData structureFeatureIndexSavedData = (StructureFeatureIndexSavedData)dimensionDataStorage.computeIfAbsent(StructureFeatureIndexSavedData.factory(), string6);
                if (!structureFeatureIndexSavedData.getAll().isEmpty()) {
                    this.indexMap.put(string, structureFeatureIndexSavedData);
                } else {
                    StructureFeatureIndexSavedData structureFeatureIndexSavedData2 = new StructureFeatureIndexSavedData();
                    this.indexMap.put(string, structureFeatureIndexSavedData2);
                    Iterator var17 = compoundTag.getAllKeys().iterator();

                    while(var17.hasNext()) {
                        String string7 = (String)var17.next();
                        CompoundTag compoundTag3 = compoundTag.getCompound(string7);
                        structureFeatureIndexSavedData2.addIndex(ChunkPos.asLong(compoundTag3.getInt("ChunkX"), compoundTag3.getInt("ChunkZ")));
                    }

                    structureFeatureIndexSavedData2.setDirty();
                }
            }

        }
    }

    public static LegacyStructureDataHandler getLegacyStructureHandler(ResourceKey<Level> resourceKey, @Nullable DimensionDataStorage dimensionDataStorage) {
        if (resourceKey == Level.OVERWORLD) {
            return new LegacyStructureDataHandler(dimensionDataStorage, ImmutableList.of("Monument", "Stronghold", "Village", "Mineshaft", "Temple", "Mansion"), ImmutableList.of("Village", "Mineshaft", "Mansion", "Igloo", "Desert_Pyramid", "Jungle_Pyramid", "Swamp_Hut", "Stronghold", "Monument"));
        } else {
            ImmutableList list2;
            if (resourceKey == Level.NETHER) {
                list2 = ImmutableList.of("Fortress");
                return new LegacyStructureDataHandler(dimensionDataStorage, list2, list2);
            } else if (resourceKey == Level.END) {
                list2 = ImmutableList.of("EndCity");
                return new LegacyStructureDataHandler(dimensionDataStorage, list2, list2);
            } else {
                throw new RuntimeException(String.format(Locale.ROOT, "Unknown dimension type : %s", resourceKey));
            }
        }
    }
}

