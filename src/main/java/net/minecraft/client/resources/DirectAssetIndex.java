package net.minecraft.client.resources;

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

@Environment(EnvType.CLIENT)
public class DirectAssetIndex extends AssetIndex {
    private final File assetsDirectory;

    public DirectAssetIndex(File assetsDirectory) {
        this.assetsDirectory = assetsDirectory;
    }

    @Override
    public File getFile(ResourceLocation location) {
        return new File(this.assetsDirectory, location.toString().replace(':', '/'));
    }

    @Override
    public File getRootFile(String child) {
        return new File(this.assetsDirectory, child);
    }

    @Override
    public Collection<ResourceLocation> getFiles(String string, String string2, int i, Predicate<String> namePredicate) {
        Path path = this.assetsDirectory.toPath().resolve(string2);

        try (Stream<Path> stream = Files.walk(path.resolve(string), i)) {
            return stream.filter(pathx -> Files.isRegularFile(pathx))
                .filter(pathx -> !pathx.endsWith(".mcmeta"))
                .filter(pathx -> namePredicate.test(pathx.getFileName().toString()))
                .map(path2 -> new ResourceLocation(string2, path.relativize(path2).toString().replaceAll("\\\\", "/")))
                .collect(Collectors.toList());
        } catch (NoSuchFileException var21) {
        } catch (IOException iOException) {
            LOGGER.warn("Unable to getFiles on {}", string, iOException);
        }

        return Collections.emptyList();
    }
}

