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
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DirectResourceIndex extends ResourceIndex {
    private final File assetDir;

    public DirectResourceIndex(File assetDir) {
        this.assetDir = assetDir;
    }

    @Override
    public File getResource(Identifier identifier) {
        return new File(this.assetDir, identifier.toString().replace(':', '/'));
    }

    @Override
    public File findFile(String path) {
        return new File(this.assetDir, path);
    }

    @Override
    public Collection<String> getFilesRecursively(String namespace, int maxDepth, Predicate<String> filter) {
        Path path = this.assetDir.toPath().resolve("minecraft/");

        try (Stream<Path> stream = Files.walk(path.resolve(namespace), maxDepth)) {
            return stream.filter(pathx -> Files.isRegularFile(pathx))
                .filter(pathx -> !pathx.endsWith(".mcmeta"))
                .map(path::relativize)
                .map(Object::toString)
                .map(string -> string.replaceAll("\\\\", "/"))
                .filter(filter)
                .collect(Collectors.toList());
        } catch (NoSuchFileException var20) {
        } catch (IOException iOException) {
            LOGGER.warn("Unable to getFiles on {}", namespace, iOException);
        }

        return Collections.emptyList();
    }
}

