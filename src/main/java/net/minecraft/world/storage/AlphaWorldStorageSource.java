package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AlphaWorldStorageSource implements WorldStorageSource {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Path dir;
    protected final Path backupDir;
    protected final DataFixer datafixer;

    public AlphaWorldStorageSource(Path path, Path path2, DataFixer dataFixer) {
        this.datafixer = dataFixer;

        try {
            Files.createDirectories(Files.exists(path) ? path.toRealPath() : path);
        } catch (IOException iOException) {
            throw new RuntimeException(iOException);
        }

        this.dir = path;
        this.backupDir = path2;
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
                list.add(new WorldSaveInfo(worldData, string, "", worldData.getSizeOnDisk(), false));
            }
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void flush() {
    }

    @Nullable
    @Override
    public WorldData getData(String string) {
        File file = new File(this.dir.toFile(), string);
        if (!file.exists()) {
            return null;
        }

        File file2 = new File(file, "level.dat");
        if (file2.exists()) {
            WorldData worldData = readData(file2, this.datafixer);
            if (worldData != null) {
                return worldData;
            }
        }

        file2 = new File(file, "level.dat_old");
        return file2.exists() ? readData(file2, this.datafixer) : null;
    }

    @Nullable
    public static WorldData readData(File file, DataFixer dataFixer) {
        try {
            NbtCompound nbtCompound = NbtIo.readCompressed(new FileInputStream(file));
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Data");
            NbtCompound nbtCompound3 = nbtCompound2.contains("Player", 10) ? nbtCompound2.getCompound("Player") : null;
            nbtCompound2.remove("Player");
            int i = nbtCompound2.contains("DataVersion", 99) ? nbtCompound2.getInt("DataVersion") : -1;
            return new WorldData(NbtUtils.fix(dataFixer, DataFixTypes.LEVEL, nbtCompound2, i), dataFixer, i, nbtCompound3);
        } catch (Exception exception) {
            LOGGER.error("Exception reading {}", file, exception);
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void rename(String string, String string2) {
        File file = new File(this.dir.toFile(), string);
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
        File file = new File(this.dir.toFile(), string);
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean delete(String string) {
        File file = new File(this.dir.toFile(), string);
        if (!file.exists()) {
            return true;
        }

        LOGGER.info("Deleting level {}", string);

        for (int i = 1; i <= 5; i++) {
            LOGGER.info("Attempt {}...", i);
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

    @Environment(EnvType.CLIENT)
    protected static boolean deleteFilesAndDirs(File[] files) {
        for (File file : files) {
            LOGGER.debug("Deleting {}", file);
            if (file.isDirectory() && !deleteFilesAndDirs(file.listFiles())) {
                LOGGER.warn("Couldn't delete directory {}", file);
                return false;
            }

            if (!file.delete()) {
                LOGGER.warn("Couldn't delete file {}", file);
                return false;
            }
        }

        return true;
    }

    @Override
    public WorldStorage get(String string, @Nullable MinecraftServer minecraftServer) {
        return new AlphaWorldStorage(this.dir.toFile(), string, minecraftServer, this.datafixer);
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

    @Override
    public File getFile(String string, String string2) {
        return this.dir.resolve(string).resolve(string2).toFile();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean exists(String string) {
        return Files.isDirectory(this.dir.resolve(string));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Path getPath(String string) {
        return this.dir.resolve(string);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Path getBackupDir() {
        return this.backupDir;
    }
}

