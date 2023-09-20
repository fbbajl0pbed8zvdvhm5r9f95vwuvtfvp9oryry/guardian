package net.minecraft.server.packs;

import com.google.common.base.Joiner;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import org.slf4j.Logger;

public class PathPackResources extends AbstractPackResources {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Joiner PATH_JOINER = Joiner.on("/");
    private final Path root;

    public PathPackResources(String name, Path root, boolean isBuiltin) {
        super(name, isBuiltin);
        this.root = root;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        FileUtil.validatePath(elements);
        Path path = FileUtil.resolvePath(this.root, List.of(elements));
        return Files.exists(path) ? IoSupplier.create(path) : null;
    }

    public static boolean validatePath(Path path) {
        return true;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
        Path path = this.root.resolve(packType.getDirectory()).resolve(location.getNamespace());
        return getResource(location, path);
    }

    public static IoSupplier<InputStream> getResource(ResourceLocation location, Path path) {
        return FileUtil.decomposePath(location.getPath()).get().map(list -> {
            Path path2 = FileUtil.resolvePath(path, (List<String>)list);
            return returnFileIfExists(path2);
        }, partialResult -> {
            LOGGER.error("Invalid path {}: {}", location, partialResult.message());
            return null;
        });
    }

    @Nullable
    private static IoSupplier<InputStream> returnFileIfExists(Path path) {
        return Files.exists(path) && validatePath(path) ? IoSupplier.create(path) : null;
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, PackResources.ResourceOutput resourceOutput) {
        FileUtil.decomposePath(path).get().ifLeft(list -> {
            Path pathx = this.root.resolve(packType.getDirectory()).resolve(namespace);
            listPath(namespace, pathx, (List<String>)list, resourceOutput);
        }).ifRight(partialResult -> LOGGER.error("Invalid path {}: {}", path, partialResult.message()));
    }

    public static void listPath(String namespace, Path namespacePath, List<String> decomposedPath, PackResources.ResourceOutput resourceOutput) {
        Path path = FileUtil.resolvePath(namespacePath, decomposedPath);

        try (Stream<Path> stream = Files.find(path, Integer.MAX_VALUE, (pathx, basicFileAttributes) -> basicFileAttributes.isRegularFile())) {
            stream.forEach(path2 -> {
                String string2 = PATH_JOINER.join(namespacePath.relativize(path2));
                ResourceLocation resourceLocation = ResourceLocation.tryBuild(namespace, string2);
                if (resourceLocation == null) {
                    Util.logAndPauseIfInIde(String.format(Locale.ROOT, "Invalid path in pack: %s:%s, ignoring", namespace, string2));
                } else {
                    resourceOutput.accept(resourceLocation, IoSupplier.create(path2));
                }
            });
        } catch (NoSuchFileException | NotDirectoryException var10) {
        } catch (IOException iOException) {
            LOGGER.error("Failed to list path {}", path, iOException);
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        Set<String> set = Sets.newHashSet();
        Path path = this.root.resolve(type.getDirectory());

        try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path)) {
            for (Path path2 : directoryStream) {
                String string = path2.getFileName().toString();
                if (ResourceLocation.isValidNamespace(string)) {
                    set.add(string);
                } else {
                    LOGGER.warn("Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", string, this.root);
                }
            }
        } catch (NoSuchFileException | NotDirectoryException var10) {
        } catch (IOException iOException) {
            LOGGER.error("Failed to list path {}", path, iOException);
        }

        return set;
    }

    @Override
    public void close() {
    }

    public static class PathResourcesSupplier implements Pack.ResourcesSupplier {
        private final Path content;
        private final boolean isBuiltin;

        public PathResourcesSupplier(Path content, boolean isBuiltin) {
            this.content = content;
            this.isBuiltin = isBuiltin;
        }

        @Override
        public PackResources openPrimary(String id) {
            return new PathPackResources(id, this.content, this.isBuiltin);
        }

        @Override
        public PackResources openFull(String id, Pack.Info info) {
            PackResources packResources = this.openPrimary(id);
            List<String> list = info.overlays();
            if (list.isEmpty()) {
                return packResources;
            }

            List<PackResources> list2 = new ArrayList<>(list.size());

            for (String string : list) {
                Path path = this.content.resolve(string);
                list2.add(new PathPackResources(id, path, this.isBuiltin));
            }

            return new CompositePackResources(packResources, list2);
        }
    }
}

