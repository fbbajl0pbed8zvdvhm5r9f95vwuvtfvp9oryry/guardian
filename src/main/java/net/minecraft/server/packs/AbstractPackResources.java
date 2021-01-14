package net.minecraft.server.packs;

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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class AbstractPackResources implements PackResources {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File file;

    public AbstractPackResources(File file) {
        this.file = file;
    }

    private static String getPathFromLocation(PackType type, ResourceLocation location) {
        return String.format("%s/%s/%s", type.getDirectory(), location.getNamespace(), location.getPath());
    }

    protected static String getRelativePath(File file1, File file2) {
        return file1.toURI().relativize(file2.toURI()).getPath();
    }

    @Override
    public InputStream getResource(PackType type, ResourceLocation location) throws IOException {
        return this.getResource(getPathFromLocation(type, location));
    }

    @Override
    public boolean hasResource(PackType type, ResourceLocation location) {
        return this.hasResource(getPathFromLocation(type, location));
    }

    protected abstract InputStream getResource(String resourcePath) throws IOException;

    @Environment(EnvType.CLIENT)
    @Override
    public InputStream getRootResource(String fileName) throws IOException {
        if (!fileName.contains("/") && !fileName.contains("\\")) {
            return this.getResource(fileName);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    protected abstract boolean hasResource(String resourcePath);

    protected void logWarning(String namespace) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", namespace, this.file);
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) throws IOException {
        try (InputStream inputStream = this.getResource("pack.mcmeta")) {
            return getMetadataFromStream(deserializer, inputStream);
        }
    }

    @Nullable
    public static <T> T getMetadataFromStream(MetadataSectionSerializer<T> deserializer, InputStream inputStream) {
        JsonObject jsonObject;
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            jsonObject = GsonHelper.parse(bufferedReader);
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Couldn't load {} metadata", deserializer.getMetadataSectionName(), exception);
            return null;
        }

        if (!jsonObject.has(deserializer.getMetadataSectionName())) {
            return null;
        }

        try {
            return deserializer.fromJson(GsonHelper.getAsJsonObject(jsonObject, deserializer.getMetadataSectionName()));
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Couldn't load {} metadata", deserializer.getMetadataSectionName(), jsonParseException);
            return null;
        }
    }

    @Override
    public String getName() {
        return this.file.getName();
    }
}

