package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.datafix.References;
import net.minecraft.world.saveddata.SavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SavedDataStorage {
    private static final Logger LOGGER = LogManager.getLogger();
    private final WorldStorage storage;
    protected Map<String, SavedData> savedDataById = Maps.newHashMap();
    private final List<SavedData> savedData = Lists.newArrayList();
    private final Object2IntMap<String> idCounts = new Object2IntOpenHashMap<>();

    public SavedDataStorage(WorldStorage worldStorage) {
        this.storage = worldStorage;
        this.idCounts.defaultReturnValue(-1);
        this.loadIdCounts();
    }

    @Nullable
    public <T extends SavedData> T load(Function<String, T> function, String string) {
        SavedData savedData = this.savedDataById.get(string);
        if (savedData == null && this.storage != null) {
            try {
                File file = this.storage.getDataFile(string);
                if (file != null && file.exists()) {
                    savedData = function.apply(string);
                    savedData.readNbt(this.fixData(string, 1501).getCompound("data"));
                    this.savedDataById.put(string, savedData);
                    this.savedData.add(savedData);
                }
            } catch (Exception exception) {
                LOGGER.error("Error loading saved data: {}", string, exception);
            }
        }

        return (T)savedData;
    }

    public NbtCompound fixData(String string, int i) throws IOException {
        File file = this.storage.getDataFile(string);

        NbtCompound nbtCompound;
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            nbtCompound = NbtIo.readCompressed(fileInputStream);
            if (!nbtCompound.contains("DataVersion", 99)) {
                nbtCompound.putInt("DataVersion", 1343);
            }
        }

        return this.storage.getDataFixer().m_19773155(References.SAVED_DATA, nbtCompound, i);
    }

    public void set(String string, SavedData savedData) {
        if (this.savedDataById.containsKey(string)) {
            this.savedData.remove(this.savedDataById.remove(string));
        }

        this.savedDataById.put(string, savedData);
        this.savedData.add(savedData);
    }

    public void save() {
        for (int i = 0; i < this.savedData.size(); i++) {
            SavedData savedData = this.savedData.get(i);
            if (savedData.isDirty()) {
                this.save(savedData);
                savedData.setDirty(false);
            }
        }
    }

    private void save(SavedData savedData) {
        if (this.storage != null) {
            try {
                File file = this.storage.getDataFile(savedData.getId());
                if (file != null) {
                    NbtCompound nbtCompound = new NbtCompound();
                    nbtCompound.put("data", savedData.writeNbt(new NbtCompound()));
                    nbtCompound.putInt("DataVersion", 1501);
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    NbtIo.writeCompressed(nbtCompound, fileOutputStream);
                    fileOutputStream.close();
                }
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }

    private void loadIdCounts() {
        try {
            this.idCounts.clear();
            if (this.storage == null) {
                return;
            }

            File file = this.storage.getDataFile("idcounts");
            if (file != null && file.exists()) {
                DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
                NbtCompound nbtCompound = NbtIo.read(dataInputStream);
                dataInputStream.close();

                for (String string : nbtCompound.getKeys()) {
                    if (nbtCompound.contains(string, 99)) {
                        this.idCounts.put(string, nbtCompound.getInt(string));
                    }
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public int getNextCount(String string) {
        int i = this.idCounts.getInt(string) + 1;
        this.idCounts.put(string, i);
        if (this.storage == null) {
            return i;
        }

        try {
            File file = this.storage.getDataFile("idcounts");
            if (file != null) {
                NbtCompound nbtCompound = new NbtCompound();

                for (Entry<String> entry : this.idCounts.object2IntEntrySet()) {
                    nbtCompound.putInt(entry.getKey(), entry.getIntValue());
                }

                DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
                NbtIo.write(nbtCompound, dataOutputStream);
                dataOutputStream.close();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        return i;
    }
}

