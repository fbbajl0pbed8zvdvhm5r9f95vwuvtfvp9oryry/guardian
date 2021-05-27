package net.minecraft;

import com.google.common.collect.ImmutableMap;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_6397 implements Closeable {
    private static final Logger field_33864 = LogManager.getLogger();
    private final Path field_33865;
    private final Path field_33866;
    private final FileSystem field_33867;

    public class_6397(Path path) {
        this.field_33865 = path;
        this.field_33866 = path.resolveSibling(path.getFileName().toString() + "_tmp");

        try {
            this.field_33867 = Util.field_33859.newFileSystem(this.field_33866, ImmutableMap.of("create", "true"));
        } catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }

    public void method_37163(Path path, String string) {
        try {
            Path path2 = this.field_33867.getPath(File.separator);
            Path path3 = path2.resolve(path.toString());
            Files.createDirectories(path3.getParent());
            Files.write(path3, string.getBytes(StandardCharsets.UTF_8));
        } catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }

    public void method_37162(Path path, File file) {
        try {
            Path path2 = this.field_33867.getPath(File.separator);
            Path path3 = path2.resolve(path.toString());
            Files.createDirectories(path3.getParent());
            Files.copy(file.toPath(), path3);
        } catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }

    public void method_37161(Path path) {
        try {
            Path path2 = this.field_33867.getPath(File.separator);
            if (Files.isRegularFile(path)) {
                Path path3 = path2.resolve(path.getParent().relativize(path).toString());
                Files.copy(path3, path);
            } else {
                try (Stream<Path> stream = Files.find(path, Integer.MAX_VALUE, (pathx, basicFileAttributes) -> basicFileAttributes.isRegularFile())) {
                    for (Path path4 : stream.collect(Collectors.toList())) {
                        Path path5 = path2.resolve(path.relativize(path4).toString());
                        Files.createDirectories(path5.getParent());
                        Files.copy(path4, path5);
                    }
                }
            }
        } catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }

    @Override
    public void close() {
        try {
            this.field_33867.close();
            Files.move(this.field_33866, this.field_33865);
            field_33864.info("Compressed to {}", this.field_33865);
        } catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }
}

