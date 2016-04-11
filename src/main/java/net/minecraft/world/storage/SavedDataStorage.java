package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtShort;
import net.minecraft.world.saveddata.SavedData;

public class SavedDataStorage {
    private WorldStorage storage;
    protected Map<String, SavedData> savedDataById = Maps.newHashMap();
    private List<SavedData> savedData = Lists.newArrayList();
    private Map<String, Short> idCounts = Maps.newHashMap();

    public SavedDataStorage(WorldStorage worldStorage) {
        this.storage = worldStorage;
        this.loadIdCounts();
    }

    @Nullable
    public SavedData load(Class<? extends SavedData> class_, String string) {
        SavedData savedData = this.savedDataById.get(string);
        if (savedData != null) {
            return savedData;
        }

        if (this.storage != null) {
            try {
                File file = this.storage.getDataFile(string);
                if (file != null && file.exists()) {
                    try {
                        savedData = class_.getConstructor(String.class).newInstance(string);
                    } catch (Exception exception) {
                        throw new RuntimeException("Failed to instantiate " + class_.toString(), exception);
                    }

                    FileInputStream fileInputStream = new FileInputStream(file);
                    NbtCompound nbtCompound = NbtIo.readCompressed(fileInputStream);
                    fileInputStream.close();
                    savedData.readNbt(nbtCompound.getCompound("data"));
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
                File file = this.storage.getDataFile(savedData.id);
                if (file != null) {
                    NbtCompound nbtCompound = new NbtCompound();
                    savedData.writeNbt(nbtCompound);
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.put("data", nbtCompound);
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    NbtIo.writeCompressed(nbtCompound2, fileOutputStream);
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
                    NbtElement nbtElement = nbtCompound.get(string);
                    if (nbtElement instanceof NbtShort) {
                        NbtShort nbtShort = (NbtShort)nbtElement;
                        String string2 = string;
                        short s = nbtShort.getShort();
                        this.idCounts.put(string2, s);
                    }
                }
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public int getNextCount(String string) {
        Short short_ = this.idCounts.get(string);
        if (short_ == null) {
            short_ = (short)0;
        } else {
            short_ = (short)(short_ + 1);
        }

        this.idCounts.put(string, short_);
        if (this.storage == null) {
            return short_;
        }

        try {
            File file = this.storage.getDataFile("idcounts");
            if (file != null) {
                NbtCompound nbtCompound = new NbtCompound();

                for (String string2 : this.idCounts.keySet()) {
                    nbtCompound.putShort(string2, this.idCounts.get(string2));
                }

                DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
                NbtIo.write(nbtCompound, dataOutputStream);
                dataOutputStream.close();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        return short_;
    }
}

