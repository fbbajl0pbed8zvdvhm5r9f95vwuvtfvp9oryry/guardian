package net.minecraft.server.packs.repository;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.linkfs.LinkFileSystem;
import org.slf4j.Logger;

public class FolderRepositorySource implements RepositorySource {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path folder;
    private final PackType packType;
    private final PackSource packSource;

    public FolderRepositorySource(Path folder, PackType packType, PackSource packSource) {
        this.folder = folder;
        this.packType = packType;
        this.packSource = packSource;
    }

    private static String nameFromPath(Path path) {
        return path.getFileName().toString();
    }

    @Override
    public void loadPacks(Consumer<Pack> onLoad) {
        try {
            FileUtil.createDirectoriesSafe(this.folder);
            discoverPacks(
                this.folder,
                false,
                (path, resourcesSupplier) -> {
                    String string = nameFromPath(path);
                    Pack pack = Pack.readMetaAndCreate(
                        "file/" + string, Component.literal(string), false, resourcesSupplier, this.packType, Pack.Position.TOP, this.packSource
                    );
                    if (pack != null) {
                        onLoad.accept(pack);
                    }
                }
            );
        } catch (IOException iOException) {
            LOGGER.warn("Failed to list packs in {}", this.folder, iOException);
        }
    }

    public static void discoverPacks(Path directoryPath, boolean isBuiltin, BiConsumer<Path, Pack.ResourcesSupplier> resources) throws IOException {
        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(directoryPath)) {
            for (Path path : directoryStream) {
                Pack.ResourcesSupplier resourcesSupplier = detectPackResources(path, isBuiltin);
                if (resourcesSupplier != null) {
                    resources.accept(path, resourcesSupplier);
                }
            }
        }
    }

    @Nullable
    public static Pack.ResourcesSupplier detectPackResources(Path directoryPath, boolean isBuiltin) {
        BasicFileAttributes basicFileAttributes;
        try {
            basicFileAttributes = Files.readAttributes(directoryPath, BasicFileAttributes.class);
        } catch (NoSuchFileException noSuchFileException) {
            return null;
        } catch (IOException iOException) {
            LOGGER.warn("Failed to read properties of '{}', ignoring", directoryPath, iOException);
            return null;
        }

        if (basicFileAttributes.isDirectory() && Files.isRegularFile(directoryPath.resolve("pack.mcmeta"))) {
            return string -> new PathPackResources(string, directoryPath, isBuiltin);
        }

        if (basicFileAttributes.isRegularFile() && directoryPath.getFileName().toString().endsWith(".zip")) {
            FileSystem fileSystem = directoryPath.getFileSystem();
            if (fileSystem == FileSystems.getDefault() || fileSystem instanceof LinkFileSystem) {
                File file = directoryPath.toFile();
                return string -> new FilePackResources(string, file, isBuiltin);
            }
        }

        LOGGER.info("Found non-pack entry '{}', ignoring", directoryPath);
        return null;
    }
}

