package net.minecraft.client.resource.pack;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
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
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.AssetIndex;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.pack.BuiltInPack;
import net.minecraft.resource.pack.CustomPack;
import net.minecraft.resource.pack.DirectoryPack;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BuiltInResourcePack implements Pack {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Set<String> NAMESPACES = ImmutableSet.of("minecraft", "realms");
    private final AssetIndex assets;

    public BuiltInResourcePack(AssetIndex assetIndex) {
        this.assets = assetIndex;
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
    public Collection<Identifier> findResources(PackType packType, String string, int i) {
        try {
            URL uRL = BuiltInPack.class.getResource("/" + packType.getDirectory() + "/.mcassetsroot");
            if (uRL == null) {
                LOGGER.error("Couldn't find .mcassetsroot, cannot load vanilla resources");
                return Collections.emptyList();
            }

            URI uRI = uRL.toURI();
            if ("file".equals(uRI.getScheme())) {
                URL uRL2 = BuiltInPack.class.getResource("/" + packType.getDirectory() + "/minecraft");
                if (uRL2 == null) {
                    return Collections.emptyList();
                }

                Path path = Paths.get(uRL2.toURI());
                return this.getResources(i, "minecraft", path, string);
            } else if ("jar".equals(uRI.getScheme())) {
                try (FileSystem fileSystem = FileSystems.newFileSystem(uRI, Collections.emptyMap())) {
                    Path path2 = fileSystem.getPath("/" + packType.getDirectory() + "/minecraft");
                    return this.getResources(i, "minecraft", path2, string);
                }
            } else {
                LOGGER.error("Unsupported scheme " + uRI + " trying to list vanilla resources (NYI?)");
                return Collections.emptyList();
            }
        } catch (FileNotFoundException | NoSuchFileException iOException) {
            return Collections.emptyList();
        } catch (URISyntaxException | IOException exception) {
            LOGGER.error("Couldn't get a list of all vanilla resources", exception);
            return Collections.emptyList();
        }
    }

    private Collection<Identifier> getResources(int i, String string, Path path, String string2) throws IOException {
        List<Identifier> list = Lists.newArrayList();
        Iterator<Path> iterator = Files.walk(path.resolve(string2), i).iterator();

        while (iterator.hasNext()) {
            Path path2 = iterator.next();
            if (!path2.endsWith(".mcmeta") && Files.isRegularFile(path2)) {
                list.add(new Identifier(string, path.relativize(path2).toString().replaceAll("\\\\", "/")));
            }
        }

        return list;
    }

    @Nullable
    private InputStream openResource(PackType packType, Identifier identifier) {
        if (packType == PackType.CLIENT_RESOURCES) {
            File file = this.assets.getFile(identifier);
            if (file != null) {
                try {
                    return new FileInputStream(file);
                } catch (FileNotFoundException var6) {
                }
            }
        }

        String string = "/" + packType.getDirectory() + "/" + identifier.getNamespace() + "/" + identifier.getPath();

        try {
            URL uRL = BuiltInResourcePack.class.getResource(string);
            return uRL != null && DirectoryPack.isValidPath(new File(uRL.getFile()), string) ? BuiltInResourcePack.class.getResourceAsStream(string) : null;
        } catch (IOException iOException) {
            return BuiltInResourcePack.class.getResourceAsStream(string);
        }
    }

    @Override
    public boolean hasResource(PackType packType, Identifier identifier) {
        InputStream inputStream = this.openResource(packType, identifier);
        if (inputStream != null) {
            IOUtils.closeQuietly(inputStream);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        return NAMESPACES;
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(ResourceMetadataSerializer<T> resourceMetadataSerializer) {
        try {
            InputStream inputStream = new FileInputStream(this.assets.getMetaFile());
            return CustomPack.getMetadataSection(resourceMetadataSerializer, inputStream);
        } catch (RuntimeException | FileNotFoundException exception) {
            return null;
        }
    }

    @Override
    public InputStream getRootResource(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            return BuiltInResourcePack.class.getResourceAsStream("/" + string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    @Override
    public String getName() {
        return "Default";
    }

    @Override
    public void close() throws IOException {
    }
}

