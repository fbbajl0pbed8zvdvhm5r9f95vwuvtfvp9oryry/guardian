package net.minecraft.resource.pack;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class CustomPack implements Pack {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File file;

    public CustomPack(File file) {
        this.file = file;
    }

    private static String getPathToResource(PackType packType, Identifier identifier) {
        return String.format("%s/%s/%s", packType.getDirectory(), identifier.getNamespace(), identifier.getPath());
    }

    protected static String relativize(File file, File file2) {
        return file.toURI().relativize(file2.toURI()).getPath();
    }

    @Override
    public InputStream getResource(PackType packType, Identifier identifier) throws IOException {
        return this.openResource(getPathToResource(packType, identifier));
    }

    @Override
    public boolean hasResource(PackType packType, Identifier identifier) {
        return this.hasResource(getPathToResource(packType, identifier));
    }

    protected abstract InputStream openResource(String string) throws IOException;

    @Environment(EnvType.CLIENT)
    @Override
    public InputStream getRootResource(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            return this.openResource(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    protected abstract boolean hasResource(String string);

    protected void warnNonLowercaseNamespace(String string) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", string, this.file);
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(ResourceMetadataSerializer<T> resourceMetadataSerializer) throws IOException {
        return getMetadataSection(resourceMetadataSerializer, this.openResource("pack.mcmeta"));
    }

    @Nullable
    public static <T> T getMetadataSection(ResourceMetadataSerializer<T> resourceMetadataSerializer, InputStream inputStream) {
        JsonObject jsonObject = null;
        BufferedReader bufferedReader = null;

        try {
            bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            jsonObject = new JsonParser().parse(bufferedReader).getAsJsonObject();
        } catch (RuntimeException runtimeException) {
            LOGGER.error("Couldn't load " + resourceMetadataSerializer.getName() + " metadata", runtimeException);
            return null;
        } finally {
            IOUtils.closeQuietly(bufferedReader);
        }

        if (!jsonObject.has(resourceMetadataSerializer.getName())) {
            return null;
        }

        try {
            return resourceMetadataSerializer.deserialize(JsonUtils.getJsonObject(jsonObject, resourceMetadataSerializer.getName()));
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Couldn't load " + resourceMetadataSerializer.getName() + " metadata", jsonParseException);
            return null;
        }
    }

    @Override
    public String getName() {
        return this.file.getName();
    }
}

