package net.minecraft.resource;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.metadata.ResourceMetadataReader;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractFileResourcePack implements ResourcePack {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File base;

    public AbstractFileResourcePack(File file) {
        this.base = file;
    }

    private static String getFilename(ResourceType resourceType, Identifier identifier) {
        return String.format("%s/%s/%s", resourceType.getDirectory(), identifier.getNamespace(), identifier.getPath());
    }

    protected static String relativize(File file, File file2) {
        return file.toURI().relativize(file2.toURI()).getPath();
    }

    @Override
    public InputStream open(ResourceType resourceType, Identifier identifier) throws IOException {
        return this.openFile(getFilename(resourceType, identifier));
    }

    @Override
    public boolean contains(ResourceType resourceType, Identifier identifier) {
        return this.containsFile(getFilename(resourceType, identifier));
    }

    protected abstract InputStream openFile(String string) throws IOException;

    @Environment(EnvType.CLIENT)
    @Override
    public InputStream openRoot(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            return this.openFile(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    protected abstract boolean containsFile(String string);

    protected void warnNonLowercaseNamespace(String string) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", string, this.base);
    }

    @Nullable
    @Override
    public <T> T parseMetadata(ResourceMetadataReader<T> resourceMetadataReader) throws IOException {
        try (InputStream inputStream = this.openFile("pack.mcmeta")) {
            return parseMetadata(resourceMetadataReader, inputStream);
        }
    }

    @Nullable
    public static <T> T parseMetadata(ResourceMetadataReader<T> resourceMetadataReader, InputStream inputStream) {
        JsonObject jsonObject;
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            jsonObject = JsonHelper.deserialize(bufferedReader);
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Couldn't load {} metadata", resourceMetadataReader.getKey(), exception);
            return null;
        }

        if (!jsonObject.has(resourceMetadataReader.getKey())) {
            return null;
        }

        try {
            return resourceMetadataReader.fromJson(JsonHelper.getObject(jsonObject, resourceMetadataReader.getKey()));
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Couldn't load {} metadata", resourceMetadataReader.getKey(), jsonParseException);
            return null;
        }
    }

    @Override
    public String getName() {
        return this.base.getName();
    }
}

