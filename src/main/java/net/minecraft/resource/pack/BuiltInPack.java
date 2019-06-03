package net.minecraft.resource.pack;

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
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BuiltInPack implements Pack {
    public static Path generatedDir;
    private static final Logger LOGGER = LogManager.getLogger();
    public static Class<?> clientClass;
    private static final Map<PackType, FileSystem> f_17153883 = Utils.make(Maps.newHashMap(), hashMap -> {
        synchronized (BuiltInPack.class) {
            for (PackType packType : PackType.values()) {
                URL uRL = BuiltInPack.class.getResource("/" + packType.getDirectory() + "/.mcassetsroot");

                try {
                    URI uRI = uRL.toURI();
                    if ("jar".equals(uRI.getScheme())) {
                        FileSystem fileSystem;
                        try {
                            fileSystem = FileSystems.getFileSystem(uRI);
                        } catch (FileSystemNotFoundException fileSystemNotFoundException) {
                            fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                        }

                        hashMap.put(packType, fileSystem);
                    }
                } catch (URISyntaxException | IOException exception) {
                    LOGGER.error("Couldn't get a list of all vanilla resources", exception);
                }
            }
        }
    });
    public final Set<String> namespaces;

    public BuiltInPack(String... strings) {
        this.namespaces = ImmutableSet.copyOf(strings);
    }

    @Override
    public InputStream getRootResource(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            if (generatedDir != null) {
                Path path = generatedDir.resolve(string);
                if (Files.exists(path)) {
                    return Files.newInputStream(path);
                }
            }

            return this.openResource(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    @Override
    public InputStream getResource(PackType packType, Identifier identifier) throws IOException {
        InputStream inputStream = this.openResource(packType, identifier);
        if (inputStream != null) {
            return inputStream;
        } else {
            throw new FileNotFoundException(identifier.getPath());
        }
    }

    @Override
    public Collection<Identifier> findResources(PackType packType, String string, int i, Predicate<String> predicate) {
        Set<Identifier> set = Sets.newHashSet();
        if (generatedDir != null) {
            try {
                set.addAll(this.getResources(i, "minecraft", generatedDir.resolve(packType.getDirectory()).resolve("minecraft"), string, predicate));
            } catch (IOException var14) {
            }

            if (packType == PackType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = clientClass.getClassLoader().getResources(packType.getDirectory() + "/minecraft");
                } catch (IOException var13) {
                }

                while (enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        URI uRI = enumeration.nextElement().toURI();
                        if ("file".equals(uRI.getScheme())) {
                            set.addAll(this.getResources(i, "minecraft", Paths.get(uRI), string, predicate));
                        }
                    } catch (URISyntaxException | IOException var12) {
                    }
                }
            }
        }

        try {
            URL uRL = BuiltInPack.class.getResource("/" + packType.getDirectory() + "/.mcassetsroot");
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
                set.addAll(this.getResources(i, "minecraft", path, string, predicate));
            } else if ("jar".equals(uRI2.getScheme())) {
                Path path2 = f_17153883.get(packType).getPath("/" + packType.getDirectory() + "/minecraft");
                set.addAll(this.getResources(i, "minecraft", path2, string, predicate));
            } else {
                LOGGER.error("Unsupported scheme {} trying to list vanilla resources (NYI?)", uRI2);
            }
        } catch (FileNotFoundException | NoSuchFileException var10) {
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all vanilla resources", exception);
        }

        return set;
    }

    private Collection<Identifier> getResources(int i, String string, Path path, String string2, Predicate<String> predicate) throws IOException {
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
    protected InputStream openResource(PackType packType, Identifier identifier) {
        String string = m_60206939(packType, identifier);
        if (generatedDir != null) {
            Path path = generatedDir.resolve(packType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath());
            if (Files.exists(path)) {
                try {
                    return Files.newInputStream(path);
                } catch (IOException var7) {
                }
            }
        }

        try {
            URL uRL = BuiltInPack.class.getResource(string);
            return m_97049953(string, uRL) ? uRL.openStream() : null;
        } catch (IOException iOException) {
            return BuiltInPack.class.getResourceAsStream(string);
        }
    }

    private static String m_60206939(PackType packType, Identifier identifier) {
        return "/" + packType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath();
    }

    private static boolean m_97049953(String string, @Nullable URL uRL) throws IOException {
        return uRL != null && (uRL.getProtocol().equals("jar") || DirectoryPack.isValidPath(new File(uRL.getFile()), string));
    }

    @Nullable
    protected InputStream openResource(String string) {
        return BuiltInPack.class.getResourceAsStream("/" + string);
    }

    @Override
    public boolean hasResource(PackType packType, Identifier identifier) {
        String string = m_60206939(packType, identifier);
        if (generatedDir != null) {
            Path path = generatedDir.resolve(packType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath());
            if (Files.exists(path)) {
                return true;
            }
        }

        try {
            URL uRL = BuiltInPack.class.getResource(string);
            return m_97049953(string, uRL);
        } catch (IOException var5) {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        return this.namespaces;
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(ResourceMetadataSerializer<T> resourceMetadataSerializer) throws IOException {
        try (InputStream inputStream = this.getRootResource("pack.mcmeta")) {
            return CustomPack.getMetadataSection(resourceMetadataSerializer, inputStream);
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

