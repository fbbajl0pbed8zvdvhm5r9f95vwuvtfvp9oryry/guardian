package net.minecraft.resource;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleResource implements Resource {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Executor RESOURCE_IO = Executors.newSingleThreadExecutor(
        new ThreadFactoryBuilder().setDaemon(true).setNameFormat("Resource IO {0}").setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER)).build()
    );
    private final String sourceName;
    private final Identifier location;
    private final InputStream resource;
    private final InputStream metadata;
    @Environment(EnvType.CLIENT)
    private boolean hasReadMetadata;
    @Environment(EnvType.CLIENT)
    private JsonObject metadataJson;

    public SimpleResource(String string, Identifier identifier, InputStream inputStream, @Nullable InputStream inputStream2) {
        this.sourceName = string;
        this.location = identifier;
        this.resource = inputStream;
        this.metadata = inputStream2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Identifier getLocation() {
        return this.location;
    }

    @Override
    public InputStream asStream() {
        return this.resource;
    }

    @Override
    public String getSourceName() {
        return this.sourceName;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasMetadata() {
        return this.metadata != null;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    @Override
    public <T> T getMetadata(ResourceMetadataSerializer<T> resourceMetadataSerializer) {
        if (!this.hasMetadata()) {
            return null;
        }

        if (this.metadataJson == null && !this.hasReadMetadata) {
            this.hasReadMetadata = true;
            BufferedReader bufferedReader = null;

            try {
                bufferedReader = new BufferedReader(new InputStreamReader(this.metadata, StandardCharsets.UTF_8));
                this.metadataJson = new JsonParser().parse(bufferedReader).getAsJsonObject();
            } finally {
                IOUtils.closeQuietly(bufferedReader);
            }
        }

        if (this.metadataJson == null) {
            return null;
        }

        String string = resourceMetadataSerializer.getName();
        return this.metadataJson.has(string) ? resourceMetadataSerializer.deserialize(JsonUtils.getJsonObject(this.metadataJson, string)) : null;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof SimpleResource)) {
            return false;
        } else {
            SimpleResource simpleResource = (SimpleResource)object;
            if (this.location != null ? this.location.equals(simpleResource.location) : simpleResource.location == null) {
                return this.sourceName != null ? this.sourceName.equals(simpleResource.sourceName) : simpleResource.sourceName == null;
            } else {
                return false;
            }
        }
    }

    @Override
    public int hashCode() {
        int i = this.sourceName != null ? this.sourceName.hashCode() : 0;
        return 31 * i + (this.location != null ? this.location.hashCode() : 0);
    }

    @Override
    public void close() throws IOException {
        this.resource.close();
        if (this.metadata != null) {
            this.metadata.close();
        }
    }
}

