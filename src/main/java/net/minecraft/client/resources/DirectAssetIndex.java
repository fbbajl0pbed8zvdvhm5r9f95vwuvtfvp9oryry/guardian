package net.minecraft.client.resources;

import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class DirectAssetIndex extends AssetIndex {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final File assetsDirectory;

    public DirectAssetIndex(File assetsDirectory) {
        this.assetsDirectory = assetsDirectory;
    }

    @Override
    public File getFile(ResourceLocation location) {
        return new File(this.assetsDirectory, location.toString().replace(':', '/'));
    }

    @Override
    public File getRootFile(String path) {
        return new File(this.assetsDirectory, path);
    }

    @Override
    public Collection<ResourceLocation> getFiles(String path, String namespace, int maxDepth, Predicate<String> filter) {
        Path path2 = this.assetsDirectory.toPath().resolve(namespace);

        try (Stream<Path> stream = Files.walk(path2.resolve(path), maxDepth)) {
            return stream.filter(file -> Files.isRegularFile(file))
                .filter(pathx -> !pathx.endsWith(".mcmeta"))
                .filter(pathx -> filter.test(pathx.getFileName().toString()))
                .map(path2x -> new ResourceLocation(namespace, path2.relativize(path2x).toString().replaceAll("\\\\", "/")))
                .collect(Collectors.toList());
        } catch (NoSuchFileException var11) {
        } catch (IOException iOException) {
            LOGGER.warn("Unable to getFiles on {}", path, iOException);
        }

        return Collections.emptyList();
    }
}

