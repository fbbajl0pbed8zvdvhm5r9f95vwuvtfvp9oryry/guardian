package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_79338360 extends C_90464606<Map<Identifier, JsonObject>> {
    private static final Logger f_41477479 = LogManager.getLogger();
    private static final int f_59579241 = ".json".length();
    private final Gson f_08015164;
    private final String f_13998439;

    public C_79338360(Gson gson, String string) {
        this.f_08015164 = gson;
        this.f_13998439 = string;
    }

    protected Map<Identifier, JsonObject> m_65797704(ResourceManager resourceManager, C_74621486 c_74621486) {
        Map<Identifier, JsonObject> map = Maps.newHashMap();
        int i = this.f_13998439.length() + 1;

        for (Identifier identifier : resourceManager.listResources(this.f_13998439, stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(i, string.length() - f_59579241));

            try (
                Resource resource = resourceManager.getResource(identifier);
                InputStream inputStream = resource.asStream();
                Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            ) {
                JsonObject jsonObject = JsonUtils.fromJson(this.f_08015164, reader, JsonObject.class);
                if (jsonObject != null) {
                    JsonObject jsonObject2 = map.put(identifier2, jsonObject);
                    if (jsonObject2 != null) {
                        throw new IllegalStateException("Duplicate data file ignored with ID " + identifier2);
                    }
                } else {
                    f_41477479.error("Couldn't load data file {} from {} as it's null or empty", identifier2, identifier);
                }
            } catch (JsonParseException | IllegalArgumentException | IOException exception) {
                f_41477479.error("Couldn't parse data file {} from {}", identifier2, identifier, exception);
            }
        }

        return map;
    }
}

