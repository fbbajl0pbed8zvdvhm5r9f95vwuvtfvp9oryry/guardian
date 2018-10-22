package net.minecraft.client;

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
import net.minecraft.client.resource.AssetsIndex;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class class_2902 extends AssetsIndex {
    private final File field_13655;

    public class_2902(File file) {
        this.field_13655 = file;
    }

    @Override
    public File method_12496(Identifier identifier) {
        return new File(this.field_13655, identifier.toString().replace(':', '/'));
    }

    @Override
    public File method_19535(String string) {
        return new File(this.field_13655, string);
    }

    @Override
    public Collection<String> method_19536(String string, int i, Predicate<String> predicate) {
        Path path = this.field_13655.toPath().resolve("minecraft/");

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

