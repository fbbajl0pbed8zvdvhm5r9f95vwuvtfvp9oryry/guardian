package net.minecraft.world.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtShort;
import net.minecraft.world.saveddata.SavedData;

public class SavedDataStorage {
    private WorldStorage storage;
    private Map savedDataById = new HashMap();
    private List savedData = new ArrayList();
    private Map idCounts = new HashMap();

    public SavedDataStorage(WorldStorage var1) {
        this.storage = var1;
        this.loadIdCounts();
    }

    public SavedData load(Class var1, String var2) {
        SavedData var3 = (SavedData)this.savedDataById.get(var2);
        if (var3 != null) {
            return var3;
        }

        if (this.storage != null) {
            try {
                File var4 = this.storage.getDataFile(var2);
                if (var4 != null && var4.exists()) {
                    try {
                        var3 = (SavedData)var1.getConstructor(String.class).newInstance(var2);
                    } catch (Exception var7) {
                        throw new RuntimeException("Failed to instantiate " + var1.toString(), var7);
                    }

                    FileInputStream var5 = new FileInputStream(var4);
                    NbtCompound var6 = NbtIo.readCompressed(var5);
                    var5.close();
                    var3.readNbt(var6.getCompound("data"));
                }
            } catch (Exception var8) {
                var8.printStackTrace();
            }
        }

        if (var3 != null) {
            this.savedDataById.put(var2, var3);
            this.savedData.add(var3);
        }

        return var3;
    }

    public void set(String var1, SavedData var2) {
        if (var2 == null) {
            throw new RuntimeException("Can't set null data");
        }

        if (this.savedDataById.containsKey(var1)) {
            this.savedData.remove(this.savedDataById.remove(var1));
        }

        this.savedDataById.put(var1, var2);
        this.savedData.add(var2);
    }

    public void save() {
        for (int var1 = 0; var1 < this.savedData.size(); var1++) {
            SavedData var2 = (SavedData)this.savedData.get(var1);
            if (var2.isDirty()) {
                this.save(var2);
                var2.setDirty(false);
            }
        }
    }

    private void save(SavedData var1) {
        if (this.storage != null) {
            try {
                File var2 = this.storage.getDataFile(var1.id);
                if (var2 != null) {
                    NbtCompound var3 = new NbtCompound();
                    var1.writeNbt(var3);
                    NbtCompound var4 = new NbtCompound();
                    var4.put("data", var3);
                    FileOutputStream var5 = new FileOutputStream(var2);
                    NbtIo.writeCompressed(var4, var5);
                    var5.close();
                }
            } catch (Exception var6) {
                var6.printStackTrace();
            }
        }
    }

    private void loadIdCounts() {
        try {
            this.idCounts.clear();
            if (this.storage == null) {
                return;
            }

            File var1 = this.storage.getDataFile("idcounts");
            if (var1 != null && var1.exists()) {
                DataInputStream var2 = new DataInputStream(new FileInputStream(var1));
                NbtCompound var3 = NbtIo.read(var2);
                var2.close();

                for (String var5 : var3.getKeys()) {
                    NbtElement var6 = var3.get(var5);
                    if (var6 instanceof NbtShort) {
                        NbtShort var7 = (NbtShort)var6;
                        String var8 = var5;
                        short var9 = var7.getShort();
                        this.idCounts.put(var8, var9);
                    }
                }
            }
        } catch (Exception var10) {
            var10.printStackTrace();
        }
    }

    public int getNextCount(String var1) {
        Short var2 = (Short)this.idCounts.get(var1);
        if (var2 == null) {
            var2 = (short)0;
        } else {
            var2 = (short)(var2 + 1);
        }

        this.idCounts.put(var1, var2);
        if (this.storage == null) {
            return var2;
        }

        try {
            File var3 = this.storage.getDataFile("idcounts");
            if (var3 != null) {
                NbtCompound var4 = new NbtCompound();

                for (String var6 : this.idCounts.keySet()) {
                    short var7 = (Short)this.idCounts.get(var6);
                    var4.putShort(var6, var7);
                }

                DataOutputStream var10 = new DataOutputStream(new FileOutputStream(var3));
                NbtIo.write(var4, var10);
                var10.close();
            }
        } catch (Exception var8) {
            var8.printStackTrace();
        }

        return var2;
    }
}

