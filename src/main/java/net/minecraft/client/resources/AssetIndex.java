package net.minecraft.client.resources;

import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class AssetIndex {
    protected static final Logger LOGGER = LogManager.getLogger();
    private final Map<String, File> rootFiles = Maps.newHashMap();
    private final Map<ResourceLocation, File> namespacedFiles = Maps.newHashMap();

    protected AssetIndex() {
    }

    public AssetIndex(File assetDirectory, String index) {
        File file = new File(assetDirectory, "objects");
        File file2 = new File(assetDirectory, "indexes/" + index + ".json");
        BufferedReader bufferedReader = null;

        try {
            bufferedReader = Files.newReader(file2, StandardCharsets.UTF_8);
            JsonObject jsonObject = GsonHelper.parse(bufferedReader);
            JsonObject jsonObject2 = GsonHelper.getAsJsonObject(jsonObject, "objects", null);
            if (jsonObject2 != null) {
                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    JsonObject jsonObject3 = (JsonObject)entry.getValue();
                    String string = entry.getKey();
                    String[] strings = string.split("/", 2);
                    String string2 = GsonHelper.getAsString(jsonObject3, "hash");
                    File file3 = new File(file, string2.substring(0, 2) + "/" + string2);
                    if (strings.length == 1) {
                        this.rootFiles.put(strings[0], file3);
                    } else {
                        this.namespacedFiles.put(new ResourceLocation(strings[0], strings[1]), file3);
                    }
                }
            }
        } catch (JsonParseException jsonParseException) {
            LOGGER.error("Unable to parse resource index file: {}", file2);
        } catch (FileNotFoundException fileNotFoundException) {
            LOGGER.error("Can't find the resource index file: {}", file2);
        } finally {
            IOUtils.closeQuietly(bufferedReader);
        }
    }

    @Nullable
    public File getFile(ResourceLocation location) {
        return this.namespacedFiles.get(location);
    }

    @Nullable
    public File getRootFile(String path) {
        return this.rootFiles.get(path);
    }

    public Collection<ResourceLocation> getFiles(String path, String namespace, int maxDepth, Predicate<String> filter) {
        return this.namespacedFiles.keySet().stream().filter(resourceLocation -> {
            String string3 = resourceLocation.getPath();
            return resourceLocation.getNamespace().equals(namespace) && !string3.endsWith(".mcmeta") && string3.startsWith(path + "/") && filter.test(string3);
        }).collect(Collectors.toList());
    }
}

