package net.minecraft.resource;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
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
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resource.metadata.PackResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;

public class DefaultResourcePack implements ResourcePack, ResourceFactory {
    @Nullable
    public static Path resourcePath;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static Class<?> resourceClass;
    private static final Map<ResourceType, Path> TYPE_TO_FILE_SYSTEM = Util.make(() -> {
        synchronized (DefaultResourcePack.class) {
            Builder<ResourceType, Path> builder = ImmutableMap.builder();

            for (ResourceType resourceType : ResourceType.values()) {
                String string = "/" + resourceType.getDirectory() + "/.mcassetsroot";
                URL uRL = DefaultResourcePack.class.getResource(string);
                if (uRL == null) {
                    LOGGER.error("File {} does not exist in classpath", string);
                } else {
                    try {
                        URI uRI = uRL.toURI();
                        String string2 = uRI.getScheme();
                        if (!"jar".equals(string2) && !"file".equals(string2)) {
                            LOGGER.warn("Assets URL '{}' uses unexpected schema", uRI);
                        }

                        Path path = getPath(uRI);
                        builder.put(resourceType, path.getParent());
                    } catch (Exception exception) {
                        LOGGER.error("Couldn't resolve path to vanilla assets", exception);
                    }
                }
            }

            return builder.build();
        }
    });
    public final PackResourceMetadata metadata;
    public final Set<String> namespaces;

    private static Path getPath(URI uri) throws IOException {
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
    public Collection<Identifier> findResources(ResourceType type, String namespace, String prefix, Predicate<Identifier> allowedPathPredicate) {
        Set<Identifier> set = Sets.newHashSet();
        if (resourcePath != null) {
            try {
                collectIdentifiers(set, namespace, resourcePath.resolve(type.getDirectory()), prefix, allowedPathPredicate);
            } catch (IOException var12) {
            }

            if (type == ResourceType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = resourceClass.getClassLoader().getResources(type.getDirectory() + "/");
                } catch (IOException var11) {
                }

                while (enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        URI uRI = enumeration.nextElement().toURI();
                        if ("file".equals(uRI.getScheme())) {
                            collectIdentifiers(set, namespace, Paths.get(uRI), prefix, allowedPathPredicate);
                        }
                    } catch (URISyntaxException | IOException var10) {
                    }
                }
            }
        }

        try {
            Path path = TYPE_TO_FILE_SYSTEM.get(type);
            if (path != null) {
                collectIdentifiers(set, namespace, path, prefix, allowedPathPredicate);
            } else {
                LOGGER.error("Can't access assets root for type: {}", type);
            }
        } catch (FileNotFoundException | NoSuchFileException var8) {
        } catch (IOException iOException) {
            LOGGER.error("Couldn't get a list of all vanilla resources", iOException);
        }

        return set;
    }

    private static void collectIdentifiers(
        Collection<Identifier> results, String namespace, Path root, String prefix, Predicate<Identifier> allowedPathPredicate
    ) throws IOException {
        Path path = root.resolve(namespace);

        try (Stream<Path> stream = Files.walk(path.resolve(prefix))) {
            stream.filter(pathx -> !pathx.endsWith(".mcmeta") && Files.isRegularFile(pathx))
                .map(pathx -> new Identifier(namespace, path.relativize(pathx).toString().replaceAll("\\\\", "/")))
                .filter(allowedPathPredicate)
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
                return DefaultResourcePack.this.getName();
            }
        };
    }
}

