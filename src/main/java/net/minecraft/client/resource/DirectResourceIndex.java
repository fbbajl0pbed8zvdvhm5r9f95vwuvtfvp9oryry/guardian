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

    public DirectResourceIndex(File file) {
        this.assetDir = file;
    }

    @Override
    public File getResource(Identifier identifier) {
        return new File(this.assetDir, identifier.toString().replace(':', '/'));
    }

    @Override
    public File findFile(String string) {
        return new File(this.assetDir, string);
    }

    @Override
    public Collection<String> getFilesRecursively(String string, int i, Predicate<String> predicate) {
        Path path = this.assetDir.toPath().resolve("minecraft/");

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

