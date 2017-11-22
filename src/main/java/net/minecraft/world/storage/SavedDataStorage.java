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
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.datafix.References;
import net.minecraft.world.saveddata.SavedData;

public class SavedDataStorage {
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
    public <T extends SavedData> T load(Class<T> class_, String string) {
        T savedData = (T)this.savedDataById.get(string);
        if (savedData != null) {
            return savedData;
        }

        if (this.storage != null) {
            try {
                File file = this.storage.getDataFile(string);
                if (file != null && file.exists()) {
                    try {
                        savedData = (T)class_.getConstructor(String.class).newInstance(string);
                    } catch (Exception exception) {
                        throw new RuntimeException("Failed to instantiate " + class_, exception);
                    }

                    try (FileInputStream fileInputStream = new FileInputStream(file)) {
                        NbtCompound nbtCompound = this.storage.getDataFixer().run(References.SAVED_DATA, NbtIo.readCompressed(fileInputStream));
                        savedData.readNbt(nbtCompound.getCompound("data"));
                    }
                }
            } catch (Exception exception2) {
                exception2.printStackTrace();
            }
        }

        if (savedData != null) {
            this.savedDataById.put(string, savedData);
            this.savedData.add(savedData);
        }

        return savedData;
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

