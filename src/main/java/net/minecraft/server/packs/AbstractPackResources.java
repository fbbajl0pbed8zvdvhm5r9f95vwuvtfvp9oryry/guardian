package net.minecraft.server.packs;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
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

    private static String getPathFromLocation(PackType packType, ResourceLocation resourceLocation) {
        return String.format("%s/%s/%s", packType.getDirectory(), resourceLocation.getNamespace(), resourceLocation.getPath());
    }

    protected static String getRelativePath(File file, File file2) {
        return file.toURI().relativize(file2.toURI()).getPath();
    }

    public InputStream getResource(PackType packType, ResourceLocation resourceLocation) throws IOException {
        return this.getResource(getPathFromLocation(packType, resourceLocation));
    }

    public boolean hasResource(PackType packType, ResourceLocation resourceLocation) {
        return this.hasResource(getPathFromLocation(packType, resourceLocation));
    }

    protected abstract InputStream getResource(String var1) throws IOException;

    public InputStream getRootResource(String string) throws IOException {
        if (!string.contains("/") && !string.contains("\\")) {
            return this.getResource(string);
        } else {
            throw new IllegalArgumentException("Root resources can only be filenames, not paths (no / allowed!)");
        }
    }

    protected abstract boolean hasResource(String var1);

    protected void logWarning(String string) {
        LOGGER.warn((String)"ResourcePack: ignored non-lowercase namespace: {} in {}", (Object)string, (Object)this.file);
    }

    @Nullable
    public <T> T getMetadataSection(MetadataSectionSerializer<T> metadataSectionSerializer) throws IOException {
        InputStream inputStream = this.getResource("pack.mcmeta");

        Object var3;
        try {
            var3 = getMetadataFromStream(metadataSectionSerializer, inputStream);
        } catch (Throwable var6) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable var5) {
                    var6.addSuppressed(var5);
                }
            }

            throw var6;
        }

        if (inputStream != null) {
            inputStream.close();
        }

        return var3;
    }

    @Nullable
    public static <T> T getMetadataFromStream(MetadataSectionSerializer<T> metadataSectionSerializer, InputStream inputStream) {
        JsonObject jsonObject3;
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

            try {
                jsonObject3 = GsonHelper.parse((Reader)bufferedReader);
            } catch (Throwable var8) {
                try {
                    bufferedReader.close();
                } catch (Throwable var6) {
                    var8.addSuppressed(var6);
                }

                throw var8;
            }

            bufferedReader.close();
        } catch (JsonParseException | IOException var9) {
            LOGGER.error((String)"Couldn't load {} metadata", (Object)metadataSectionSerializer.getMetadataSectionName(), (Object)var9);
            return null;
        }

        if (!jsonObject3.has(metadataSectionSerializer.getMetadataSectionName())) {
            return null;
        } else {
            try {
                return metadataSectionSerializer.fromJson(GsonHelper.getAsJsonObject(jsonObject3, metadataSectionSerializer.getMetadataSectionName()));
            } catch (JsonParseException var7) {
                LOGGER.error((String)"Couldn't load {} metadata", (Object)metadataSectionSerializer.getMetadataSectionName(), (Object)var7);
                return null;
            }
        }
    }

    public String getName() {
        return this.file.getName();
    }
}

