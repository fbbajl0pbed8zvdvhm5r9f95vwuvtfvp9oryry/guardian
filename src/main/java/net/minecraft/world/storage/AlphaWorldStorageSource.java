package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AlphaWorldStorageSource implements WorldStorageSource {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File dir;

    public AlphaWorldStorageSource(File file) {
        if (!file.exists()) {
            file.mkdirs();
        }

        this.dir = file;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getName() {
        return "Old Format";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List<WorldSaveInfo> getAll() throws WorldStorageException {
        List<WorldSaveInfo> list = Lists.newArrayList();

        for (int i = 0; i < 5; i++) {
            String string = "World" + (i + 1);
            WorldData worldData = this.getData(string);
            if (worldData != null) {
                list.add(
                    new WorldSaveInfo(
                        string,
                        "",
                        worldData.getLastPlayed(),
                        worldData.getSizeOnDisk(),
                        worldData.getDefaultGamemode(),
                        false,
                        worldData.isHardcore(),
                        worldData.allowCommands()
                    )
                );
            }
        }

        return list;
    }

    @Override
    public void flush() {
    }

    @Override
    public WorldData getData(String string) {
        File file = new File(this.dir, string);
        if (!file.exists()) {
            return null;
        }

        File file2 = new File(file, "level.dat");
        if (file2.exists()) {
            try {
                NbtCompound nbtCompound = NbtIo.readCompressed(new FileInputStream(file2));
                NbtCompound nbtCompound2 = nbtCompound.getCompound("Data");
                return new WorldData(nbtCompound2);
            } catch (Exception exception) {
                LOGGER.error("Exception reading " + file2, exception);
            }
        }

        file2 = new File(file, "level.dat_old");
        if (file2.exists()) {
            try {
                NbtCompound nbtCompound3 = NbtIo.readCompressed(new FileInputStream(file2));
                NbtCompound nbtCompound4 = nbtCompound3.getCompound("Data");
                return new WorldData(nbtCompound4);
            } catch (Exception exception2) {
                LOGGER.error("Exception reading " + file2, exception2);
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void rename(String string, String string2) {
        File file = new File(this.dir, string);
        if (file.exists()) {
            File file2 = new File(file, "level.dat");
            if (file2.exists()) {
                try {
                    NbtCompound nbtCompound = NbtIo.readCompressed(new FileInputStream(file2));
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Data");
                    nbtCompound2.putString("LevelName", string2);
                    NbtIo.writeCompressed(nbtCompound, new FileOutputStream(file2));
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean canCreate(String string) {
        File file = new File(this.dir, string);
        if (file.exists()) {
            return false;
        }

        try {
            file.mkdir();
            file.delete();
            return true;
        } catch (Throwable throwable) {
            LOGGER.warn("Couldn't make new level", throwable);
            return false;
        }
    }

    @Override
    public boolean delete(String string) {
        File file = new File(this.dir, string);
        if (!file.exists()) {
            return true;
        }

        LOGGER.info("Deleting level " + string);

        for (int i = 1; i <= 5; i++) {
            LOGGER.info("Attempt " + i + "...");
            if (deleteFilesAndDirs(file.listFiles())) {
                break;
            }

            LOGGER.warn("Unsuccessful in deleting contents.");
            if (i < 5) {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException var5) {
                }
            }
        }

        return file.delete();
    }

    protected static boolean deleteFilesAndDirs(File[] files) {
        for (int i = 0; i < files.length; i++) {
            File file = files[i];
            LOGGER.debug("Deleting " + file);
            if (file.isDirectory() && !deleteFilesAndDirs(file.listFiles())) {
                LOGGER.warn("Couldn't delete directory " + file);
                return false;
            }

            if (!file.delete()) {
                LOGGER.warn("Couldn't delete file " + file);
                return false;
            }
        }

        return true;
    }

    @Override
    public WorldStorage get(String string, boolean bl) {
        return new AlphaWorldStorage(this.dir, string, bl);
    }

    @Override
    public boolean needsConversion(String string) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isConvertible(String string) {
        return false;
    }

    @Override
    public boolean convert(String string, ProgressListener progressListener) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean exists(String string) {
        File file = new File(this.dir, string);
        return file.isDirectory();
    }
}

