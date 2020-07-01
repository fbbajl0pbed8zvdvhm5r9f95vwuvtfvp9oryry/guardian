package net.minecraft;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.pack.AbstractPackScreen;

@Environment(EnvType.CLIENT)
class class_5375$class_5426 implements AutoCloseable {
    private final WatchService field_25790;
    private final Path field_25791;

    public class_5375$class_5426(File file) throws IOException {
        this.field_25791 = file.toPath();
        this.field_25790 = this.field_25791.getFileSystem().newWatchService();

        try {
            this.method_30294(this.field_25791);

            try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(this.field_25791)) {
                for (Path path : directoryStream) {
                    if (Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                        this.method_30294(path);
                    }
                }
            }
        } catch (Exception exception) {
            this.field_25790.close();
            throw exception;
        }
    }

    @Nullable
    public static class_5375$class_5426 method_30293(File file) {
        try {
            return new class_5375$class_5426(file);
        } catch (IOException iOException) {
            AbstractPackScreen.method_30290().warn("Failed to initialize pack directory {} monitoring", file, iOException);
            return null;
        }
    }

    private void method_30294(Path path) throws IOException {
        path.register(this.field_25790, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
    }

    public boolean method_30292() throws IOException {
        boolean bl = false;

        WatchKey watchKey;
        while ((watchKey = this.field_25790.poll()) != null) {
            for (WatchEvent<?> watchEvent : watchKey.pollEvents()) {
                bl = true;
                if (watchKey.watchable() == this.field_25791 && watchEvent.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                    Path path = this.field_25791.resolve((Path)watchEvent.context());
                    if (Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                        this.method_30294(path);
                    }
                }
            }

            watchKey.reset();
        }

        return bl;
    }

    @Override
    public void close() throws IOException {
        this.field_25790.close();
    }
}

