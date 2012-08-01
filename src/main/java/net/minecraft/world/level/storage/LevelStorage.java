package net.minecraft.world.level.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.WorldSaveHandler;
import net.minecraft.world.level.LevelProperties;

public class LevelStorage implements LevelStorageAccess {
    protected final File file;

    public LevelStorage(File var1) {
        if (!var1.exists()) {
            var1.mkdirs();
        }

        this.file = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getLevelList() {
        ArrayList var1 = new ArrayList();

        for (int var2 = 0; var2 < 5; var2++) {
            String var3 = "World" + (var2 + 1);
            LevelProperties var4 = this.getLevelProperties(var3);
            if (var4 != null) {
                var1.add(
                    new LevelSummary(
                        var3, "", var4.getLastPlayed(), var4.getSizeOnDisk(), var4.getGamemode(), false, var4.isHardcore(), var4.areCheatsEnabled()
                    )
                );
            }
        }

        return var1;
    }

    @Override
    public void clearAll() {
    }

    @Override
    public LevelProperties getLevelProperties(String var1) {
        File var2 = new File(this.file, var1);
        if (!var2.exists()) {
            return null;
        }

        File var3 = new File(var2, "level.dat");
        if (var3.exists()) {
            try {
                NbtCompound var9 = NbtIo.readCompressed(new FileInputStream(var3));
                NbtCompound var10 = var9.getCompound("Data");
                return new LevelProperties(var10);
            } catch (Exception var7) {
                var7.printStackTrace();
            }
        }

        var3 = new File(var2, "level.dat_old");
        if (var3.exists()) {
            try {
                NbtCompound var4 = NbtIo.readCompressed(new FileInputStream(var3));
                NbtCompound var5 = var4.getCompound("Data");
                return new LevelProperties(var5);
            } catch (Exception var6) {
                var6.printStackTrace();
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void renameLevel(String var1, String var2) {
        File var3 = new File(this.file, var1);
        if (var3.exists()) {
            File var4 = new File(var3, "level.dat");
            if (var4.exists()) {
                try {
                    NbtCompound var5 = NbtIo.readCompressed(new FileInputStream(var4));
                    NbtCompound var6 = var5.getCompound("Data");
                    var6.putString("LevelName", var2);
                    NbtIo.writeCompressed(var5, new FileOutputStream(var4));
                } catch (Exception var7) {
                    var7.printStackTrace();
                }
            }
        }
    }

    @Override
    public void method_255(String var1) {
        File var2 = new File(this.file, var1);
        if (var2.exists()) {
            method_200(var2.listFiles());
            var2.delete();
        }
    }

    protected static void method_200(File[] var0) {
        for (File var4 : var0) {
            if (var4.isDirectory()) {
                System.out.println("Deleting " + var4);
                method_200(var4.listFiles());
            }

            var4.delete();
        }
    }

    @Override
    public SaveHandler createSaveHandler(String var1, boolean var2) {
        return new WorldSaveHandler(this.file, var1, var2);
    }

    @Override
    public boolean needsConversion(String var1) {
        return false;
    }

    @Override
    public boolean convert(String var1, ProgressListener var2) {
        return false;
    }
}

