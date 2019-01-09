package net.minecraft.world.storage;

import java.io.BufferedOutputStream;
import java.io.File;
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
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.exception.WorldStorageException;

public interface WorldStorageSource {
    DateTimeFormatter FORMATTER = new DateTimeFormatterBuilder()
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

    @Environment(EnvType.CLIENT)
    default long makeBackup(String string) throws IOException {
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
            zipOutputStream.close();
        }

        return Files.size(path3);
    }

    @Environment(EnvType.CLIENT)
    String getName();

    WorldStorage get(String string, @Nullable MinecraftServer minecraftServer);

    @Nullable
    WorldData getData(String string);

    @Environment(EnvType.CLIENT)
    List<WorldSaveInfo> getAll() throws WorldStorageException;

    @Environment(EnvType.CLIENT)
    void flush();

    @Environment(EnvType.CLIENT)
    boolean canCreate(String string);

    @Environment(EnvType.CLIENT)
    boolean delete(String string);

    @Environment(EnvType.CLIENT)
    void rename(String string, String string2);

    @Environment(EnvType.CLIENT)
    boolean isConvertible(String string);

    boolean needsConversion(String string);

    boolean convert(String string, ProgressListener progressListener);

    @Environment(EnvType.CLIENT)
    boolean exists(String string);

    File getFile(String string, String string2);

    @Environment(EnvType.CLIENT)
    Path getPath(String string);

    @Environment(EnvType.CLIENT)
    Path getBackupDir();
}

