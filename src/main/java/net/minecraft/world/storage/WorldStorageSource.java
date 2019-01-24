package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.SignStyle;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldStorageSource {
    private static final Logger f_75413794 = LogManager.getLogger();
    private static final DateTimeFormatter FORMATTER = new DateTimeFormatterBuilder()
        .appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD)
        .appendLiteral('-')
        .appendValue(ChronoField.MONTH_OF_YEAR, 2)
        .appendLiteral('-')
        .appendValue(ChronoField.DAY_OF_MONTH, 2)
        .appendLiteral('_')
        .appendValue(ChronoField.HOUR_OF_DAY, 2)
        .appendLiteral('-')
        .appendValue(ChronoField.MINUTE_OF_HOUR, 2)
        .appendLiteral('-')
        .appendValue(ChronoField.SECOND_OF_MINUTE, 2)
        .toFormatter();
    private final Path f_71000448;
    private final Path f_54119716;
    private final DataFixer f_36424019;

    public WorldStorageSource(Path path, Path path2, DataFixer dataFixer) {
        this.f_36424019 = dataFixer;

        try {
            Files.createDirectories(Files.exists(path) ? path.toRealPath() : path);
        } catch (IOException iOException) {
            throw new RuntimeException(iOException);
        }

        this.f_71000448 = path;
        this.f_54119716 = path2;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return "Anvil";
    }

    @Environment(EnvType.CLIENT)
    public List<WorldSaveInfo> getAll() throws WorldStorageException {
        if (!Files.isDirectory(this.f_71000448)) {
            throw new WorldStorageException(new TranslatableText("selectWorld.load_folder_access").getString());
        }

        List<WorldSaveInfo> list = Lists.newArrayList();
        File[] files = this.f_71000448.toFile().listFiles();

        for (File file : files) {
            if (file.isDirectory()) {
                String string = file.getName();
                WorldData worldData = this.needsConversion(string);
                if (worldData != null && (worldData.getVersion() == 19132 || worldData.getVersion() == 19133)) {
                    boolean bl = worldData.getVersion() != this.m_30642343();
                    String string2 = worldData.getName();
                    if (StringUtils.isEmpty(string2)) {
                        string2 = string;
                    }

                    long l = 0L;
                    list.add(new WorldSaveInfo(worldData, string, string2, 0L, bl));
                }
            }
        }

        return list;
    }

    private int m_30642343() {
        return 19133;
    }

    public AlphaWorldStorage get(String string, @Nullable MinecraftServer minecraftServer) {
        return m_49603994(this.f_71000448, this.f_36424019, string, minecraftServer);
    }

    protected static AlphaWorldStorage m_49603994(Path path, DataFixer dataFixer, String string, @Nullable MinecraftServer minecraftServer) {
        return new AlphaWorldStorage(path.toFile(), string, minecraftServer, dataFixer);
    }

    public boolean isConvertible(String string) {
        WorldData worldData = this.needsConversion(string);
        return worldData != null && worldData.getVersion() != this.m_30642343();
    }

    public boolean m_42636472(String string, ProgressListener progressListener) {
        return AnvilWorldStorageSource.m_49902149(this.f_71000448, this.f_36424019, string, progressListener);
    }

    @Nullable
    public WorldData needsConversion(String string) {
        return m_74577467(this.f_71000448, this.f_36424019, string);
    }

    @Nullable
    protected static WorldData m_74577467(Path path, DataFixer dataFixer, String string) {
        File file = new File(path.toFile(), string);
        if (!file.exists()) {
            return null;
        }

        File file2 = new File(file, "level.dat");
        if (file2.exists()) {
            WorldData worldData = m_08031801(file2, dataFixer);
            if (worldData != null) {
                return worldData;
            }
        }

        file2 = new File(file, "level.dat_old");
        return file2.exists() ? m_08031801(file2, dataFixer) : null;
    }

    @Nullable
    public static WorldData m_08031801(File file, DataFixer dataFixer) {
        try {
            NbtCompound nbtCompound = NbtIo.readCompressed(new FileInputStream(file));
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Data");
            NbtCompound nbtCompound3 = nbtCompound2.contains("Player", 10) ? nbtCompound2.getCompound("Player") : null;
            nbtCompound2.remove("Player");
            int i = nbtCompound2.contains("DataVersion", 99) ? nbtCompound2.getInt("DataVersion") : -1;
            return new WorldData(NbtUtils.fix(dataFixer, DataFixTypes.LEVEL, nbtCompound2, i), dataFixer, i, nbtCompound3);
        } catch (Exception exception) {
            f_75413794.error("Exception reading {}", file, exception);
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public void rename(String string, String string2) {
        File file = new File(this.f_71000448.toFile(), string);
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
    public boolean canCreate(String string) {
        File file = new File(this.f_71000448.toFile(), string);
        if (file.exists()) {
            return false;
        }

        try {
            file.mkdir();
            file.delete();
            return true;
        } catch (Throwable throwable) {
            f_75413794.warn("Couldn't make new level", throwable);
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean delete(String string) {
        File file = new File(this.f_71000448.toFile(), string);
        if (!file.exists()) {
            return true;
        }

        f_75413794.info("Deleting level {}", string);

        for (int i = 1; i <= 5; i++) {
            f_75413794.info("Attempt {}...", i);
            if (m_37850419(file.listFiles())) {
                break;
            }

            f_75413794.warn("Unsuccessful in deleting contents.");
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
    private static boolean m_37850419(File[] files) {
        for (File file : files) {
            f_75413794.debug("Deleting {}", file);
            if (file.isDirectory() && !m_37850419(file.listFiles())) {
                f_75413794.warn("Couldn't delete directory {}", file);
                return false;
            }

            if (!file.delete()) {
                f_75413794.warn("Couldn't delete file {}", file);
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean exists(String string) {
        return Files.isDirectory(this.f_71000448.resolve(string));
    }

    public File getFile(String string, String string2) {
        return this.f_71000448.resolve(string).resolve(string2).toFile();
    }

    @Environment(EnvType.CLIENT)
    private Path getPath(String string) {
        return this.f_71000448.resolve(string);
    }

    @Environment(EnvType.CLIENT)
    public Path getBackupDir() {
        return this.f_54119716;
    }

    @Environment(EnvType.CLIENT)
    public long makeBackup(String string) throws IOException {
        final Path path = this.getPath(string);
        String string2 = LocalDateTime.now().format(FORMATTER) + "_" + string;
        int i = 0;
        Path path2 = this.getBackupDir();

        try {
            Files.createDirectories(Files.exists(path2) ? path2.toRealPath() : path2);
        } catch (IOException iOException) {
            throw new RuntimeException(iOException);
        }

        Path path3;
        do {
            path3 = path2.resolve(string2 + (i++ > 0 ? "_" + i : "") + ".zip");
        } while (Files.exists(path3));

        try (final ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(path3.toFile())))) {
            final Path path4 = Paths.get(string);
            Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                public FileVisitResult visitFile(Path pathx, BasicFileAttributes basicFileAttributes) throws IOException {
                    String stringx = path4.resolve(path.relativize(path)).toString().replace('\\', '/');
                    ZipEntry zipEntry = new ZipEntry(stringx);
                    zipOutputStream.putNextEntry(zipEntry);
                    com.google.common.io.Files.asByteSource(path.toFile()).copyTo(zipOutputStream);
                    zipOutputStream.closeEntry();
                    return FileVisitResult.CONTINUE;
                }
            });
        }

        return Files.size(path3);
    }
}

