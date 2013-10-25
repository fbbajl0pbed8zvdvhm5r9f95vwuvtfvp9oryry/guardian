package net.minecraft.world;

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

public class PersistentStateManager {
    private SaveHandler saveHandler;
    private Map stateMap = new HashMap();
    private List states = new ArrayList();
    private Map idCounts = new HashMap();

    public PersistentStateManager(SaveHandler var1) {
        this.saveHandler = var1;
        this.readIdCounts();
    }

    public PersistentState getOrCreate(Class var1, String var2) {
        PersistentState var3 = (PersistentState)this.stateMap.get(var2);
        if (var3 != null) {
            return var3;
        }

        if (this.saveHandler != null) {
            try {
                File var4 = this.saveHandler.getDataFile(var2);
                if (var4 != null && var4.exists()) {
                    try {
                        var3 = (PersistentState)var1.getConstructor(String.class).newInstance(var2);
                    } catch (Exception var7) {
                        throw new RuntimeException("Failed to instantiate " + var1.toString(), var7);
                    }

                    FileInputStream var5 = new FileInputStream(var4);
                    NbtCompound var6 = NbtIo.readCompressed(var5);
                    var5.close();
                    var3.fromNbt(var6.getCompound("data"));
                }
            } catch (Exception var8) {
                var8.printStackTrace();
            }
        }

        if (var3 != null) {
            this.stateMap.put(var2, var3);
            this.states.add(var3);
        }

        return var3;
    }

    public void replace(String var1, PersistentState var2) {
        if (var2 == null) {
            throw new RuntimeException("Can't set null data");
        }

        if (this.stateMap.containsKey(var1)) {
            this.states.remove(this.stateMap.remove(var1));
        }

        this.stateMap.put(var1, var2);
        this.states.add(var2);
    }

    public void save() {
        for (int var1 = 0; var1 < this.states.size(); var1++) {
            PersistentState var2 = (PersistentState)this.states.get(var1);
            if (var2.isDirty()) {
                this.save(var2);
                var2.setDirty(false);
            }
        }
    }

    private void save(PersistentState var1) {
        if (this.saveHandler != null) {
            try {
                File var2 = this.saveHandler.getDataFile(var1.id);
                if (var2 != null) {
                    NbtCompound var3 = new NbtCompound();
                    var1.toNbt(var3);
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

    private void readIdCounts() {
        try {
            this.idCounts.clear();
            if (this.saveHandler == null) {
                return;
            }

            File var1 = this.saveHandler.getDataFile("idcounts");
            if (var1 != null && var1.exists()) {
                DataInputStream var2 = new DataInputStream(new FileInputStream(var1));
                NbtCompound var3 = NbtIo.method_7362(var2);
                var2.close();

                for (String var5 : var3.getKeys()) {
                    NbtElement var6 = var3.get(var5);
                    if (var6 instanceof NbtShort) {
                        NbtShort var7 = (NbtShort)var6;
                        String var8 = var5;
                        short var9 = var7.shortValue();
                        this.idCounts.put(var8, var9);
                    }
                }
            }
        } catch (Exception var10) {
            var10.printStackTrace();
        }
    }

    public int getInt(String var1) {
        Short var2 = (Short)this.idCounts.get(var1);
        if (var2 == null) {
            var2 = (short)0;
        } else {
            var2 = (short)(var2 + 1);
        }

        this.idCounts.put(var1, var2);
        if (this.saveHandler == null) {
            return var2;
        }

        try {
            File var3 = this.saveHandler.getDataFile("idcounts");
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

