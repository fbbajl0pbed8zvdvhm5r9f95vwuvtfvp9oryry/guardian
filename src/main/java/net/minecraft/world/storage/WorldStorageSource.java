package net.minecraft.world.storage;

import com.google.common.collect.ImmutableMap;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.SignStyle;
import java.time.temporal.ChronoField;
import java.util.List;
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
    default long makeBackup(String string) {
        final Path path = this.getPath(string);
        String string2 = LocalDateTime.now().format(FORMATTER) + "_" + string;
        int i = 0;
        Path path2 = this.getBackupDir();

        try {
            Files.createDirectories(path2);
        } catch (IOException iOException) {
            throw new RuntimeException(iOException);
        }

        Path path3;
        do {
            path3 = path2.resolve(string2 + (i++ > 0 ? "_" + i : "") + ".zip");
        } while (Files.exists(path3));

        URI uRI = path3.toUri();

        URI uRI2;
        try {
            uRI2 = new URI("jar:" + uRI.getScheme(), uRI.getPath(), null);
        } catch (URISyntaxException uRISyntaxException) {
            throw new RuntimeException(uRISyntaxException);
        }

        try {
            new ZipOutputStream(new FileOutputStream(path3.toFile())).close();

            try (FileSystem fileSystem = FileSystems.newFileSystem(uRI2, ImmutableMap.of())) {
                final Path path4 = fileSystem.getPath("/");
                Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
                    public FileVisitResult visitFile(Path pathx, BasicFileAttributes basicFileAttributes) throws IOException {
                        Path path2x = path4.resolve(path.relativize(path).toString());
                        Files.createDirectories(path2x.getParent());
                        Files.copy(path, path2x, StandardCopyOption.COPY_ATTRIBUTES);
                        return FileVisitResult.CONTINUE;
                    }
                });
            }

            return Files.size(path3);
        } catch (IOException iOException2) {
            throw new RuntimeException(iOException2);
        }
    }

    @Environment(EnvType.CLIENT)
    String getName();

    WorldStorage get(String string, @Nullable MinecraftServer minecraftServer);

    boolean needsConversion(String string);

    @Environment(EnvType.CLIENT)
    List<WorldSaveInfo> getAll() throws WorldStorageException;

    @Environment(EnvType.CLIENT)
    void flush();

    @Nullable
    @Environment(EnvType.CLIENT)
    WorldData getData(String string);

    @Environment(EnvType.CLIENT)
    boolean canCreate(String string);

    @Environment(EnvType.CLIENT)
    boolean delete(String string);

    @Environment(EnvType.CLIENT)
    void rename(String string, String string2);

    @Environment(EnvType.CLIENT)
    boolean isConvertible(String string);

    boolean convert(String string, ProgressListener progressListener);

    File getFile(String string, String string2);

    @Environment(EnvType.CLIENT)
    boolean exists(String string);

    @Environment(EnvType.CLIENT)
    Path getPath(String string);

    @Environment(EnvType.CLIENT)
    Path getBackupDir();
}

