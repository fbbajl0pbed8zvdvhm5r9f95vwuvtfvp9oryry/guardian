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
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Map;
import java.util.Objects;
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
    private static final Map<PackType, FileSystem> JAR_FILESYSTEM_BY_TYPE = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
        Class var1 = VanillaPackResources.class;
        synchronized(VanillaPackResources.class) {
            PackType[] var2 = PackType.values();
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                PackType packType = var2[var4];
                URL uRL = VanillaPackResources.class.getResource("/" + packType.getDirectory() + "/.mcassetsroot");

                try {
                    URI uRI = uRL.toURI();
                    String string = uRI.getScheme();
                    FileSystem fileSystem3;
                    if ("jar".equals(string)) {
                        try {
                            fileSystem3 = FileSystems.getFileSystem(uRI);
                        } catch (Throwable var12) {
                            LOGGER.warn((String)"Unable to create a jar-filesystem for: {}: {}", (Object)uRI, (Object)var12.toString());
                            fileSystem3 = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                        }
                    } else {
                        if ("file".equals(string)) {
                            continue;
                        }

                        LOGGER.warn((String)"Creating empty filesystem for: {}", (Object)uRI);
                        fileSystem3 = FileSystems.newFileSystem(uRI, Collections.emptyMap());
                    }

                    hashMap.put(packType, fileSystem3);
                } catch (IOException | URISyntaxException var13) {
                    LOGGER.error((String)"Couldn't get a list of all vanilla resources", (Throwable)var13);
                }
            }

        }
    });
    public final PackMetadataSection packMetadata;
    public final Set<String> namespaces;

    public VanillaPackResources(PackMetadataSection packMetadataSection, String... strings) {
        this.packMetadata = packMetadataSection;
        this.namespaces = ImmutableSet.copyOf((Object[])strings);
    }

    public InputStream getRootResource(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            if (generatedDir != null) {
                Path path = generatedDir.resolve(string);
                if (Files.exists(path, new LinkOption[0])) {
                    return Files.newInputStream(path);
                }
            }

            return this.getResourceAsStream(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    public InputStream getResource(PackType packType, ResourceLocation resourceLocation) throws IOException {
        InputStream inputStream = this.getResourceAsStream(packType, resourceLocation);
        if (inputStream != null) {
            return inputStream;
        } else {
            throw new FileNotFoundException(resourceLocation.getPath());
        }
    }

    public Collection<ResourceLocation> getResources(PackType packType, String string, String string2, int i, Predicate<String> predicate) {
        Set<ResourceLocation> set = Sets.newHashSet();
        URI uRI;
        if (generatedDir != null) {
            try {
                getResources(set, i, string, generatedDir.resolve(packType.getDirectory()), string2, predicate);
            } catch (IOException var15) {
            }

            if (packType == PackType.CLIENT_RESOURCES) {
                Enumeration<URL> enumeration = null;

                try {
                    enumeration = clientObject.getClassLoader().getResources(packType.getDirectory() + "/");
                } catch (IOException var14) {
                }

                while(enumeration != null && enumeration.hasMoreElements()) {
                    try {
                        uRI = ((URL)enumeration.nextElement()).toURI();
                        if ("file".equals(uRI.getScheme())) {
                            getResources(set, i, string, Paths.get(uRI), string2, predicate);
                        }
                    } catch (IOException | URISyntaxException var13) {
                    }
                }
            }
        }

        try {
            URL uRL = VanillaPackResources.class.getResource("/" + packType.getDirectory() + "/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot, cannot load vanilla resources");
                return set;
            }

            uRI = uRL.toURI();
            if ("file".equals(uRI.getScheme())) {
                URL uRL2 = new URL(uRL.toString().substring(0, uRL.toString().length() - ".mcassetsroot".length()));
                Path path = Paths.get(uRL2.toURI());
                getResources(set, i, string, path, string2, predicate);
            } else if ("jar".equals(uRI.getScheme())) {
                Path path2 = ((FileSystem)JAR_FILESYSTEM_BY_TYPE.get(packType)).getPath("/" + packType.getDirectory());
                getResources(set, i, "minecraft", path2, string2, predicate);
            } else {
                LOGGER.error((String)"Unsupported scheme {} trying to list vanilla resources (NYI?)", (Object)uRI);
            }
        } catch (NoSuchFileException | FileNotFoundException var11) {
        } catch (IOException | URISyntaxException var12) {
            LOGGER.error((String)"Couldn't get a list of all vanilla resources", (Throwable)var12);
        }

        return set;
    }

    private static void getResources(Collection<ResourceLocation> collection, int i, String string, Path path, String string2, Predicate<String> predicate) throws IOException {
        Path path2 = path.resolve(string);
        Stream<Path> stream = Files.walk(path2.resolve(string2), i, new FileVisitOption[0]);

        try {
            Stream var10000 = stream.filter((pathx) -> {
                return !pathx.endsWith(".mcmeta") && Files.isRegularFile(pathx, new LinkOption[0]) && predicate.test(pathx.getFileName().toString());
            }).map((path2x) -> {
                return new ResourceLocation(string, path2.relativize(path2x).toString().replaceAll("\\\\", "/"));
            });
            Objects.requireNonNull(collection);
            var10000.forEach(collection::add);
        } catch (Throwable var11) {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Throwable var10) {
                    var11.addSuppressed(var10);
                }
            }

            throw var11;
        }

        if (stream != null) {
            stream.close();
        }

    }

    @Nullable
    protected InputStream getResourceAsStream(PackType packType, ResourceLocation resourceLocation) {
        String string = createPath(packType, resourceLocation);
        if (generatedDir != null) {
            Path var10000 = generatedDir;
            String var10001 = packType.getDirectory();
            Path path = var10000.resolve(var10001 + "/" + resourceLocation.getNamespace() + "/" + resourceLocation.getPath());
            if (Files.exists(path, new LinkOption[0])) {
                try {
                    return Files.newInputStream(path);
                } catch (IOException var7) {
                }
            }
        }

        try {
            URL uRL = VanillaPackResources.class.getResource(string);
            return isResourceUrlValid(string, uRL) ? uRL.openStream() : null;
        } catch (IOException var6) {
            return VanillaPackResources.class.getResourceAsStream(string);
        }
    }

    private static String createPath(PackType packType, ResourceLocation resourceLocation) {
        String var10000 = packType.getDirectory();
        return "/" + var10000 + "/" + resourceLocation.getNamespace() + "/" + resourceLocation.getPath();
    }

    private static boolean isResourceUrlValid(String string, @Nullable URL uRL) throws IOException {
        return uRL != null && (uRL.getProtocol().equals("jar") || FolderPackResources.validatePath(new File(uRL.getFile()), string));
    }

    @Nullable
    protected InputStream getResourceAsStream(String string) {
        return VanillaPackResources.class.getResourceAsStream("/" + string);
    }

    public boolean hasResource(PackType packType, ResourceLocation resourceLocation) {
        String string = createPath(packType, resourceLocation);
        if (generatedDir != null) {
            Path var10000 = generatedDir;
            String var10001 = packType.getDirectory();
            Path path = var10000.resolve(var10001 + "/" + resourceLocation.getNamespace() + "/" + resourceLocation.getPath());
            if (Files.exists(path, new LinkOption[0])) {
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

    public Set<String> getNamespaces(PackType packType) {
        return this.namespaces;
    }

    @Nullable
    public <T> T getMetadataSection(MetadataSectionSerializer<T> metadataSectionSerializer) throws IOException {
        try {
            InputStream inputStream = this.getRootResource("pack.mcmeta");

            label51: {
                Object var4;
                try {
                    if (inputStream == null) {
                        break label51;
                    }

                    T object = AbstractPackResources.getMetadataFromStream(metadataSectionSerializer, inputStream);
                    if (object == null) {
                        break label51;
                    }

                    var4 = object;
                } catch (Throwable var6) {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var5) {
                            var6.addSuppressed(var5);
                        }
                    }

                    throw var6;
                }

                if (inputStream != null) {
                    inputStream.close();
                }

                return var4;
            }

            if (inputStream != null) {
                inputStream.close();
            }
        } catch (FileNotFoundException | RuntimeException var7) {
        }

        return metadataSectionSerializer == PackMetadataSection.SERIALIZER ? this.packMetadata : null;
    }

    public String getName() {
        return "Default";
    }

    public void close() {
    }

    public Resource getResource(final ResourceLocation resourceLocation) throws IOException {
        return new Resource() {
            @Nullable
            InputStream inputStream;

            public void close() throws IOException {
                if (this.inputStream != null) {
                    this.inputStream.close();
                }

            }

            public ResourceLocation getLocation() {
                return resourceLocation;
            }

            public InputStream getInputStream() {
                try {
                    this.inputStream = VanillaPackResources.this.getResource(PackType.CLIENT_RESOURCES, resourceLocation);
                } catch (IOException var2) {
                    throw new UncheckedIOException("Could not get client resource from vanilla pack", var2);
                }

                return this.inputStream;
            }

            public boolean hasMetadata() {
                return false;
            }

            @Nullable
            public <T> T getMetadata(MetadataSectionSerializer<T> metadataSectionSerializer) {
                return null;
            }

            public String getSourceName() {
                return resourceLocation.toString();
            }
        };
    }
}

