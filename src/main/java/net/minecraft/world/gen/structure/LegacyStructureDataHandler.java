package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.storage.SavedDataStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class LegacyStructureDataHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<String, String> CURRENT_TO_LEGACY = Utils.make(Maps.newHashMap(), hashMap -> {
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
    private static final Map<String, String> LEGACY_TO_CURRENT = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("Iglu", "Igloo");
        hashMap.put("TeDP", "Desert_Pyramid");
        hashMap.put("TeJP", "Jungle_Pyramid");
        hashMap.put("TeSH", "Swamp_Hut");
    });
    private final boolean hasLegacyData;
    private final Map<String, Long2ObjectMap<NbtCompound>> data = Maps.newHashMap();
    private final Map<String, SavedStructureIndexData> indices = Maps.newHashMap();

    public LegacyStructureDataHandler(WorldAccess worldAccess) {
        this.populateCaches(worldAccess);
        boolean bl = false;

        for (String string : this.getLegacyKeys()) {
            bl |= this.data.get(string) != null;
        }

        this.hasLegacyData = bl;
    }

    public void removeIndex(long l) {
        for (String string : this.getCurrentKeys()) {
            SavedStructureIndexData savedStructureIndexData = this.indices.get(string);
            if (savedStructureIndexData != null && savedStructureIndexData.containsUnhandled(l)) {
                savedStructureIndexData.remove(l);
                savedStructureIndexData.markDirty();
            }
        }
    }

    public NbtCompound update(WorldAccess worldAccess, NbtCompound nbtCompound) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
        ChunkPos chunkPos = new ChunkPos(nbtCompound2.getInt("xPos"), nbtCompound2.getInt("zPos"));
        if (this.hasUnhandledLegacyStructure(chunkPos.x, chunkPos.z)) {
            nbtCompound = this.updateStructure(worldAccess, nbtCompound, chunkPos);
        }

        NbtCompound nbtCompound3 = nbtCompound2.getCompound("Structures");
        NbtCompound nbtCompound4 = nbtCompound3.getCompound("References");

        for (String string : this.getLegacyKeys()) {
            StructureFeature<?> structureFeature = Feature.STRUCTURES.get(string.toLowerCase(Locale.ROOT));
            if (!nbtCompound4.contains(string, 12) && structureFeature != null) {
                int i = structureFeature.getLookupRange();
                LongList longList = new LongArrayList();

                for (int j = chunkPos.x - i; j <= chunkPos.x + i; j++) {
                    for (int k = chunkPos.z - i; k <= chunkPos.z + i; k++) {
                        if (this.hasLegacyStructure(j, k, string)) {
                            longList.add(ChunkPos.toLong(j, k));
                        }
                    }
                }

                nbtCompound4.putLongArray(string, longList);
            }
        }

        nbtCompound3.put("References", nbtCompound4);
        nbtCompound2.put("Structures", nbtCompound3);
        nbtCompound.put("Level", nbtCompound2);
        return nbtCompound;
    }

    protected abstract String[] getCurrentKeys();

    protected abstract String[] getLegacyKeys();

    private boolean hasLegacyStructure(int i, int j, String string) {
        return !this.hasLegacyData ? false : this.data.get(string) != null && this.indices.get(CURRENT_TO_LEGACY.get(string)).contains(ChunkPos.toLong(i, j));
    }

    private boolean hasUnhandledLegacyStructure(int i, int j) {
        if (!this.hasLegacyData) {
            return false;
        }

        for (String string : this.getLegacyKeys()) {
            if (this.data.get(string) != null && this.indices.get(CURRENT_TO_LEGACY.get(string)).containsUnhandled(ChunkPos.toLong(i, j))) {
                return true;
            }
        }

        return false;
    }

    private NbtCompound updateStructure(WorldAccess worldAccess, NbtCompound nbtCompound, ChunkPos chunkPos) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
        NbtCompound nbtCompound3 = nbtCompound2.getCompound("Structures");
        NbtCompound nbtCompound4 = nbtCompound3.getCompound("Starts");

        for (String string : this.getLegacyKeys()) {
            Long2ObjectMap<NbtCompound> long2ObjectMap = this.data.get(string);
            if (long2ObjectMap != null) {
                long l = chunkPos.toLong();
                if (this.indices.get(CURRENT_TO_LEGACY.get(string)).containsUnhandled(l)) {
                    NbtCompound nbtCompound5 = long2ObjectMap.get(l);
                    if (nbtCompound5 != null) {
                        StructureStart structureStart = StructureRegistry.getStartFromNbt(nbtCompound5, worldAccess);
                        if (structureStart != null) {
                            nbtCompound4.put(string, nbtCompound5);
                        }
                    }
                }
            }
        }

        nbtCompound3.put("Starts", nbtCompound4);
        nbtCompound2.put("Structures", nbtCompound3);
        nbtCompound.put("Level", nbtCompound2);
        return nbtCompound;
    }

    private void populateCaches(WorldAccess worldAccess) {
        SavedDataStorage savedDataStorage = worldAccess.getSavedDataStorage();
        if (savedDataStorage != null) {
            for (String string : this.getCurrentKeys()) {
                NbtCompound nbtCompound;
                try {
                    nbtCompound = savedDataStorage.fixData(string, 1493).getCompound("data").getCompound("Features");
                    if (nbtCompound.isEmpty()) {
                        continue;
                    }
                } catch (IOException iOException) {
                    continue;
                }

                for (String string2 : nbtCompound.getKeys()) {
                    NbtCompound nbtCompound3 = nbtCompound.getCompound(string2);
                    long l = ChunkPos.toLong(nbtCompound3.getInt("ChunkX"), nbtCompound3.getInt("ChunkZ"));
                    NbtList nbtList = nbtCompound3.getList("Children", 10);
                    if (!nbtList.isEmpty()) {
                        String string3 = nbtList.getCompound(0).getString("id");
                        String string4 = LEGACY_TO_CURRENT.get(string3);
                        if (string4 != null) {
                            nbtCompound3.putString("id", string4);
                        }
                    }

                    String string5 = nbtCompound3.getString("id");
                    this.data.computeIfAbsent(string5, stringx -> new Long2ObjectOpenHashMap<>()).put(l, nbtCompound3);
                }

                String string6 = string + "_index";
                SavedStructureIndexData savedStructureIndexData = worldAccess.loadSavedData(SavedStructureIndexData::new, string6);
                if (savedStructureIndexData != null && !savedStructureIndexData.getAll().isEmpty()) {
                    this.indices.put(string, savedStructureIndexData);
                } else {
                    this.indices.put(string, new SavedStructureIndexData(string6));
                    SavedStructureIndexData savedStructureIndexData2 = this.indices.get(string);

                    for (String string7 : nbtCompound.getKeys()) {
                        NbtCompound nbtCompound4 = nbtCompound.getCompound(string7);
                        savedStructureIndexData2.add(ChunkPos.toLong(nbtCompound4.getInt("ChunkX"), nbtCompound4.getInt("ChunkZ")));
                    }

                    worldAccess.setSavedData(string6, savedStructureIndexData2);
                    savedStructureIndexData2.markDirty();
                }
            }
        }
    }

    public static LegacyStructureDataHandler forDimension(WorldAccess worldAccess) {
        switch (worldAccess.getDimension().getType()) {
            case OVERWORLD:
                return new LegacyStructureDataHandler.Overworld(worldAccess);
            case NETHER:
                return new LegacyStructureDataHandler.Nether(worldAccess);
            case THE_END:
                return new LegacyStructureDataHandler.TheEnd(worldAccess);
            default:
                throw new RuntimeException(String.format("Unknown dimension type : %s", worldAccess.getDimension().getType()));
        }
    }

    public static class Nether extends LegacyStructureDataHandler {
        private static final String[] KEYS = new String[]{"Fortress"};

        public Nether(WorldAccess worldAccess) {
            super(worldAccess);
        }

        @Override
        protected String[] getCurrentKeys() {
            return KEYS;
        }

        @Override
        protected String[] getLegacyKeys() {
            return KEYS;
        }
    }

    public static class Overworld extends LegacyStructureDataHandler {
        private static final String[] CURRENT_KEYS = new String[]{"Monument", "Stronghold", "Village", "Mineshaft", "Temple", "Mansion"};
        private static final String[] LEGACY_KEYS = new String[]{
            "Village", "Mineshaft", "Mansion", "Igloo", "Desert_Pyramid", "Jungle_Pyramid", "Swamp_Hut", "Stronghold", "Monument"
        };

        public Overworld(WorldAccess worldAccess) {
            super(worldAccess);
        }

        @Override
        protected String[] getCurrentKeys() {
            return CURRENT_KEYS;
        }

        @Override
        protected String[] getLegacyKeys() {
            return LEGACY_KEYS;
        }
    }

    public static class TheEnd extends LegacyStructureDataHandler {
        private static final String[] KEYS = new String[]{"EndCity"};

        public TheEnd(WorldAccess worldAccess) {
            super(worldAccess);
        }

        @Override
        protected String[] getCurrentKeys() {
            return KEYS;
        }

        @Override
        protected String[] getLegacyKeys() {
            return KEYS;
        }
    }
}

