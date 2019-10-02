package net.minecraft.resource;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;
import net.minecraft.util.SystemUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DefaultResourcePack implements ResourcePack {
    public static Path resourcePath;
    private static final Logger LOGGER = LogManager.getLogger();
    public static Class<?> resourceClass;
    private static final Map<ResourceType, FileSystem> typeToFileSystem = SystemUtil.consume(Maps.newHashMap(), hashMap -> {
        synchronized (DefaultResourcePack.class) {
            for (ResourceType resourceType : ResourceType.values()) {
                URL uRL = DefaultResourcePack.class.getResource("/" + resourceType.getDirectory() + "/.mcassetsroot");

                try {
                    URI uRI = uRL.toURI();
                    if ("jar".equals(uRI.getScheme())) {
                        FileSystem fileSystem;
                        try {
                            fileSystem = FileSystems.getFileSystem(uRI);
                        } catch (FileSystemNotFoundException fileSystemNotFoundException) {
                            fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                        }

                        hashMap.put(resourceType, fileSystem);
                    }
                } catch (URISyntaxException | IOException exception) {
                    LOGGER.error("Couldn't get a list of all vanilla resources", exception);
                }
            }
        }
    });
    public final Set<String> namespaces;

    public DefaultResourcePack(String... strings) {
        this.namespaces = ImmutableSet.copyOf(strings);
    }

    @Override
    public InputStream openRoot(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            if (resourcePath != null) {
                Path path = resourcePath.resolve(string);
                if (Files.exists(path)) {
                    return Files.newInputStream(path);
                }
            }

            return this.getInputStream(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    @Override
    public InputStream open(ResourceType resourceType, Identifier identifier) throws IOException {
        InputStream inputStream = this.findInputStream(resourceType, identifier);
        if (inputStream != null) {
            return inputStream;
        } else {
            throw new FileNotFoundException(identifier.getPath());
        }
    }

    @Override
    public Collection<Identifier> findResources(ResourceType resourceType, String string, int i, Predicate<String> predicate) {
        Set<Identifier> set = Sets.newHashSet();
        if (resourcePath != null) {
            try {
                set.addAll(this.getIdentifiers(i, "minecraft", resourcePath.resolve(resourceType.getDirectory()).resolve("minecraft"), string, predicate));
            } catch (IOException var14) {
            }

            if (resourceType == ResourceType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = resourceClass.getClassLoader().getResources(resourceType.getDirectory() + "/minecraft");
                } catch (IOException var13) {
                }

                while (enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        URI uRI = enumeration.nextElement().toURI();
                        if ("file".equals(uRI.getScheme())) {
                            set.addAll(this.getIdentifiers(i, "minecraft", Paths.get(uRI), string, predicate));
                        }
                    } catch (URISyntaxException | IOException var12) {
                    }
                }
            }
        }

        try {
            URL uRL = DefaultResourcePack.class.getResource("/" + resourceType.getDirectory() + "/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot, cannot load vanilla resources");
                return set;
            }

            URI uRI2 = uRL.toURI();
            if ("file".equals(uRI2.getScheme())) {
                URL uRL2 = new URL(uRL.toString().substring(0, uRL.toString().length() - ".mcassetsroot".length()) + "minecraft");
                if (uRL2 == null) {
                    return set;
                }

                Path path = Paths.get(uRL2.toURI());
                set.addAll(this.getIdentifiers(i, "minecraft", path, string, predicate));
            } else if ("jar".equals(uRI2.getScheme())) {
                Path path2 = typeToFileSystem.get(resourceType).getPath("/" + resourceType.getDirectory() + "/minecraft");
                set.addAll(this.getIdentifiers(i, "minecraft", path2, string, predicate));
            } else {
                LOGGER.error("Unsupported scheme {} trying to list vanilla resources (NYI?)", uRI2);
            }
        } catch (FileNotFoundException | NoSuchFileException var10) {
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all vanilla resources", exception);
        }

        return set;
    }

    private Collection<Identifier> getIdentifiers(int i, String string, Path path, String string2, Predicate<String> predicate) throws IOException {
        List<Identifier> list = Lists.newArrayList();
        Iterator<Path> iterator = Files.walk(path.resolve(string2), i).iterator();

        while (iterator.hasNext()) {
            Path path2 = iterator.next();
            if (!path2.endsWith(".mcmeta") && Files.isRegularFile(path2) && predicate.test(path2.getFileName().toString())) {
                list.add(new Identifier(string, path.relativize(path2).toString().replaceAll("\\\\", "/")));
            }
        }

        return list;
    }

    @Nullable
    protected InputStream findInputStream(ResourceType resourceType, Identifier identifier) {
        String string = getPath(resourceType, identifier);
        if (resourcePath != null) {
            Path path = resourcePath.resolve(resourceType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath());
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

    private static String getPath(ResourceType resourceType, Identifier identifier) {
        return "/" + resourceType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath();
    }

    private static boolean isValidUrl(String string, @Nullable URL uRL) throws IOException {
        return uRL != null && (uRL.getProtocol().equals("jar") || DirectoryResourcePack.isValidPath(new File(uRL.getFile()), string));
    }

    @Nullable
    protected InputStream getInputStream(String string) {
        return DefaultResourcePack.class.getResourceAsStream("/" + string);
    }

    @Override
    public boolean contains(ResourceType resourceType, Identifier identifier) {
        String string = getPath(resourceType, identifier);
        if (resourcePath != null) {
            Path path = resourcePath.resolve(resourceType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath());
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
    public Set<String> getNamespaces(ResourceType resourceType) {
        return this.namespaces;
    }

    @Nullable
    @Override
    public <T> T parseMetadata(ResourceMetadataReader<T> resourceMetadataReader) throws IOException {
        try (InputStream inputStream = this.openRoot("pack.mcmeta")) {
            return AbstractFileResourcePack.parseMetadata(resourceMetadataReader, inputStream);
        } catch (RuntimeException | FileNotFoundException exception) {
            return null;
        }
    }

    @Override
    public String getName() {
        return "Default";
    }

    @Override
    public void close() {
    }
}

