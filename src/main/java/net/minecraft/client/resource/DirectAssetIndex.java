package net.minecraft.client.resource;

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
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DirectAssetIndex extends AssetIndex {
    private final File dir;

    public DirectAssetIndex(File file) {
        this.dir = file;
    }

    @Override
    public File getFile(Identifier identifier) {
        return new File(this.dir, identifier.toString().replace(':', '/'));
    }

    @Override
    public File getFile(String string) {
        return new File(this.dir, string);
    }

    @Override
    public Collection<String> getFiles(String string, int i, Predicate<String> predicate) {
        Path path = this.dir.toPath().resolve("minecraft/");

        try (Stream<Path> stream = Files.walk(path.resolve(string), i)) {
            return stream.filter(pathx -> Files.isRegularFile(pathx))
                .filter(pathx -> !pathx.endsWith(".mcmeta"))
                .map(path::relativize)
                .map(Object::toString)
                .map(stringx -> stringx.replaceAll("\\\\", "/"))
                .filter(predicate)
                .collect(Collectors.toList());
        } catch (NoSuchFileException var20) {
        } catch (IOException iOException) {
            LOGGER.warn("Unable to getFiles on {}", string, iOException);
        }

        return Collections.emptyList();
    }
}

