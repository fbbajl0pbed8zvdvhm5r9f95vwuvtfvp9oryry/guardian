package net.minecraft.resource;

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
import net.minecraft.resource.metadata.PackResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DefaultResourcePack implements ResourcePack, ResourceFactory {
    public static Path resourcePath;
    private static final Logger LOGGER = LogManager.getLogger();
    public static Class<?> resourceClass;
    private static final Map<ResourceType, FileSystem> TYPE_TO_FILE_SYSTEM = Util.make(Maps.newHashMap(), hashMap -> {
        synchronized (DefaultResourcePack.class) {
            for (ResourceType resourceType : ResourceType.values()) {
                URL uRL = DefaultResourcePack.class.getResource("/" + resourceType.getDirectory() + "/.mcassetsroot");

                try {
                    URI uRI = uRL.toURI();
                    String string = uRI.getScheme();
                    FileSystem fileSystem;
                    if ("jar".equals(string)) {
                        try {
                            fileSystem = FileSystems.getFileSystem(uRI);
                        } catch (Throwable throwable) {
                            LOGGER.warn("Unable to create a jar-filesystem for: {}: {}", uRI, throwable.toString());
                            fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                        }
                    } else {
                        if ("file".equals(string)) {
                            continue;
                        }

                        LOGGER.warn("Creating empty filesystem for: {}", uRI);
                        fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                    }

                    hashMap.put(resourceType, fileSystem);
                } catch (URISyntaxException | IOException exception) {
                    LOGGER.error("Couldn't get a list of all vanilla resources", exception);
                }
            }
        }
    });
    public final PackResourceMetadata metadata;
    public final Set<String> namespaces;

    public DefaultResourcePack(PackResourceMetadata metadata, String... namespaces) {
        this.metadata = metadata;
        this.namespaces = ImmutableSet.copyOf(namespaces);
    }

    @Override
    public InputStream openRoot(String fileName) throws IOException {
        if (!fileName.contains("/") && !fileName.contains("\\")) {
            if (resourcePath != null) {
                Path path = resourcePath.resolve(fileName);
                if (Files.exists(path)) {
                    return Files.newInputStream(path);
                }
            }

            return this.getInputStream(fileName);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    @Override
    public InputStream open(ResourceType type, Identifier id) throws IOException {
        InputStream inputStream = this.findInputStream(type, id);
        if (inputStream != null) {
            return inputStream;
        } else {
            throw new FileNotFoundException(id.getPath());
        }
    }

    @Override
    public Collection<Identifier> findResources(ResourceType type, String namespace, String prefix, int maxDepth, Predicate<String> pathFilter) {
        Set<Identifier> set = Sets.newHashSet();
        if (resourcePath != null) {
            try {
                getIdentifiers(set, maxDepth, namespace, resourcePath.resolve(type.getDirectory()), prefix, pathFilter);
            } catch (IOException var15) {
            }

            if (type == ResourceType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = resourceClass.getClassLoader().getResources(type.getDirectory() + "/");
                } catch (IOException var14) {
                }

                while (enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        URI uRI = enumeration.nextElement().toURI();
                        if ("file".equals(uRI.getScheme())) {
                            getIdentifiers(set, maxDepth, namespace, Paths.get(uRI), prefix, pathFilter);
                        }
                    } catch (URISyntaxException | IOException var13) {
                    }
                }
            }
        }

        try {
            URL uRL = DefaultResourcePack.class.getResource("/" + type.getDirectory() + "/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot, cannot load vanilla resources");
                return set;
            }

            URI uRI2 = uRL.toURI();
            if ("file".equals(uRI2.getScheme())) {
                URL uRL2 = new URL(uRL.toString().substring(0, uRL.toString().length() - ".mcassetsroot".length()));
                Path path = Paths.get(uRL2.toURI());
                getIdentifiers(set, maxDepth, namespace, path, prefix, pathFilter);
            } else if ("jar".equals(uRI2.getScheme())) {
                Path path2 = TYPE_TO_FILE_SYSTEM.get(type).getPath("/" + type.getDirectory());
                getIdentifiers(set, maxDepth, "minecraft", path2, prefix, pathFilter);
            } else {
                LOGGER.error("Unsupported scheme {} trying to list vanilla resources (NYI?)", uRI2);
            }
        } catch (FileNotFoundException | NoSuchFileException var11) {
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all vanilla resources", exception);
        }

        return set;
    }

    private static void getIdentifiers(Collection<Identifier> results, int maxDepth, String namespace, Path root, String prefix, Predicate<String> pathFilter) throws IOException {
        Path path = root.resolve(namespace);

        try (Stream<Path> stream = Files.walk(path.resolve(prefix), maxDepth)) {
            stream.filter(pathx -> !pathx.endsWith(".mcmeta") && Files.isRegularFile(pathx) && pathFilter.test(pathx.getFileName().toString()))
                .map(pathx -> new Identifier(namespace, path.relativize(pathx).toString().replaceAll("\\\\", "/")))
                .forEach(results::add);
        }
    }

    @Nullable
    protected InputStream findInputStream(ResourceType type, Identifier id) {
        String string = getPath(type, id);
        if (resourcePath != null) {
            Path path = resourcePath.resolve(type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath());
            if (Files.exists(path)) {
                try {
                    return Files.newInputStream(path);
                } catch (IOException var7) {
                }
            }
        }

        try {
            URL uRL = DefaultResourcePack.class.getResource(string);
            return isValidUrl(string, uRL) ? uRL.openStream() : null;
        } catch (IOException iOException) {
            return DefaultResourcePack.class.getResourceAsStream(string);
        }
    }

    private static String getPath(ResourceType type, Identifier id) {
        return "/" + type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath();
    }

    private static boolean isValidUrl(String fileName, @Nullable URL url) throws IOException {
        return url != null && (url.getProtocol().equals("jar") || DirectoryResourcePack.isValidPath(new File(url.getFile()), fileName));
    }

    @Nullable
    protected InputStream getInputStream(String path) {
        return DefaultResourcePack.class.getResourceAsStream("/" + path);
    }

    @Override
    public boolean contains(ResourceType type, Identifier id) {
        String string = getPath(type, id);
        if (resourcePath != null) {
            Path path = resourcePath.resolve(type.getDirectory() + "/" + id.getNamespace() + "/" + id.getPath());
            if (Files.exists(path)) {
                return true;
            }
        }

        try {
            URL uRL = DefaultResourcePack.class.getResource(string);
            return isValidUrl(string, uRL);
        } catch (IOException var5) {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces(ResourceType type) {
        return this.namespaces;
    }

    @Nullable
    @Override
    public <T> T parseMetadata(ResourceMetadataReader<T> metaReader) throws IOException {
        try (InputStream inputStream = this.openRoot("pack.mcmeta")) {
            if (inputStream != null) {
                T object = AbstractFileResourcePack.parseMetadata(metaReader, inputStream);
                if (object != null) {
                    return object;
                }
            }
        } catch (RuntimeException | FileNotFoundException var7) {
        }

        return (T)(metaReader == PackResourceMetadata.READER ? this.metadata : null);
    }

    @Override
    public String getName() {
        return "Default";
    }

    @Override
    public void close() {
    }

    @Override
    public Resource getResource(final Identifier id) throws IOException {
        return new Resource() {
            @Nullable
            InputStream stream;

            @Override
            public void close() throws IOException {
                if (this.stream != null) {
                    this.stream.close();
                }
            }

            @Override
            public Identifier getId() {
                return id;
            }

            @Override
            public InputStream getInputStream() {
                try {
                    this.stream = DefaultResourcePack.this.open(ResourceType.CLIENT_RESOURCES, id);
                } catch (IOException iOException) {
                    throw new UncheckedIOException("Could not get client resource from vanilla pack", iOException);
                }

                return this.stream;
            }

            @Override
            public boolean hasMetadata() {
                return false;
            }

            @Nullable
            @Override
            public <T> T getMetadata(ResourceMetadataReader<T> metaReader) {
                return null;
            }

            @Override
            public String getResourcePackName() {
                return id.toString();
            }
        };
    }
}

