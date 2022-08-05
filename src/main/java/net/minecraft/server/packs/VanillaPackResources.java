package net.minecraft.server.packs;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.slf4j.Logger;

public class VanillaPackResources implements PackResources {
    @Nullable
    public static Path generatedDir;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static Class<?> clientObject;
    private static final Map<PackType, Path> ROOT_DIR_BY_TYPE = Util.make(() -> {
        synchronized (VanillaPackResources.class) {
            Builder<PackType, Path> builder = ImmutableMap.builder();

            for (PackType packType : PackType.values()) {
                String string = "/" + packType.getDirectory() + "/.mcassetsroot";
                URL uRL = VanillaPackResources.class.getResource(string);
                if (uRL == null) {
                    LOGGER.error("File {} does not exist in classpath", string);
                } else {
                    try {
                        URI uRI = uRL.toURI();
                        String string2 = uRI.getScheme();
                        if (!"jar".equals(string2) && !"file".equals(string2)) {
                            LOGGER.warn("Assets URL '{}' uses unexpected schema", uRI);
                        }

                        Path path = safeGetPath(uRI);
                        builder.put(packType, path.getParent());
                    } catch (Exception exception) {
                        LOGGER.error("Couldn't resolve path to vanilla assets", exception);
                    }
                }
            }

            return builder.build();
        }
    });
    public final PackMetadataSection packMetadata;
    public final Set<String> namespaces;

    private static Path safeGetPath(URI uri) throws IOException {
        try {
            return Paths.get(uri);
        } catch (FileSystemNotFoundException var3) {
        } catch (Throwable throwable) {
            LOGGER.warn("Unable to get path for: {}", uri, throwable);
        }

        try {
            FileSystems.newFileSystem(uri, Collections.emptyMap());
        } catch (FileSystemAlreadyExistsException var2) {
        }

        return Paths.get(uri);
    }

    public VanillaPackResources(PackMetadataSection packMetadata, String... namespaces) {
        this.packMetadata = packMetadata;
        this.namespaces = ImmutableSet.copyOf(namespaces);
    }

    @Override
    public InputStream getRootResource(String fileName) throws IOException {
        if (!fileName.contains("/") && !fileName.contains("\\")) {
            if (generatedDir != null) {
                Path path = generatedDir.resolve(fileName);
                if (Files.exists(path)) {
                    return Files.newInputStream(path);
                }
            }

            return this.getResourceAsStream(fileName);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    @Override
    public InputStream getResource(PackType type, ResourceLocation location) throws IOException {
        InputStream inputStream = this.getResourceAsStream(type, location);
        if (inputStream != null) {
            return inputStream;
        } else {
            throw new FileNotFoundException(location.getPath());
        }
    }

    @Override
    public Collection<ResourceLocation> getResources(PackType type, String namespace, String path, Predicate<ResourceLocation> filter) {
        Set<ResourceLocation> set = Sets.newHashSet();
        if (generatedDir != null) {
            try {
                getResources(set, namespace, generatedDir.resolve(type.getDirectory()), path, filter);
            } catch (IOException var12) {
            }

            if (type == PackType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = clientObject.getClassLoader().getResources(type.getDirectory() + "/");
                } catch (IOException var11) {
                }

                while (enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        URI uRI = enumeration.nextElement().toURI();
                        if ("file".equals(uRI.getScheme())) {
                            getResources(set, namespace, Paths.get(uRI), path, filter);
                        }
                    } catch (URISyntaxException | IOException var10) {
                    }
                }
            }
        }

        try {
            Path path2 = ROOT_DIR_BY_TYPE.get(type);
            if (path2 != null) {
                getResources(set, namespace, path2, path, filter);
            } else {
                LOGGER.error("Can't access assets root for type: {}", type);
            }
        } catch (FileNotFoundException | NoSuchFileException var8) {
        } catch (IOException iOException) {
            LOGGER.error("Couldn't get a list of all vanilla resources", iOException);
        }

        return set;
    }

    private static void getResources(Collection<ResourceLocation> collection, String namespace, Path path, String string, Predicate<ResourceLocation> predicate) throws IOException {
        Path path2 = path.resolve(namespace);

        try (Stream<Path> stream = Files.walk(path2.resolve(string))) {
            stream.filter(pathx -> !pathx.endsWith(".mcmeta") && Files.isRegularFile(pathx)).<ResourceLocation>mapMulti((path2x, consumer) -> {
                String string2 = path2.relativize(path2x).toString().replaceAll("\\\\", "/");
                ResourceLocation resourceLocation = ResourceLocation.tryBuild(namespace, string2);
                if (resourceLocation == null) {
                    Util.logAndPauseIfInIde(String.format(Locale.ROOT, "Invalid path in datapack: %s:%s, ignoring", namespace, string2));
                } else {
                    consumer.accept(resourceLocation);
                }
            }).filter(predicate).forEach(collection::add);
        }
    }

    @Nullable
    protected InputStream getResourceAsStream(PackType type, ResourceLocation location) {
        String string = createPath(type, location);
        if (generatedDir != null) {
            Path path = generatedDir.resolve(type.getDirectory() + "/" + location.getNamespace() + "/" + location.getPath());
            if (Files.exists(path)) {
                try {
                    return Files.newInputStream(path);
                } catch (IOException var7) {
                }
            }
        }

        try {
            URL uRL = VanillaPackResources.class.getResource(string);
            return isResourceUrlValid(string, uRL) ? uRL.openStream() : null;
        } catch (IOException iOException) {
            return VanillaPackResources.class.getResourceAsStream(string);
        }
    }

    private static String createPath(PackType packType, ResourceLocation location) {
        return "/" + packType.getDirectory() + "/" + location.getNamespace() + "/" + location.getPath();
    }

    private static boolean isResourceUrlValid(String path, @Nullable URL url) throws IOException {
        return url != null && (url.getProtocol().equals("jar") || FolderPackResources.validatePath(new File(url.getFile()), path));
    }

    @Nullable
    protected InputStream getResourceAsStream(String path) {
        return VanillaPackResources.class.getResourceAsStream("/" + path);
    }

    @Override
    public boolean hasResource(PackType type, ResourceLocation location) {
        String string = createPath(type, location);
        if (generatedDir != null) {
            Path path = generatedDir.resolve(type.getDirectory() + "/" + location.getNamespace() + "/" + location.getPath());
            if (Files.exists(path)) {
                return true;
            }
        }

        try {
            URL uRL = VanillaPackResources.class.getResource(string);
            return isResourceUrlValid(string, uRL);
        } catch (IOException var5) {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces(PackType type) {
        return this.namespaces;
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) throws IOException {
        try (InputStream inputStream = this.getRootResource("pack.mcmeta")) {
            if (inputStream != null) {
                T object = AbstractPackResources.getMetadataFromStream(deserializer, inputStream);
                if (object != null) {
                    return object;
                }
            }
        } catch (RuntimeException | FileNotFoundException var7) {
        }

        return (T)(deserializer == PackMetadataSection.SERIALIZER ? this.packMetadata : null);
    }

    @Override
    public String getName() {
        return "Default";
    }

    @Override
    public void close() {
    }

    public ResourceProvider asProvider() {
        return resourceLocation -> Optional.of(new Resource(this.getName(), () -> this.getResource(PackType.CLIENT_RESOURCES, resourceLocation)));
    }
}

