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

    public AbstractFileResourcePack(File base) {
        this.base = base;
    }

    private static String getFilename(ResourceType type, Identifier id) {
        return String.format("%s/%s/%s", type.getDirectory(), id.getNamespace(), id.getPath());
    }

    protected static String relativize(File base, File target) {
        return base.toURI().relativize(target.toURI()).getPath();
    }

    @Override
    public InputStream open(ResourceType type, Identifier id) throws IOException {
        return this.openFile(getFilename(type, id));
    }

    @Override
    public boolean contains(ResourceType type, Identifier id) {
        return this.containsFile(getFilename(type, id));
    }

    protected abstract InputStream openFile(String name) throws IOException;

    @Environment(EnvType.CLIENT)
    @Override
    public InputStream openRoot(String fileName) throws IOException {
        if (!fileName.contains("/") && !fileName.contains("\\")) {
            return this.openFile(fileName);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    protected abstract boolean containsFile(String name);

    protected void warnNonLowerCaseNamespace(String namespace) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", namespace, this.base);
    }

    @Nullable
    @Override
    public <T> T parseMetadata(ResourceMetadataReader<T> metaReader) throws IOException {
        try (InputStream inputStream = this.openFile("pack.mcmeta")) {
            return parseMetadata(metaReader, inputStream);
        }
    }

    @Nullable
    public static <T> T parseMetadata(ResourceMetadataReader<T> metaReader, InputStream inputStream) {
        JsonObject jsonObject;
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            jsonObject = JsonHelper.deserialize(bufferedReader);
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Couldn't load {} metadata", metaReader.getKey(), exception);
            return null;
        }

        if (!jsonObject.has(metaReader.getKey())) {
            return null;
        }

        try {
            return metaReader.fromJson(JsonHelper.getObject(jsonObject, metaReader.getKey()));
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Couldn't load {} metadata", metaReader.getKey(), jsonParseException);
            return null;
        }
    }

    @Override
    public String getName() {
        return this.base.getName();
    }
}

