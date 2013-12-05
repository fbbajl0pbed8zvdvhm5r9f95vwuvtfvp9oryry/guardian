package net.minecraft.client.resource;

import com.google.common.base.Charsets;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class AssetIndex {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map index = Maps.newHashMap();

    public AssetIndex(File var1, String var2) {
        if (var2 != null) {
            File var3 = new File(var1, "objects");
            File var4 = new File(var1, "indexes/" + var2 + ".json");
            BufferedReader var5 = null;

            try {
                var5 = Files.newReader(var4, Charsets.UTF_8);
                JsonObject var6 = new JsonParser().parse(var5).getAsJsonObject();
                JsonObject var7 = JsonUtils.getJsonObjectOrDefault(var6, "objects", null);
                if (var7 != null) {
                    for (Entry var9 : var7.entrySet()) {
                        JsonObject var10 = (JsonObject)var9.getValue();
                        String var11 = "minecraft:" + (String)var9.getKey();
                        String var12 = JsonUtils.getString(var10, "hash");
                        File var13 = new File(var3, var12.substring(0, 2) + "/" + var12);
                        this.index.put(var11, var13);
                    }
                }
            } catch (JsonParseException var18) {
                LOGGER.error("Unable to parse resource index file: " + var4);
            } catch (FileNotFoundException var19) {
                LOGGER.error("Can't find the resource index file: " + var4);
            } finally {
                IOUtils.closeQuietly(var5);
            }
        }
    }

    public Map getIndex() {
        return this.index;
    }
}

