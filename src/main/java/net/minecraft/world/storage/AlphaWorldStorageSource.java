package net.minecraft.world.storage;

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
import net.minecraft.world.WorldData;

public class AlphaWorldStorageSource implements WorldStorageSource {
    protected final File dir;

    public AlphaWorldStorageSource(File var1) {
        if (!var1.exists()) {
            var1.mkdirs();
        }

        this.dir = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getAll() {
        ArrayList var1 = new ArrayList();

        for (int var2 = 0; var2 < 5; var2++) {
            String var3 = "World" + (var2 + 1);
            WorldData var4 = this.getData(var3);
            if (var4 != null) {
                var1.add(
                    new WorldSaveInfo(
                        var3, "", var4.getLastPlayed(), var4.getSizeOnDisk(), var4.getDefaultGamemode(), false, var4.isHardcore(), var4.allowCommands()
                    )
                );
            }
        }

        return var1;
    }

    @Override
    public void flush() {
    }

    @Override
    public WorldData getData(String var1) {
        File var2 = new File(this.dir, var1);
        if (!var2.exists()) {
            return null;
        }

        File var3 = new File(var2, "level.dat");
        if (var3.exists()) {
            try {
                NbtCompound var9 = NbtIo.readCompressed(new FileInputStream(var3));
                NbtCompound var10 = var9.getCompound("Data");
                return new WorldData(var10);
            } catch (Exception var7) {
                System.out.println("level.dat " + var1);
                var7.printStackTrace();
            }
        }

        var3 = new File(var2, "level.dat_old");
        if (var3.exists()) {
            try {
                NbtCompound var4 = NbtIo.readCompressed(new FileInputStream(var3));
                NbtCompound var5 = var4.getCompound("Data");
                return new WorldData(var5);
            } catch (Exception var6) {
                System.out.println("level.dat_old " + var1);
                var6.printStackTrace();
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void rename(String var1, String var2) {
        File var3 = new File(this.dir, var1);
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
    public boolean delete(String var1) {
        File var2 = new File(this.dir, var1);
        if (!var2.exists()) {
            return true;
        }

        System.out.println("Deleting level " + var1);

        for (int var3 = 1; var3 <= 5; var3++) {
            System.out.println("Attempt " + var3 + "...");
            if (deleteFilesAndDirs(var2.listFiles())) {
                break;
            }

            System.out.println("Unsuccessful in deleting contents.");
            if (var3 < 5) {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException var5) {
                }
            }
        }

        return var2.delete();
    }

    protected static boolean deleteFilesAndDirs(File[] var0) {
        for (int var1 = 0; var1 < var0.length; var1++) {
            File var2 = var0[var1];
            System.out.println("Deleting " + var2);
            if (var2.isDirectory() && !deleteFilesAndDirs(var2.listFiles())) {
                System.out.println("Couldn't delete directory " + var2);
                return false;
            }

            if (!var2.delete()) {
                System.out.println("Couldn't delete file " + var2);
                return false;
            }
        }

        return true;
    }

    @Override
    public WorldStorage get(String var1, boolean var2) {
        return new AlphaWorldStorage(this.dir, var1, var2);
    }

    @Override
    public boolean needsConversion(String var1) {
        return false;
    }

    @Override
    public boolean convert(String var1, ProgressListener var2) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean exists(String var1) {
        File var2 = new File(this.dir, var1);
        return var2.isDirectory();
    }
}

