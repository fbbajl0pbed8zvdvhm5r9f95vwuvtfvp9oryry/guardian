package net.minecraft.server.packs;

import com.google.common.base.Joiner;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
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

    public PathPackResources(String string, Path path, boolean bl) {
        super(string, bl);
        this.root = path;
    }

    @Nullable
    public IoSupplier<InputStream> getRootResource(String... strings) {
        FileUtil.validatePath(strings);
        Path path = FileUtil.resolvePath(this.root, List.of(strings));
        return Files.exists(path, new LinkOption[0]) ? IoSupplier.create(path) : null;
    }

    public static boolean validatePath(Path path) {
        return true;
    }

    @Nullable
    public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation resourceLocation) {
        Path path = this.root.resolve(packType.getDirectory()).resolve(resourceLocation.getNamespace());
        return getResource(resourceLocation, path);
    }

    public static IoSupplier<InputStream> getResource(ResourceLocation resourceLocation, Path path) {
        return (IoSupplier)FileUtil.decomposePath(resourceLocation.getPath()).get().map((list) -> {
            Path path2 = FileUtil.resolvePath(path, list);
            return returnFileIfExists(path2);
        }, (partialResult) -> {
            LOGGER.error((String)"Invalid path {}: {}", (Object)resourceLocation, (Object)partialResult.message());
            return null;
        });
    }

    @Nullable
    private static IoSupplier<InputStream> returnFileIfExists(Path path) {
        return Files.exists(path, new LinkOption[0]) && validatePath(path) ? IoSupplier.create(path) : null;
    }

    public void listResources(PackType packType, String string, String string2, PackResources.ResourceOutput resourceOutput) {
        FileUtil.decomposePath(string2).get().ifLeft((list) -> {
            Path path = this.root.resolve(packType.getDirectory()).resolve(string);
            listPath(string, path, list, resourceOutput);
        }).ifRight((partialResult) -> {
            LOGGER.error((String)"Invalid path {}: {}", (Object)string2, (Object)partialResult.message());
        });
    }

    public static void listPath(String string, Path path, List<String> list, PackResources.ResourceOutput resourceOutput) {
        Path path2 = FileUtil.resolvePath(path, list);

        try {
            Stream<Path> stream = Files.find(path2, Integer.MAX_VALUE, (pathx, basicFileAttributes) -> {
                return basicFileAttributes.isRegularFile();
            }, new FileVisitOption[0]);

            try {
                stream.forEach((path2x) -> {
                    String string2 = PATH_JOINER.join((Iterable)path.relativize(path2x));
                    ResourceLocation resourceLocation = ResourceLocation.tryBuild(string, string2);
                    if (resourceLocation == null) {
                        Util.logAndPauseIfInIde(String.format(Locale.ROOT, "Invalid path in pack: %s:%s, ignoring", string, string2));
                    } else {
                        resourceOutput.accept(resourceLocation, IoSupplier.create(path2x));
                    }

                });
            } catch (Throwable var9) {
                if (stream != null) {
                    try {
                        stream.close();
                    } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                    }
                }

                throw var9;
            }

            if (stream != null) {
                stream.close();
            }
        } catch (NotDirectoryException | NoSuchFileException var10) {
        } catch (IOException var11) {
            LOGGER.error((String)"Failed to list path {}", (Object)path2, (Object)var11);
        }

    }

    public Set<String> getNamespaces(PackType packType) {
        Set<String> set = Sets.newHashSet();
        Path path = this.root.resolve(packType.getDirectory());

        try {
            DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path);

            try {
                Iterator var5 = directoryStream.iterator();

                while(var5.hasNext()) {
                    Path path2 = (Path)var5.next();
                    String string = path2.getFileName().toString();
                    if (ResourceLocation.isValidNamespace(string)) {
                        set.add(string);
                    } else {
                        LOGGER.warn((String)"Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", (Object)string, (Object)this.root);
                    }
                }
            } catch (Throwable var9) {
                if (directoryStream != null) {
                    try {
                        directoryStream.close();
                    } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                    }
                }

                throw var9;
            }

            if (directoryStream != null) {
                directoryStream.close();
            }
        } catch (NotDirectoryException | NoSuchFileException var10) {
        } catch (IOException var11) {
            LOGGER.error((String)"Failed to list path {}", (Object)path, (Object)var11);
        }

        return set;
    }

    public void close() {
    }

    public static class PathResourcesSupplier implements Pack.ResourcesSupplier {
        private final Path content;
        private final boolean isBuiltin;

        public PathResourcesSupplier(Path path, boolean bl) {
            this.content = path;
            this.isBuiltin = bl;
        }

        public PackResources openPrimary(String string) {
            return new PathPackResources(string, this.content, this.isBuiltin);
        }

        public PackResources openFull(String string, Pack.Info info) {
            PackResources packResources = this.openPrimary(string);
            List<String> list = info.overlays();
            if (list.isEmpty()) {
                return packResources;
            } else {
                List<PackResources> list2 = new ArrayList(list.size());
                Iterator var6 = list.iterator();

                while(var6.hasNext()) {
                    String string2 = (String)var6.next();
                    Path path = this.content.resolve(string2);
                    list2.add(new PathPackResources(string, path, this.isBuiltin));
                }

                return new CompositePackResources(packResources, list2);
            }
        }
    }
}

