package net.minecraft.client.resource.pack;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.resource.Identifier;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class CustomResourcePack implements ResourcePack {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final File file;

    public CustomResourcePack(File file) {
        this.file = file;
    }

    private static String getPathToResource(Identifier identifier) {
        return String.format("%s/%s/%s", "assets", identifier.getNamespace(), identifier.getPath());
    }

    protected static String relativize(File file, File file2) {
        return file.toURI().relativize(file2.toURI()).getPath();
    }

    @Override
    public InputStream getResource(Identifier identifier) throws IOException {
        return this.openResource(getPathToResource(identifier));
    }

    @Override
    public boolean hasResource(Identifier identifier) {
        return this.hasResource(getPathToResource(identifier));
    }

    protected abstract InputStream openResource(String string) throws IOException;

    protected abstract boolean hasResource(String string);

    protected void warnNonLowercaseNamespace(String string) {
        LOGGER.warn("ResourcePack: ignored non-lowercase namespace: {} in {}", string, this.file);
    }

    @Override
    public <T extends ResourceMetadataSection> T getMetadataSection(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, String string) throws IOException {
        return getMetadataSection(resourceMetadataSerializerRegistry, this.openResource("pack.mcmeta"), string);
    }

    static <T extends ResourceMetadataSection> T getMetadataSection(
        ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, InputStream inputStream, String string
    ) {
        JsonObject jsonObject = null;
        BufferedReader bufferedReader = null;

        try {
            bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            jsonObject = new JsonParser().parse(bufferedReader).getAsJsonObject();
        } catch (RuntimeException runtimeException) {
            throw new JsonParseException(runtimeException);
        } finally {
            IOUtils.closeQuietly(bufferedReader);
        }

        return resourceMetadataSerializerRegistry.readMetadata(string, jsonObject);
    }

    @Override
    public BufferedImage getIcon() throws IOException {
        return TextureUtil.readImage(this.openResource("pack.png"));
    }

    @Override
    public String getName() {
        return this.file.getName();
    }
}

