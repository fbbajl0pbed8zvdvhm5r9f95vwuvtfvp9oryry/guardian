package net.minecraft.server.packs;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class VanillaPackResources implements PackResources, ResourceProvider {
    public static Path generatedDir;
    private static final Logger LOGGER = LogManager.getLogger();
    public static Class<?> clientObject;
    private static final Map<PackType, FileSystem> JAR_FILESYSTEM_BY_TYPE = Util.make(Maps.newHashMap(), hashMap -> {
        synchronized (VanillaPackResources.class) {
            for (PackType packType : PackType.values()) {
                URL uRL = VanillaPackResources.class.getResource("/" + packType.getDirectory() + "/.mcassetsroot");

                try {
                    URI uRI = uRL.toURI();
                    if ("jar".equals(uRI.getScheme())) {
                        FileSystem fileSystem;
                        try {
                            fileSystem = FileSystems.getFileSystem(uRI);
                        } catch (Exception exception) {
                            fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                        }

                        hashMap.put(packType, fileSystem);
                    }
                } catch (URISyntaxException | IOException exception2) {
                    LOGGER.error("Couldn't get a list of all vanilla resources", exception2);
                }
            }
        }
    });
    public final PackMetadataSection packMetadata;
    public final Set<String> namespaces;

    public VanillaPackResources(PackMetadataSection packMetadataSection, String... strings) {
        this.packMetadata = packMetadataSection;
        this.namespaces = ImmutableSet.copyOf(strings);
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
    public Collection<ResourceLocation> getResources(PackType type, String namespace, String path, int maxDepth, Predicate<String> filter) {
        Set<ResourceLocation> set = Sets.newHashSet();
        if (generatedDir != null) {
            try {
                getResources(set, maxDepth, namespace, generatedDir.resolve(type.getDirectory()), path, filter);
            } catch (IOException var15) {
            }

            if (type == PackType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = clientObject.getClassLoader().getResources(type.getDirectory() + "/");
                } catch (IOException var14) {
                }

                while (enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        URI uRI = enumeration.nextElement().toURI();
                        if ("file".equals(uRI.getScheme())) {
                            getResources(set, maxDepth, namespace, Paths.get(uRI), path, filter);
                        }
                    } catch (URISyntaxException | IOException var13) {
                    }
                }
            }
        }

        try {
            URL uRL = VanillaPackResources.class.getResource("/" + type.getDirectory() + "/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot, cannot load vanilla resources");
                return set;
            }

            URI uRI2 = uRL.toURI();
            if ("file".equals(uRI2.getScheme())) {
                URL uRL2 = new URL(uRL.toString().substring(0, uRL.toString().length() - ".mcassetsroot".length()));
                Path path2 = Paths.get(uRL2.toURI());
                getResources(set, maxDepth, namespace, path2, path, filter);
            } else if ("jar".equals(uRI2.getScheme())) {
                Path path3 = JAR_FILESYSTEM_BY_TYPE.get(type).getPath("/" + type.getDirectory());
                getResources(set, maxDepth, "minecraft", path3, path, filter);
            } else {
                LOGGER.error("Unsupported scheme {} trying to list vanilla resources (NYI?)", uRI2);
            }
        } catch (FileNotFoundException | NoSuchFileException var11) {
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all vanilla resources", exception);
        }

        return set;
    }

    private static void getResources(
        Collection<ResourceLocation> resourceLocations, int maxDepth, String namespace, Path path, String pathName, Predicate<String> filter
    ) throws IOException {
        Path path2 = path.resolve(namespace);

        try (Stream<Path> stream = Files.walk(path2.resolve(pathName), maxDepth)) {
            stream.filter(pathx -> !pathx.endsWith(".mcmeta") && Files.isRegularFile(pathx) && filter.test(pathx.getFileName().toString()))
                .map(path2x -> new ResourceLocation(namespace, path2.relativize(path2x).toString().replaceAll("\\\\", "/")))
                .forEach(resourceLocations::add);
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

    @Override
    public Resource getResource(final ResourceLocation resourceLocation) throws IOException {
        return new Resource() {
            @Nullable
            InputStream inputStream;

            @Override
            public void close() throws IOException {
                if (this.inputStream != null) {
                    this.inputStream.close();
                }
            }

            @Override
            public ResourceLocation getLocation() {
                return resourceLocation;
            }

            @Override
            public InputStream getInputStream() {
                try {
                    this.inputStream = VanillaPackResources.this.getResource(PackType.CLIENT_RESOURCES, resourceLocation);
                } catch (IOException iOException) {
                    throw new UncheckedIOException("Could not get client resource from vanilla pack", iOException);
                }

                return this.inputStream;
            }

            @Override
            public boolean hasMetadata() {
                return false;
            }

            @Nullable
            @Override
            public <T> T getMetadata(MetadataSectionSerializer<T> serializer) {
                return null;
            }

            @Override
            public String getSourceName() {
                return resourceLocation.toString();
            }
        };
    }
}

